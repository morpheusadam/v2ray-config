package com.v2ray.ang.automode

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

/** When a search ends although it did not end by itself: a limit, a new network, or the user. */
object RunPolicy {
    /** A search that connected nothing by then is stopped. */
    const val SEARCH_MS = 150_000L
    /** Everything a run still does after it connected is over by then. */
    const val RUN_MS = 600_000L
    const val STOP_MS = 5_000L
    private const val JOIN_MS = 5_000L
    private const val TICK_MS = 250L
    /** [networkKey] while a tunnel hides the real network. */
    const val TUNNEL = 0L

    enum class End { DONE, DEADLINE, NETWORK, STOPPED }

    /** Another real network than the one the search started on. */
    fun networkChanged(before: Long?, now: Long?): Boolean = now != null && now != before && now != TUNNEL && before != TUNNEL

    /** The phone's own network, null when it has none. */
    fun networkKey(context: Context): Long? = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return null
        if (cm.getNetworkCapabilities(net)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) TUNNEL else net.networkHandle
    }.getOrDefault(TUNNEL)

    /**
     * Runs [block] on its own scope, so that a call stuck in a socket or in the core cannot hold the run open.
     * The value is null when the search was ended from outside.
     */
    suspend fun <T> attempt(
        live: () -> Boolean, stopped: () -> Boolean, network: () -> Long?, overdue: () -> Boolean = { false },
        searchMs: Long = SEARCH_MS, runMs: Long = RUN_MS, stopMs: Long = STOP_MS, joinMs: Long = JOIN_MS,
        block: suspend () -> T,
    ): Pair<End, T?> {
        val start = System.nanoTime()
        fun ms() = (System.nanoTime() - start) / 1_000_000
        val before = network()
        val job = CoroutineScope(Dispatchers.IO + SupervisorJob()).async { block() }
        var stoppedAt = 0L
        try {
            while (true) {
                withTimeoutOrNull(TICK_MS) { job.join() }
                if (job.isCompleted) return End.DONE to job.await()
                if (stopped() && stoppedAt == 0L) stoppedAt = ms()
                val end = when {
                    stoppedAt > 0L -> if (ms() - stoppedAt > stopMs) End.STOPPED else null
                    live() -> if (ms() > runMs) End.DEADLINE else null
                    networkChanged(before, network()) -> End.NETWORK
                    ms() > searchMs || overdue() -> End.DEADLINE
                    else -> null
                } ?: continue
                job.cancel()
                withTimeoutOrNull(joinMs) { job.join() }
                return end to null
            }
        } finally {
            job.cancel()
        }
    }

    /** Waits up to [waitMs]; ends early on a new network, on [stopped], when [changed] (a new or edited server), or when [back] (asked every [askMs]) says the line is back. */
    suspend fun waitForLine(
        waitMs: Long, askMs: Long, stopped: () -> Boolean, network: () -> Long?,
        changed: () -> Boolean = { false }, onSecond: (Long) -> Unit = {}, back: suspend () -> Boolean,
    ) {
        val start = System.nanoTime()
        fun ms() = (System.nanoTime() - start) / 1_000_000
        val before = network()
        var askAt = askMs
        var second = -1L
        while (!stopped() && ms() < waitMs) {
            delay(TICK_MS)
            val now = network()
            if (networkChanged(before, now)) return
            if (ms() / 1000 != second) {
                second = ms() / 1000
                if (changed()) return
                onSecond((waitMs - ms()).coerceAtLeast(0))
            }
            if (now != null && ms() >= askAt) {
                if (back()) return
                askAt = ms() + askMs
            }
        }
    }

    /** The server used last, then the user's own servers, then [rest] up to [restMax]. */
    fun <T> savedFirst(own: List<T>, rest: List<T>, last: String?, restMax: Int, id: (T) -> String): List<T> {
        val ownIds = own.mapTo(HashSet(), id)
        val others = rest.filter { id(it) !in ownIds }.distinctBy(id)
        val (lastUsed, other) = others.partition { id(it) == last }
        return (own.filter { id(it) == last } + lastUsed + own + other.take(restMax)).distinctBy(id)
    }
}
