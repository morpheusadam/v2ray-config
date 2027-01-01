package com.v2ray.ang.automode.national

import android.content.Context
import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.LastGoodPool
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.fmt.ShadowsocksFmt
import com.v2ray.ang.fmt.TrojanFmt
import com.v2ray.ang.fmt.VlessFmt
import com.v2ray.ang.fmt.VmessFmt
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.util.LogUtil
import com.v2ray.ang.util.Utils
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

/**
 * The GOLDEN stage of the ladder: the golden basket, best first. The candidates still go through
 * the national relaxed gate like every other stage.
 */
object GoldenStage {
    fun candidates(): List<NationalCandidate> =
        runCatching { fromRefs(com.v2ray.ang.automode.golden.GoldenBook.stageCandidates()) }.getOrDefault(emptyList())

    /** Pure mapping, order kept (best first); the same endpoint is never offered twice. */
    internal fun fromRefs(refs: List<com.v2ray.ang.automode.AutoModeEngine.ServerRef>): List<NationalCandidate> =
        refs.distinctBy { com.v2ray.ang.automode.store.ConfigKey.of(it.profile) }.map {
            NationalCandidate(Stage.GOLDEN, it.profile, "golden " + (it.profile.remarks.ifBlank { it.profile.server.orEmpty() }))
        }
}

/** Orchestrates the national connect ladder over the pure candidate builders in [NationalLadder]. */
object NationalRunner {
    const val SCRATCH_SUB = "automode-national-scratch"
    const val PARALLEL = 3
    const val BUDGET_MS = 120_000L
    const val FEED_WAIT_MS = 4_000L
    private const val ALIVE_PROBES = 80
    /** At once; 80 together choke a small modem (see FastConnect.WORKERS). */
    private const val ALIVE_PARALLEL = 16

    data class Win(
        val stage: Stage,
        val profile: ProfileItem,
        val label: String,
        val archiveKey: String?,
        val outcome: NationalGate.Outcome,
    )

    private val regLock = Any()

    /**
     * Clean Cloudflare IPs for the white-SNI stage: cached (6 h) or freshly scanned (<= 6 s) against the SNI of the first
     * CDN-fronted config of the pool. Empty when there is no such config or nothing answers; never throws.
     */
    private suspend fun scannedCleanIps(pool: List<ProfileItem>, net: String, now: Long): List<String> {
        // national ladder = past the normal race, so the policy always allows it; gating keeps the rule in one place
        if (!com.v2ray.ang.automode.cleanip.CleanIpPolicy.mayRun(national = true, raceAgeMs = 0L, raceHasLive = false)) return emptyList()
        val sni = pool.firstOrNull { WhiteSni.isCdnFronted(it) }?.let { WhiteSni.frontDomain(it) } ?: return emptyList()
        return try {
            // the scan blocks on socket I/O: run it interruptibly with a hard cap so a cancelled ladder stops at once
            kotlinx.coroutines.withTimeout(com.v2ray.ang.automode.cleanip.CleanIpScanner.TOTAL_MS + 2_000L) {
                kotlinx.coroutines.runInterruptible(kotlinx.coroutines.Dispatchers.IO) {
                    val cache = com.v2ray.ang.automode.cleanip.CleanIpCache.parse(NationalEnv.cleanIpRaw())
                    val (ips, next) = com.v2ray.ang.automode.cleanip.CleanIpScanner.find(net, sni, cache, now)
                    if (next != cache) NationalEnv.putCleanIpRaw(next.encode())
                    ips
                }
            }
        } catch (_: kotlinx.coroutines.TimeoutCancellationException) {
            emptyList()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Throwable) {
            emptyList()
        }
    }

