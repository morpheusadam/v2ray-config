package com.v2ray.ang.automode

import com.v2ray.ang.automode.sup.LiveTiming
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FailureCheckTest {
    @Test fun fiveDistinctHostsInWindowTrigger() {
        val w = FailureWindow()
        for (i in 1..4) assertFalse(w.onFailure("h$i.com", 1_000L * i))
        assertTrue(w.onFailure("h5.com", 6_000))
    }

    @Test fun sameHostRepeatedNeverTriggers() {
        val w = FailureWindow()
        for (i in 1..20) assertFalse(w.onFailure("same.com", 100L * i))
    }

    @Test fun oldFailuresAgeOut() {
        val w = FailureWindow()
        for (i in 1..4) w.onFailure("h$i.com", 1_000L * i)
        assertFalse(w.onFailure("h5.com", 40_000))
    }

    @Test fun successResetsTheBurst() {
        val w = FailureWindow()
        for (i in 1..4) w.onFailure("h$i.com", 1_000L * i)
        w.onSuccess()
        assertFalse(w.onFailure("h5.com", 6_000))
    }

    @Test fun cooldownSuppressesRepeatTriggers() {
        val w = FailureWindow()
        for (i in 1..5) w.onFailure("a$i.com", 1_000L * i)
        for (i in 1..5) assertFalse(w.onFailure("b$i.com", 10_000L + i))
        val fired = (1..5).map { w.onFailure("c$it.com", 70_000L + it) }
        assertTrue(fired.last())
    }

    @Test fun parsesCoreLogLines() {
        assertEquals("example.com", FailureLog.failedHost("A [Warning] app/proxyman/outbound: failed to process outbound traffic > proxy/vless: failed to open connection to tcp:example.com:443"))
        assertNull(FailureLog.failedHost("from 1.2.3.4:5 accepted tcp:example.com:443 [proxy]"))
        assertTrue(FailureLog.isSuccess("from 1.2.3.4:5 accepted tcp:example.com:443 [proxy]"))
        assertFalse(FailureLog.isSuccess("failed to dial tcp:example.com:443"))
    }

    @Test fun nudgeRateLimit() {
        assertTrue(LiveTiming.mayNudge(0L, 1_000_000L))
        assertFalse(LiveTiming.mayNudge(1_000_000L, 1_005_000L))
        assertTrue(LiveTiming.mayNudge(1_000_000L, 1_010_000L))
    }

    @Test fun nudgeNeverPullsTheProbeInsideTheHoldOff() {
        // no hold-off: the probe is pulled forward to now
        assertEquals(1_000L, LiveTiming.nudgedHealthAt(31_000L, 1_000L, 0L))
        // switch hold-off active (debounce): the nudge must not undercut it
        assertEquals(20_000L, LiveTiming.nudgedHealthAt(31_000L, 1_000L, 20_000L))
        // never later than the planned probe when the hold-off is already over
        assertEquals(5_000L, LiveTiming.nudgedHealthAt(5_000L, 9_000L, 0L))
    }

    @Test fun onlyDeadDropsCountTowardsPoolDemotion() {
        assertFalse(LiveTiming.countsAsEarlyDrop(LiveVerdict.SLOW))
        assertTrue(LiveTiming.countsAsEarlyDrop(LiveVerdict.ZOMBIE))
    }
}
