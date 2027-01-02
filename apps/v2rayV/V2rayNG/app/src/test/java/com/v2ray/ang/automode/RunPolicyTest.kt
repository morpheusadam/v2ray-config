package com.v2ray.ang.automode

import com.v2ray.ang.automode.RunPolicy.End
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.atomic.AtomicBoolean

class RunPolicyTest {
    private fun millis(block: () -> Unit): Long { val t = System.nanoTime(); block(); return (System.nanoTime() - t) / 1_000_000 }

    @Test fun `a search that hangs in a blocking call ends at its deadline`() = runBlocking {
        val (end, value) = RunPolicy.attempt({ false }, { false }, { 7L }, searchMs = 300, joinMs = 200) { Thread.sleep(4_000); 1 }
        assertEquals(End.DEADLINE, end); assertEquals(null, value)
    }

    @Test fun `the deadline comes in time`() {
        val ms = millis { runBlocking { RunPolicy.attempt({ false }, { false }, { 7L }, searchMs = 300, joinMs = 200) { Thread.sleep(4_000) } } }
        assertTrue("took $ms", ms < 1_500)
    }

    @Test fun `an overdue stage ends the search`() = runBlocking {
        assertEquals(End.DEADLINE, RunPolicy.attempt({ false }, { false }, { 7L }, overdue = { true }) { delay(5_000) }.first)
    }

    @Test fun `another network starts the search again`() = runBlocking {
        var net: Long? = 7L
        val (end, _) = RunPolicy.attempt({ false }, { false }, { net.also { net = 8L } }) { delay(5_000) }
        assertEquals(End.NETWORK, end)
    }

    @Test fun `a live connection is never restarted by a network or a search limit`() = runBlocking {
        var net: Long? = 7L
        val (end, value) = RunPolicy.attempt({ true }, { false }, { net.also { net = 8L } }, overdue = { true }, searchMs = 1) { delay(700); "ok" }
        assertEquals(End.DONE, end); assertEquals("ok", value)
    }

    @Test fun `stop ends a stage that does not listen`() = runBlocking {
        val (end, _) = RunPolicy.attempt({ false }, { true }, { 7L }, stopMs = 200, joinMs = 100) { Thread.sleep(4_000) }
        assertEquals(End.STOPPED, end)
    }

    @Test fun `no network and the tunnel's own network are not a change`() {
        assertFalse(RunPolicy.networkChanged(7L, null)); assertFalse(RunPolicy.networkChanged(7L, 7L))
        assertFalse(RunPolicy.networkChanged(7L, RunPolicy.TUNNEL)); assertFalse(RunPolicy.networkChanged(RunPolicy.TUNNEL, 7L))
        assertTrue(RunPolicy.networkChanged(null, 7L)); assertTrue(RunPolicy.networkChanged(7L, 8L))
    }

    private fun waited(net: () -> Long?, changed: () -> Boolean = { false }, stopped: () -> Boolean = { false }, back: () -> Boolean = { false }, wait: Long = 4_000) =
        millis { runBlocking { RunPolicy.waitForLine(wait, 300, stopped, net, changed) { back() } } }

    @Test fun `the wait ends at once when the network returns`() {
        var n = 0
        assertTrue(waited({ if (n++ < 2) null else 7L }) < 1_500)
    }

    @Test fun `the wait ends when the line answers again on the same network`() = assertTrue(waited({ 7L }, back = { true }) < 1_500)
    @Test fun `the wait ends on a new server`() { val first = AtomicBoolean(true); assertTrue(waited({ 7L }, changed = { !first.getAndSet(false) }) < 2_500) }
    @Test fun `the wait ends on stop`() = assertTrue(waited({ 7L }, stopped = { true }) < 500)
    @Test fun `without a reason it waits its time and does not ask a phone without network`() {
        val asked = AtomicBoolean(false)
        assertTrue(waited({ null }, back = { asked.set(true); true }, wait = 900) >= 900); assertFalse(asked.get())
    }

    @Test fun `saved servers come first and none of them is cut off`() {
        val own = (1..17).map { "o$it" }; val rest = (1..30).map { "r$it" }
        val list = RunPolicy.savedFirst(own, rest, "o13", 16) { it }
        assertEquals("o13", list.first()); assertEquals(own.toSet(), list.take(17).toSet()); assertEquals(33, list.size)
        assertEquals("r20", RunPolicy.savedFirst(own, rest, "r20", 16) { it }.first())
    }
}
