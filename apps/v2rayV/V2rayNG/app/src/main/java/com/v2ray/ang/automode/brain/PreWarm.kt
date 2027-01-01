package com.v2ray.ang.automode.brain

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import com.v2ray.ang.automode.AutoModeHistory
import com.v2ray.ang.automode.FastConnect
import com.v2ray.ang.automode.LastGoodPool
import com.v2ray.ang.automode.RemoteFeed
import com.v2ray.ang.extension.isComplexType
import com.v2ray.ang.handler.SpeedtestManager
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** Pure part of the pre-warm: which pool members, and when. */
object PreWarmPlan {
    const val TOP = 2
    const val MIN_GAP_MS = 60_000L
    const val TOTAL_MS = 4_000L
    const val STEP_MS = 2_000

    data class Item(val guid: String, val host: String, val port: Int, val mean: Double)

    /** Top [n] by stability, best first. Callers pass only TCP-style entries (UDP / complex ones are filtered before). */
    fun pick(items: List<Item>, n: Int = TOP): List<Item> =
        items.filter { it.host.isNotBlank() && it.port in 1..65535 }.sortedByDescending { it.mean }.distinct().take(n)

    /** Debounce: at most one pre-warm per [minGap]. */
    fun mayRun(last: Long, now: Long, minGap: Long = MIN_GAP_MS): Boolean = last <= 0L || now - last >= minGap || now < last

    fun isIp(host: String): Boolean =
        Regex("^\\d{1,3}(\\.\\d{1,3}){3}$").matches(host) || host.contains(':')
}

/**
 * #34 P7: on a network change and at app open, resolve the DNS name and open (then drop) a TCP connection to the
 * 2 most stable pool members, so the OS/route caches are warm when the user taps Connect. Bounded (2 hosts,
 * 2 s per connect, 4 s total), cancellable (a real [FastConnect] cancels it first), no payload is sent and
 * nothing runs while a VPN is the default network.
 */
object PreWarm {
    private const val TAG = "AutoBrain"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile private var job: Job? = null
    @Volatile private var last = 0L
    @Volatile private var installed = false

    fun cancel() { job?.cancel(); job = null }

    fun install(app: Application) {
        if (installed) return
        if (Build.VERSION.SDK_INT >= 28) {
            val proc = try { Application.getProcessName() } catch (_: Throwable) { null }
            if (proc != null && proc != app.packageName) return // main process only
        }
        installed = true
        try {
            val cm = app.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    val caps = try { cm.getNetworkCapabilities(network) } catch (_: Throwable) { null }
                    if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) return
                    run()
                }
            })
        } catch (_: Throwable) {}
        run() // app open
    }

    /** Pre-warm now unless disabled, debounced, or already running. Never throws. */
    fun run(now: Long = System.currentTimeMillis()) {
        try {
            if (!Brain.prewarmOn()) return
            if (vpnUp()) return // tunnel already running (app open while connected): nothing to warm
            if (!PreWarmPlan.mayRun(last, now)) return
            if (job?.isActive == true) return
            last = now
            job = scope.launch { try { warm() } catch (_: Throwable) {} }
            // Not part of [job]: the tap that cancels the warm-up is exactly what this download is for.
            scope.launch {
                try { RemoteFeed.refresh(com.v2ray.ang.AngApplication.application, null) } catch (_: Throwable) {}
            }
        } catch (_: Throwable) {}
    }

    /** Cross-process check (the core runs in another process): is a VPN the default network right now? */
    private fun vpnUp(): Boolean = try {
        val app = com.v2ray.ang.AngApplication.application
        val cm = app.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val caps = cm?.activeNetwork?.let { cm.getNetworkCapabilities(it) }
        caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
    } catch (_: Throwable) { false }

    private suspend fun warm() {
        // read-only view of the pool: refs() would also rewrite server configs and log, which a warm-up must not do
        val items = LastGoodPool.snapshot().mapNotNull { r ->
            val p = r.profile ?: return@mapNotNull null
            if (FastConnect.isUdpTransport(p) || p.configType.isComplexType()) return@mapNotNull null
            val port = p.serverPort?.toIntOrNull() ?: return@mapNotNull null
            val host = p.server ?: return@mapNotNull null
            PreWarmPlan.Item(r.guid, host, port, AutoModeHistory.mean(r.guid))
        }
        val top = PreWarmPlan.pick(items)
        if (top.isEmpty()) return
        val done = withTimeoutOrNull(PreWarmPlan.TOTAL_MS) {
            coroutineScope {
                top.map { t ->
                    async(Dispatchers.IO) {
                        if (!PreWarmPlan.isIp(t.host)) {
                            try { java.net.InetAddress.getAllByName(t.host) } catch (_: Throwable) {}
                        }
                        SpeedtestManager.socketConnectTime(t.host, t.port, PreWarmPlan.STEP_MS)
                    }
                }.awaitAll()
            }
        }
        LogUtil.i(TAG, "prewarm ${top.size} ${if (done == null) "timeout" else "ok"}")
    }
}
