package com.v2ray.ang.automode

import com.v2ray.ang.dto.entities.ProfileItem
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LastGoodPoolTest {
    private class MemStore : LastGoodPool.Store {
        var json: String? = null
        override fun read() = json
        override fun write(json: String) { this.json = json }
    }

    private fun prof(n: Int) = ProfileItem.create(com.v2ray.ang.enums.EConfigType.VLESS).also {
        it.server = "h$n.example.com"; it.serverPort = "443"
    }

    @Before fun setUp() { LastGoodPool.useStore(MemStore()) }
    @After fun tearDown() { LastGoodPool.useStore(null) }

    private val t0 = 1_000_000_000L

    @Test fun capsAtMaxKeepingNewest() {
        for (i in 1..8) LastGoodPool.record("g$i", prof(i), t0 + i)
        val got = LastGoodPool.freshItems(t0 + 10) { false }.map { it.guid }
        assertEquals(listOf("g3", "g4", "g5", "g6", "g7", "g8"), got)
    }

    @Test fun expiredEntriesAreDropped() {
        LastGoodPool.record("old", prof(1), t0)
        LastGoodPool.record("new", prof(2), t0 + LastGoodPool.TTL_MS)
        val got = LastGoodPool.freshItems(t0 + LastGoodPool.TTL_MS + 1) { false }.map { it.guid }
        assertEquals(listOf("new"), got)
    }

    @Test fun dropAndBlockedRemoveEntries() {
        LastGoodPool.record("a", prof(1), t0)
        LastGoodPool.record("b", prof(2), t0)
        LastGoodPool.record("c", prof(3), t0)
        LastGoodPool.drop("a")
        val got = LastGoodPool.freshItems(t0 + 1) { it.server == "h2.example.com" }.map { it.guid }
        assertEquals(listOf("c"), got)
        // the blocked one was pruned from the stored book too
        assertEquals(listOf("c"), LastGoodPool.freshItems(t0 + 1) { false }.map { it.guid })
    }

    @Test fun reRecordMovesToEndWithoutDuplicate() {
        LastGoodPool.record("a", prof(1), t0)
        LastGoodPool.record("b", prof(2), t0)
        LastGoodPool.record("a", prof(1), t0 + 5)
        assertEquals(listOf("b", "a"), LastGoodPool.freshItems(t0 + 6) { false }.map { it.guid })
    }
}