    /** One parallel TCP connect per server (3 s at most in total), so only answering ones reach the gate. */
    private suspend fun alive(context: Context, pool: List<ProfileItem>, skip: Set<String>, max: Int): List<ProfileItem> {
        val items = pool.distinctBy { NationalEnv.keyOf(it) }.filter { NationalEnv.keyOf(it) !in skip }.take(ALIVE_PROBES)
        val io = kotlinx.coroutines.Dispatchers.IO.limitedParallelism(ALIVE_PARALLEL)
        val probed = coroutineScope {
            items.map { p ->
                async(io) {
                    if (com.v2ray.ang.automode.FastConnect.isUdpTransport(p)) return@async p to null
                    val at = System.currentTimeMillis()
                    p to if (NationalRetest.tcp(context, p.server, p.serverPort)) System.currentTimeMillis() - at else -1L
                }
            }.awaitAll()
        }
        return NationalLadder.aliveFirst(probed, max)
    }

    /** ARCHIVE -> GOLDEN -> STARLINK -> FEED -> WHITE_SNI. Null when none of them yields a working config. */
    suspend fun climb(context: Context, state: NetworkState?, report: (String) -> Unit): Win? {
        val t0 = System.currentTimeMillis()
        val now = t0
        val net = NationalEnv.networkId(context)
        val carrier = NationalEnv.carrier(context)
        val data = NationalEnv.store.data()
        val refresh = NationalFeed.refreshAsync(context, restricted = true)
        // Built only once the archive and golden stages have failed, which gives the refresh time to land.
        var loaded: Triple<List<ProfileItem>, List<ProfileItem>, List<ProfileItem>>? = null
        suspend fun pools() = loaded ?: run {
            kotlinx.coroutines.withTimeoutOrNull(FEED_WAIT_MS) { refresh.join() }
            val (star, rest) = NationalFeed.split(NationalFeed.load(context))
            val saved = loadPool()
            Triple(star + saved.filter { NationalLadder.isStarlinkProfile(it) }, rest, rest + saved)
        }.also { loaded = it }
        val tried = HashSet<String>()

        for (stage in NationalLadder.poolStages(state)) {
            if (!currentCoroutineContext().isActive || System.currentTimeMillis() - t0 > BUDGET_MS) break
            val cands = when (stage) {
                Stage.ARCHIVE -> NationalLadder.archiveCandidates(data.entries, data.profiles, now, carrier, net)
                Stage.GOLDEN -> GoldenStage.candidates()
                Stage.STARLINK -> alive(context, pools().first, tried, NationalLadder.STARLINK_MAX)
                    .map { NationalCandidate(Stage.STARLINK, it, "starlink:${it.server}") }
                Stage.FEED -> alive(context, pools().second, tried, NationalLadder.FEED_MAX)
                    .map { NationalCandidate(Stage.FEED, it, "feed:${it.server}") }
                Stage.WHITE_SNI -> NationalLadder.whiteSniCandidates(
                    pools().third, scannedCleanIps(pools().third, net, now) + NationalBook.cfIps(data, net), (now / 86_400_000L).toInt(), NationalEnv::keyOf,
                )
                else -> emptyList()
            }.filter { tried.add(NationalEnv.keyOf(it.profile)) }
            if (cands.isEmpty()) continue
            report("National: trying ${stage.name.lowercase()} (${cands.size})")
            val win = gateStage(context, stage, cands, t0)
            if (win != null) {
                remember(win, state, net, carrier, data)
                return win
            }
        }
        return null
    }

