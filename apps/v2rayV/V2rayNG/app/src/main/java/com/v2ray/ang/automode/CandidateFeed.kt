package com.v2ray.ang.automode

import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean

/**
 * A thread-safe stream of configs that probe workers pull from while subscriptions are
 * still being fetched. [offer] may be called from any coroutine; [close] says no more
 * batches are coming, after which workers drain what is left and exit.
 */
class CandidateFeed<T : Any> {
    private val queue = ConcurrentLinkedQueue<T>()
    private val open = AtomicBoolean(true)

    val isOpen: Boolean get() = open.get()

    fun isEmpty(): Boolean = queue.isEmpty()

    /** One batch, already in priority order (best first). */
    fun offer(batch: List<T>) { queue.addAll(batch) }

    fun poll(): T? = queue.poll()

    fun close() { open.set(false) }
}
