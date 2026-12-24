package com.v2ray.ang.automode.ai

/**
 * Cadence of the opt-in "share stable data" question, shared by the tools screen and the main
 * screen: first ask 3 days after first use, then every 7 days. Never on the first launch (firstUse
 * is only stamped there), never after "never", never while a connect / scan is running.
 */
object SharePrompt {
    const val DAY_MS = 86_400_000L
    const val FIRST_AFTER_MS = 3 * DAY_MS
    const val REPEAT_AFTER_MS = 7 * DAY_MS

    /** [firstUse] 0 = not stamped yet (this is the first launch): never due. */
    fun due(firstUse: Long, lastAsk: Long, never: Boolean, connecting: Boolean, now: Long): Boolean {
        if (never || connecting || firstUse <= 0L) return false
        return if (lastAsk <= 0L) now - firstUse >= FIRST_AFTER_MS else now - lastAsk >= REPEAT_AFTER_MS
    }
}