    /**
     * DNS-tunnel stage, last resort: dnstt first (bundled child process; top-3 resolvers of this line, one child per
     * resolver), XDNS endpoints second. The winning dnstt child stays up until the VPN service stops.
     */
    suspend fun tunnel(context: Context, state: NetworkState?, report: (String) -> Unit): Win? {
        val data = NationalEnv.store.data()
        val endpoints = NationalTunnels.endpoints(data)
        if (endpoints.isEmpty()) return null
        val net = NationalEnv.networkId(context)
        val carrier = NationalEnv.carrier(context)
        val dnsttOn = MmkvManager.decodeSettingsBool(AppConfig.PREF_NATIONAL_DNSTT, true)
        val backend = DnsttRuntime.backend(context)
        val dnsttUsable = dnsttOn && backend.available
        if (endpoints.any { it.kind == TunnelKind.DNSTT } && !dnsttUsable) {
            LogUtil.i(AppConfig.TAG, "National: dnstt endpoints skipped (pref off=${!dnsttOn}, binary=${backend.available})")
        }
        DnsttRuntime.stop() // a new tunnel attempt replaces any earlier child

        for (ep in DnsTunnel.orderEndpoints(endpoints, dnsttUsable)) {
            if (!currentCoroutineContext().isActive) break
            report("National: scanning resolvers for ${ep.domain}")
            val top = ResolverScanner.scanAndRemember(context, ep.domain, carrier, net).filter { it.ok }.map { it.addr }
            val resolvers = (ep.resolvers + top).distinct().take(ResolverRanking.KEEP)
            if (resolvers.isEmpty()) continue
            if (ep.kind == TunnelKind.XDNS) {
                val inner = parseInner(ep.innerLink) ?: continue
                val profile = DnsTunnel.xdnsProfile(inner, ep, resolvers) ?: continue
                val win = gateStage(context, Stage.DNSTT, listOf(NationalCandidate(Stage.DNSTT, profile, "dns-tunnel xdns ${ep.domain}")), System.currentTimeMillis())
                if (win != null) return win
                continue
            }
            for (resolver in resolvers.take(DnsTunnel.DNSTT_RESOLVERS)) {
                if (!currentCoroutineContext().isActive) break
                val port = DnsTunnel.pickPort()
                if (port < 0) break
                val plan = DnsTunnel.DnsttPlan(ep.domain, ep.pubKey, resolver, port)
                val profile = dnsttInnerProfile(ep, plan) ?: break
                report("National: dnstt via $resolver")
                if (!backend.start(plan)) continue
                val cand = NationalCandidate(Stage.DNSTT, profile, "dns-tunnel dnstt ${ep.domain} via $resolver")
                val win = try { gateStage(context, Stage.DNSTT, listOf(cand), System.currentTimeMillis()) } catch (e: Throwable) { backend.stop(); throw e }
                if (win != null) return win
                backend.stop()
            }
        }
        return null
    }

    /**
     * Outbound that rides the local dnstt listener. A blank inner link or a `socks://` / `socks5://` link means
     * the tunnel server forwards to a SOCKS5 proxy (Xray socks outbound to 127.0.0.1:port); any other share
     * link is re-pointed at the listener.
     */
    internal fun dnsttInnerProfile(ep: DnsTunnelEndpoint, plan: DnsTunnel.DnsttPlan): ProfileItem? {
        val l = ep.innerLink.trim()
        if (l.isEmpty()) return DnsTunnel.dnsttSocksProfile(plan, ep.name)
        if (l.startsWith("socks://") || l.startsWith("socks5://")) {
            val s = runCatching { com.v2ray.ang.fmt.SocksFmt.parse(l.replaceFirst("socks5://", "socks://")) }.getOrNull()
            return DnsTunnel.dnsttSocksProfile(plan, ep.name, s?.let { x -> x.username?.let { u -> u to x.password.orEmpty() } })
        }
        return parseInner(l)?.let { DnsTunnel.dnsttProfile(it, plan) }
    }

    private suspend fun gateStage(context: Context, stage: Stage, cands: List<NationalCandidate>, t0: Long): Win? {
        var bestSoft: Win? = null
        for (batch in cands.chunked(PARALLEL)) {
            if (!currentCoroutineContext().isActive || System.currentTimeMillis() - t0 > BUDGET_MS) break
            val outs = coroutineScope { batch.map { c -> async { gateOne(context, stage, c) } }.awaitAll() }
            batch.forEachIndexed { i, c ->
                val key = c.archiveKey
                if (key != null && outs[i].verdict == NVerdict.FAIL) {
                    NationalEnv.store.mutate { NationalBook.retest(it, key, false, System.currentTimeMillis()) }
                }
            }
            val idx = NationalGateLogic.pick(outs.map { it.downBytes }, outs.map { it.verdict })
            if (idx < 0) continue
            val w = Win(stage, batch[idx].profile, batch[idx].label, batch[idx].archiveKey, outs[idx])
            if (outs[idx].verdict == NVerdict.PASS) return w
            if (bestSoft == null || w.outcome.downBytes > bestSoft.outcome.downBytes) bestSoft = w
        }
        // A trickle that carried bytes beats nothing on a tiered line.
        return bestSoft
    }

