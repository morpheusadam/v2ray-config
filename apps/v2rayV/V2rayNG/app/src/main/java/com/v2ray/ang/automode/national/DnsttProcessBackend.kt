package com.v2ray.ang.automode.national

import android.content.Context
import com.v2ray.ang.AppConfig
import com.v2ray.ang.util.LogUtil
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket

/**
 * Runs the bundled dnstt-client (`<nativeLibraryDir>/libdnstt.so`, a standalone Go executable built
 * GOOS=android GOARCH=arm64 CGO_ENABLED=0; dnstt is CC0 / public domain) as a child process that listens on
 * 127.0.0.1:<port> and tunnels every TCP connection through DNS to the tunnel server.
 *
 * Routing loops: none possible. The VPN excludes this app's own UID (`addDisallowedApplication(own package)` in
 * CoreVpnService); a child process shares the UID, so its UDP/53, DoH and DoT sockets leave through the real
 * network and never enter the TUN. No fd passing or protect() is needed, and Xray reaches the listener over
 * loopback, which the TUN does not carry either.
 *
 * Health = process alive and its local port accepts a TCP connection. If the child dies it is restarted
 * at most [MAX_RESTARTS] times on the same port, then left stopped.
 */
class DnsttProcessBackend(
    private val binary: File,
    private val launcher: (List<String>) -> Process = { ProcessBuilder(it).redirectErrorStream(true).start() },
    private val health: (Int) -> Boolean = ::portAccepts,
    private val startupMs: Long = 4_000,
    private val pollMs: Long = 150,
    private val restartDelayMs: Long = 1_000,
) : DnsTunnel.DnsttBackend {

    companion object {
        const val MAX_RESTARTS = 2
        const val BINARY_NAME = "libdnstt.so"

        fun portAccepts(port: Int): Boolean = try {
            Socket().use { it.connect(InetSocketAddress("127.0.0.1", port), 400); true }
        } catch (_: Throwable) { false }

        fun forContext(context: Context) =
            DnsttProcessBackend(File(context.applicationInfo.nativeLibraryDir, BINARY_NAME))
    }

    private val lock = Any()
    @Volatile private var proc: Process? = null
    @Volatile private var stopping = true
    @Volatile private var generation = 0
    @Volatile var restarts = 0
        private set
    @Volatile var launches = 0
        private set

    override val available: Boolean get() = binary.isFile && binary.canExecute()

    override fun start(plan: DnsTunnel.DnsttPlan): Boolean {
        if (!available || plan.localPort !in 1..65535) return false
        if (!DnsTunnel.validDomain(plan.domain) || !DnsTunnel.validPubKey(plan.pubKey)) return false
        stop()
        val argv = plan.argv(binary.absolutePath)
        val gen: Int
        synchronized(lock) { stopping = false; restarts = 0; launches = 0; gen = ++generation }
        if (!launchAndWait(argv)) { stop(); return false }
        Thread({ supervise(argv, gen) }, "dnstt-supervisor").apply { isDaemon = true }.start()
        return true
    }

    /** Spawns once and waits until the local port answers; destroys the child on failure. */
    private fun launchAndWait(argv: List<String>): Boolean {
        val port = argv.last().substringAfterLast(':').toIntOrNull() ?: return false
        val p = try { launcher(argv) } catch (e: Throwable) {
            LogUtil.i(AppConfig.TAG, "dnstt: launch failed: ${e.message}")
            return false
        }
        synchronized(lock) { launches++; proc = p }
        drain(p)
        val deadline = System.currentTimeMillis() + startupMs
        while (System.currentTimeMillis() < deadline) {
            if (stopping) return false
            if (!alive(p)) break
            if (health(port)) return true
            Thread.sleep(pollMs)
        }
        kill(p)
        return false
    }

    private fun supervise(argv: List<String>, gen: Int) {
        while (true) {
            val p = proc ?: return
            try { p.waitFor() } catch (_: InterruptedException) { return }
            if (stopping || gen != generation) return
            if (restarts >= MAX_RESTARTS) {
                LogUtil.i(AppConfig.TAG, "dnstt: child exited, restart budget used; staying stopped")
                return
            }
            synchronized(lock) { restarts++ }
            LogUtil.i(AppConfig.TAG, "dnstt: child exited, restart $restarts/$MAX_RESTARTS")
            try { Thread.sleep(restartDelayMs) } catch (_: InterruptedException) { return }
            if (stopping || gen != generation) return
            if (!launchAndWait(argv) && (stopping || gen != generation || restarts >= MAX_RESTARTS)) return
        }
    }

    override fun stop() {
        val p: Process?
        synchronized(lock) { stopping = true; generation++; p = proc; proc = null }
        if (p != null) kill(p)
    }

    val running: Boolean get() = proc?.let { alive(it) } == true

    private fun alive(p: Process): Boolean = try { p.exitValue(); false } catch (_: IllegalThreadStateException) { true }

    private fun kill(p: Process) {
        try { p.destroy() } catch (_: Throwable) {}
        try {
            val t = Thread { try { p.waitFor() } catch (_: Throwable) {} }.apply { isDaemon = true; start() }
            t.join(500)
            if (t.isAlive) p.destroyForcibly()
        } catch (_: Throwable) {}
    }

    /** Keeps the pipe from filling up (dnstt logs to stderr); the lines go to the debug log. */
    private fun drain(p: Process) {
        Thread({
            try {
                p.inputStream.bufferedReader().useLines { ls -> ls.forEach { LogUtil.d(AppConfig.TAG, "dnstt: ${it.take(160)}") } }
            } catch (_: Throwable) {}
        }, "dnstt-log").apply { isDaemon = true }.start()
    }
}

/** One dnstt child at a time, owned by the national runner and stopped when the VPN service goes down. */
object DnsttRuntime {
    @Volatile private var backend: DnsttProcessBackend? = null

    fun backend(context: Context): DnsTunnel.DnsttBackend = synchronized(this) {
        backend ?: DnsttProcessBackend.forContext(context.applicationContext).also { backend = it }
    }

    fun stop() { synchronized(this) { backend?.stop() } }
}
