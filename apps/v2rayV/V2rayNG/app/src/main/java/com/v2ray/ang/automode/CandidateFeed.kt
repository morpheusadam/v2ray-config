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
    /** Goes ahead of everything else: on a cut line most servers only look alive, and each of them costs a full test. */
    private val urgent = ConcurrentLinkedQueue<T>()
    private val open = AtomicBoolean(true)

    val isOpen: Boolean get() = open.get()

    fun isEmpty(): Boolean = queue.isEmpty() && urgent.isEmpty()

    fun hasUrgent(): Boolean = !urgent.isEmpty()

    /** One batch, already in priority order (best first). */
    fun offer(batch: List<T>, first: Boolean = false) { (if (first) urgent else queue).addAll(batch) }

    fun pollUrgent(): T? = urgent.poll()

    /** Moves the waiting ones that [match] to the front. */
    fun promote(match: (T) -> Boolean) { queue.filter(match).forEach { if (queue.remove(it)) urgent.add(it) } }

    fun poll(): T? = queue.poll()

    fun close() { open.set(false) }
}
