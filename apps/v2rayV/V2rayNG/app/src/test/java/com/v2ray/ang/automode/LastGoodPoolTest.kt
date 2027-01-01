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
    @After fun tearDown() { LastGoodPool.useStore(null); LastGoodPool.maxOverride = null }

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

    @Test
    fun oneMissIsForgivenTwoAreNot() {
        LastGoodPool.record("a", prof(1), t0)
        LastGoodPool.miss("a")
        assertEquals(1, LastGoodPool.freshItems(t0 + 1) { false }.size)
        LastGoodPool.miss("a")
        assertEquals(0, LastGoodPool.freshItems(t0 + 1) { false }.size)
    }

    @Test fun reRecordMovesToEndWithoutDuplicate() {
        LastGoodPool.record("a", prof(1), t0)
        LastGoodPool.record("b", prof(2), t0)
        LastGoodPool.record("a", prof(1), t0 + 5)
        assertEquals(listOf("b", "a"), LastGoodPool.freshItems(t0 + 6) { false }.map { it.guid })
    }

    private fun typed(n: Int, type: com.v2ray.ang.enums.EConfigType, security: String? = null, network: String? = null) =
        ProfileItem.create(type).also {
            it.server = "h$n.example.com"; it.serverPort = "443"
            it.security = security; it.network = network
        }

    @Test fun maxIsClampedToThreeToTen() {
        LastGoodPool.maxOverride = 1; assertEquals(3, LastGoodPool.max())
        LastGoodPool.maxOverride = 99; assertEquals(10, LastGoodPool.max())
        LastGoodPool.maxOverride = 8; assertEquals(8, LastGoodPool.max())
    }

    @Test fun smallerMaxEvictsOldest() {
        LastGoodPool.maxOverride = 3
        for (i in 1..5) LastGoodPool.record("g$i", prof(i), t0 + i)
        assertEquals(listOf("g3", "g4", "g5"), LastGoodPool.freshItems(t0 + 10) { false }.map { it.guid })
    }

    @Test fun keepsTheOnlyRealityMemberWhenEvicting() {
        LastGoodPool.maxOverride = 3
        LastGoodPool.record("r", typed(1, com.v2ray.ang.enums.EConfigType.VLESS, "reality", "tcp"), t0 + 1)
        for (i in 2..5) LastGoodPool.record("g$i", typed(i, com.v2ray.ang.enums.EConfigType.VLESS, "none", "tcp"), t0 + i)
        val got = LastGoodPool.freshItems(t0 + 10) { false }.map { it.guid }
        assertEquals(3, got.size)
        assert("r" in got)
        assert("g5" in got)
    }

    @Test fun keepsTheOnlyTcpMemberAgainstUdpFlood() {
        LastGoodPool.maxOverride = 3
        LastGoodPool.record("tcp", typed(1, com.v2ray.ang.enums.EConfigType.VLESS, "none", "tcp"), t0 + 1)
        for (i in 2..5) LastGoodPool.record("u$i", typed(i, com.v2ray.ang.enums.EConfigType.HYSTERIA2), t0 + i)
        val got = LastGoodPool.freshItems(t0 + 10) { false }.map { it.guid }
        assert("tcp" in got)
        assertEquals(3, got.size)
    }

    @Test fun udpDemotedAfterTwoEarlyDrops() {
        val u = typed(1, com.v2ray.ang.enums.EConfigType.HYSTERIA2)
        LastGoodPool.record("u", u, t0)
        LastGoodPool.record("t", prof(2), t0 + 1)
        LastGoodPool.noteEarlyDrop(u, 10_000, t0 + 2)
        assertEquals(false, LastGoodPool.isDemoted(u, t0 + 3))
        assertEquals(listOf("u", "t"), LastGoodPool.demotedLast(LastGoodPool.freshItems(t0 + 3) { false }, t0 + 3).map { it.guid })
        LastGoodPool.noteEarlyDrop(u, 10_000, t0 + 4)
        assertEquals(true, LastGoodPool.isDemoted(u, t0 + 5))
        assertEquals(listOf("t", "u"), LastGoodPool.demotedLast(LastGoodPool.freshItems(t0 + 5) { false }, t0 + 5).map { it.guid })
    }

    @Test fun lateDropsAndTcpDropsDoNotDemote() {
        val u = typed(1, com.v2ray.ang.enums.EConfigType.HYSTERIA2)
        LastGoodPool.noteEarlyDrop(u, 120_000, t0); LastGoodPool.noteEarlyDrop(u, 120_000, t0 + 1)
        assertEquals(false, LastGoodPool.isDemoted(u, t0 + 2))
        val t = prof(3)
        LastGoodPool.noteEarlyDrop(t, 5_000, t0); LastGoodPool.noteEarlyDrop(t, 5_000, t0 + 1)
        assertEquals(false, LastGoodPool.isDemoted(t, t0 + 2))
    }

    @Test fun demotionExpires() {
        val u = typed(1, com.v2ray.ang.enums.EConfigType.HYSTERIA2)
        LastGoodPool.noteEarlyDrop(u, 1_000, t0); LastGoodPool.noteEarlyDrop(u, 1_000, t0 + 1)
        assertEquals(true, LastGoodPool.isDemoted(u, t0 + 2))
        assertEquals(false, LastGoodPool.isDemoted(u, t0 + 2 + PoolDiversity.DROP_TTL_MS))
    }
}
