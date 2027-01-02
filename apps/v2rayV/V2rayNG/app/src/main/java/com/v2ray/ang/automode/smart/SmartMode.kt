package com.v2ray.ang.automode.smart

import android.content.Context
import com.v2ray.ang.AppConfig
import com.v2ray.ang.automode.sup.StandbyManager
import com.v2ray.ang.core.CoreConfigManager
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.util.LogUtil
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** The "stable line" switch: while it is on, [SmartLine] owns the choice of server and the other watchdogs stay out. */
object SmartMode {
    private const val MAX_SERVERS = 12
    private const val BUILD_MS = 4_000L

    @Volatile private var line: SmartLine? = null
    val active: Boolean get() = line != null

    fun enabled(): Boolean = MmkvManager.decodeSettingsBool(AppConfig.PREF_SMART_LINE, false)

    fun setEnabled(on: Boolean) { MmkvManager.encodeSettings(AppConfig.PREF_SMART_LINE, on) }

    /** Starts the line for the core about to run with [config]; returns the config to run instead. Core process only. */
    fun start(ctx: Context, guid: String, config: String): String {
        stop()
        if (!enabled()) return config
        return try {
            val configs = listOf(config) + others(ctx, guid)
            if (configs.size < 2) { LogUtil.i(AppConfig.TAG, "SmartLine: one server only, nothing to choose from"); return config }
            val ports = freePorts(configs.size)
            val l = SmartLine(ports.mapIndexed { i, p -> SmartServer("s$i", p) })
            val woven = try { SmartConfig.weave(configs, ports, l.port) } catch (e: Exception) { l.close(); throw e }
            line = l.start()
            LogUtil.i(AppConfig.TAG, "SmartLine: ${configs.size} servers")
            woven
        } catch (e: Exception) {
            LogUtil.e(AppConfig.TAG, "SmartLine: not used", e)
            config
        }
    }

    fun stop() {
        line?.let { LogUtil.i(AppConfig.TAG, "SmartLine: answered ${it.answered}, lost ${it.lost}"); it.close() }
        line = null
    }

    /** Full configs of the next best servers. Names are looked up on the way, which can hang on a cut: the late ones stay out. */
    private fun others(ctx: Context, guid: String): List<String> {
        val live = MmkvManager.decodeServerConfig(guid)?.let { com.v2ray.ang.automode.ZombieGuard.fingerprint(it) }
        val picks = StandbyManager.candidates().filter { !it.blocked && it.guid != guid && it.fp != live }
            .sortedWith(compareBy({ it.demoted }, { it.tier }, { -it.score })).distinctBy { it.fp }.take(MAX_SERVERS - 1)
        val pool = Executors.newFixedThreadPool(MAX_SERVERS) { Thread(it, "smart-build").apply { isDaemon = true } }
        try {
            return pool.invokeAll(picks.map { c -> Callable { CoreConfigManager.getV2rayConfig4Speedtest(ctx, c.guid) } }, BUILD_MS, TimeUnit.MILLISECONDS)
                .mapNotNull { f -> if (f.isCancelled) null else runCatching { f.get() }.getOrNull()?.takeIf { it.status }?.content }
        } finally {
            pool.shutdownNow()
        }
    }

    private fun freePorts(n: Int): List<Int> {
        val held = List(n) { ServerSocket(0, 1, InetAddress.getByName("127.0.0.1")) }
        return held.map { it.localPort }.also { held.forEach(ServerSocket::close) }
    }
}
