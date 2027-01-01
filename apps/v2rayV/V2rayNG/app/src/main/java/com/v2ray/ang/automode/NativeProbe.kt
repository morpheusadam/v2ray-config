package com.v2ray.ang.automode

import com.v2ray.ang.core.CoreNativeManager
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.Executors

/**
 * Wraps the uncancellable native delay call.
 *
 * The native call runs on this object's own daemon pool and releases its permit only when
 * it really returns, so an abandoned (timed-out) probe keeps counting against the limit
 * instead of silently piling up native threads.
 */
object NativeProbe {
    private const val MAX_NATIVE = 24

    private val gate = Semaphore(MAX_NATIVE)
    private val pool = Executors.newCachedThreadPool { r -> Thread(r, "NativeProbe").apply { isDaemon = true } }

    private val reasons = java.util.concurrent.ConcurrentHashMap<Int, ZombieReason>()

    /** Reason parsed from the native error text of the last failed probe of [config], if any. */
    fun takeReason(config: String): ZombieReason? = reasons.remove(config.hashCode())

    /** Delay in ms, or -1 on failure or when [timeoutMs] elapsed first. */
    suspend fun measure(config: String, url: String, timeoutMs: Long, pageBytes: Long = 0): Long {
        val result = CompletableDeferred<Long>()
        val ok = withTimeoutOrNull(timeoutMs) { gate.acquire(); true } ?: return -1L
        if (!ok) return -1L
        try {
            pool.execute {
                try {
                    val d = CoreNativeManager.measureOutboundDelay(config, url, timeoutMs, pageBytes)
                    if (d <= 0) {
                        ZombieBook.reasonFromLog(CoreNativeManager.lastProbeError.get())?.let {
                            if (reasons.size > 256) reasons.clear()
                            reasons[config.hashCode()] = it
                        }
                    }
                    result.complete(d)
                } catch (_: Throwable) {
                    result.complete(-1L)
                } finally {
                    gate.release()
                }
            }
        } catch (_: Throwable) {
            gate.release()
            return -1L
        }
        return withTimeoutOrNull(timeoutMs) { result.await() } ?: -1L
    }
}
