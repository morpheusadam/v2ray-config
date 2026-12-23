package com.v2ray.ang.automode

import org.junit.Assert.*
import org.junit.Test

class NameScoreTest {
    @Test fun persianDetected() {
        assertTrue(NameScore.hasPersian("سرور تهران"))
        assertFalse(NameScore.hasPersian("Server 12"))
        assertFalse(NameScore.hasPersian(null))
    }

    @Test fun templateIgnoresDigitsSoSiblingsMatch() {
        assertEquals(NameScore.template("Germany 12 fast"), NameScore.template("Germany 87 fast"))
    }

    @Test fun poolCountsTemplates() {
        val pool = NamePool()
        pool.add("s1", "Node 1")
        pool.add("s1", "Node 2")
        pool.add("s2", "Node 3")
        assertEquals(3, pool.count(NameScore.template("Node 9")))
    }

    @Test fun hashStable() {
        assertEquals(NameScore.hash64("abc"), NameScore.hash64("abc"))
        assertNotEquals(NameScore.hash64("abc"), NameScore.hash64("abd"))
    }
}
