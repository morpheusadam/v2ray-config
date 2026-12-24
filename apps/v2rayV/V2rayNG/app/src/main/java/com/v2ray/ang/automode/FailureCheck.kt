package com.v2ray.ang.automode

import com.v2ray.ang.AppConfig
import com.v2ray.ang.util.LogUtil

/**
 * Hiddify-style failure_check: when [MIN_HOSTS] DISTINCT hosts fail within [WINDOW_MS] and nothing
 * succeeded in between, the live config is probably dead even though the core is "running". The
 * result is only an early health probe ([LiveGuard.nudge]); the probe, its 2-strike hysteresis and
 * the Supervisor's debounce / pause decide whether anything is switched. Pure, unit tested.
 */
class FailureWindow(
    private val windowMs: Long = WINDOW_MS,
    private val minHosts: Int = MIN_HOSTS,
    private val cooldownMs: Long = COOLDOWN_MS,
) {
    private val seen = LinkedHashMap<String, Long>()
    private var lastTrigger = -1L

    /** One failed host. True once when the burst threshold is reached (then silent for the cooldown). */
    @Synchronized
    fun onFailure(host: String, now: Long): Boolean {
        val h = host.lowercase()
        if (h.isBlank()) return false
        seen.entries.removeAll { now - it.value > windowMs }
        seen[h] = now
        while (seen.size > MAX_TRACKED) seen.remove(seen.keys.first())
        if (seen.size < minHosts) return false
        if (lastTrigger >= 0 && now - lastTrigger < cooldownMs) return false
        lastTrigger = now
        seen.clear()
        return true
    }

    /** Any successful connection breaks the "no success" condition. */
    @Synchronized
    fun onSuccess() { seen.clear() }

    companion object {
        const val WINDOW_MS = 30_000L
        const val MIN_HOSTS = 5
        const val COOLDOWN_MS = 60_000L
        const val MAX_TRACKED = 32
    }
}

/** Reads the core's own log lines (same uid, so plain `logcat` shows them) for failed / accepted hosts. */
object FailureLog {
    private val failed = Regex("""failed.*?(?:tcp|udp):(\[[0-9a-fA-F:]+\]|[^\s:\]>]+):\d+""", RegexOption.IGNORE_CASE)
    private val accepted = Regex("""\baccepted\s+(?:tcp|udp):""")

    fun failedHost(line: String): String? = if (line.contains("failed", ignoreCase = true)) failed.find(line)?.groupValues?.get(1) else null
    fun isSuccess(line: String): Boolean = accepted.containsMatchIn(line)
}

/** Best effort: follows this app's logcat while a tunnel is live. Any error just ends the watcher. */
object FailureWatcher {
    private val window = FailureWindow()
    @Volatile private var proc: Process? = null
    @Volatile private var thread: Thread? = null

    /** Bumped by every start()/stop(): a watcher whose number is no longer current must exit. */
    @Volatile private var generation = 0

    @Synchronized
    fun start() {
        stop()
        val my = ++generation
        thread = Thread({
            var p: Process? = null
            try {
                p = ProcessBuilder("logcat", "-v", "brief", "-T", "1").redirectErrorStream(true).start()
                synchronized(FailureWatcher) {
                    if (generation != my) return@Thread // stopped / replaced while starting: the finally destroys p
                    proc = p
                }
                p.inputStream.bufferedReader().useLines { lines ->
                    for (l in lines) {
                        if (Thread.currentThread().isInterrupted || generation != my) break
                        val now = System.currentTimeMillis()
                        if (FailureLog.isSuccess(l)) { window.onSuccess(); continue }
                        val h = FailureLog.failedHost(l) ?: continue
                        if (window.onFailure(h, now)) {
                            LogUtil.i(AppConfig.TAG, "FailureCheck: ${FailureWindow.MIN_HOSTS}+ hosts failed within ${FailureWindow.WINDOW_MS / 1000} s, probing the live config")
                            LiveGuard.nudge(0L, now)
                        }
                    }
                }
            } catch (_: Throwable) {
            } finally {
                try { p?.destroy() } catch (_: Throwable) {}
                synchronized(FailureWatcher) { if (proc === p) proc = null }
            }
        }, "FailureWatcher").also { it.isDaemon = true; it.start() }
    }

    @Synchronized
    fun stop() {
        generation++
        try { proc?.destroy() } catch (_: Throwable) {}
        proc = null
        thread?.interrupt()
        thread = null
    }
}