    private suspend fun gateOne(context: Context, stage: Stage, c: NationalCandidate): NationalGate.Outcome {
        val guid = Utils.getUuid()
        synchronized(regLock) { MmkvManager.encodeServerConfig(guid, c.profile.copy(subscriptionId = SCRATCH_SUB)) }
        return try {
            val upload = stage == Stage.WHITE_SNI || stage == Stage.DNSTT || WhiteSni.isCdnFronted(c.profile)
            NationalGate.run(context, guid, needUpload = upload)
        } finally {
            synchronized(regLock) { MmkvManager.removeServer(guid) }
        }
    }

    private fun remember(win: Win, state: NetworkState?, net: String, carrier: String, before: NationalBookData) {
        val st = state ?: return
        if (!NationalArchive.shouldRecord(st, true)) return
        val key = NationalEnv.keyOf(win.profile)
        val now = System.currentTimeMillis()
        NationalEnv.store.mutate { d ->
            var out = NationalBook.record(d, key, key, win.profile, net, st, carrier, now)
            if (win.stage == Stage.WHITE_SNI) {
                win.profile.server?.takeIf { WhiteSni.CF_SAMPLE.contains(it) || com.v2ray.ang.automode.StaticDeny.isCloudflare(it) }
                    ?.let { out = NationalBook.learnCfIp(out, net, it) }
            }
            out
        }
    }

    private fun loadPool(): List<ProfileItem> {
        val saved = MmkvManager.decodeAllServerList().mapNotNull { MmkvManager.decodeServerConfig(it) }
        val good = LastGoodPool.refs().map { it.profile }
        return (saved + good)
            .filter { it.configType != EConfigType.CUSTOM && it.subscriptionId != SCRATCH_SUB }
            .filter { (it.serverPort?.toIntOrNull() ?: 0) > 0 && !it.server.isNullOrBlank() }
            .distinctBy { NationalEnv.keyOf(it) }
    }

    internal fun parseInner(link: String): ProfileItem? = runCatching {
        val l = link.trim()
        when {
            l.startsWith("vless://") -> VlessFmt.parse(l)
            l.startsWith("vmess://") -> VmessFmt.parse(l)
            l.startsWith("trojan://") -> TrojanFmt.parse(l)
            l.startsWith("ss://") -> ShadowsocksFmt.parse(l)
            l.startsWith("hy2://") || l.startsWith("hysteria2://") -> com.v2ray.ang.fmt.Hysteria2Fmt.parse(l)
            else -> null
        }
    }.getOrNull()
}

/** The archive's cheap upkeep: one TCP probe on the oldest due entry, no core, no download. */
object NationalRetest {
    private const val TCP_MS = 3_000

    fun piggyback(context: Context): Boolean {
        val now = System.currentTimeMillis()
        val d = NationalEnv.store.data()
        val due = NationalArchive.dueForRetest(d.entries, now).firstOrNull() ?: return false
        val p = d.profiles[due.key]
        val ok = p != null && tcp(context, p.server, p.serverPort)
        NationalEnv.store.mutate { NationalBook.retest(it, due.key, ok, now) }
        return true
    }

    internal fun tcp(context: Context, host: String?, port: String?): Boolean {
        val h = host?.trim().orEmpty()
        val pt = port?.toIntOrNull() ?: return false
        if (h.isEmpty()) return false
        var s: java.net.Socket? = null
        return try {
            s = java.net.Socket()
            NationalEnv.underlying(context)?.let { runCatching { it.bindSocket(s) } }
            s.connect(java.net.InetSocketAddress(h, pt), TCP_MS)
            true
        } catch (_: Throwable) { false } finally { try { s?.close() } catch (_: Throwable) {} }
    }
}
