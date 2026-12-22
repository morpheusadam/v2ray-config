package com.v2ray.ang.automode

/**
 * The 24 h gate on subscription data. A source whose last good download is older than
 * [MAX_AGE_MS] is skipped outright; no stale copy stands in for it. LastGoodPool is the one
 * deliberate exception and is handled elsewhere.
 */
object SubFreshness {
    const val MAX_AGE_MS = 24L * 60 * 60 * 1000

    /** A source that has never answered (0) is treated as stale. */
    fun isFresh(lastOkMillis: Long, nowMillis: Long): Boolean =
        lastOkMillis > 0 && nowMillis - lastOkMillis <= MAX_AGE_MS
}
