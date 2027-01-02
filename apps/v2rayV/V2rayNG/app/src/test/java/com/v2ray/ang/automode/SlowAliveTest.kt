package com.v2ray.ang.automode

import com.v2ray.ang.automode.national.NationalGateLogic
import com.v2ray.ang.automode.sup.LiveTiming
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

/** Cut line of 2 Jan 2027: working servers opened a page in up to 8.5 s, so no limit on that path may be shorter. */
class SlowAliveTest {
    private val slowestWorkingMs = 8_500L

    @Test fun cutProbeOutlastsTheSlowestWorkingServer() = assertTrue(FastConnect.CUT_PROBE_MS > slowestWorkingMs)
    @Test fun liveCheckOutlastsItToo() = assertTrue(LiveTiming.PATIENT_MS > slowestWorkingMs)
    @Test fun nationalGateLeavesTimeForThePageAndTheDownload() = assertTrue(NationalGateLogic.CAP_MS >= 2 * slowestWorkingMs)
    @Test fun aStreamStalledByAFilterIsNotAlive() = assertTrue(LiveTiming.ALIVE_BYTES > 16 * 1024)
    @Test fun theShortSampleIsEnoughForTheJudge() = assertTrue(LiveTiming.CUT_SAMPLE_BYTES >= LiveCheck.MIN_BYTES)
    @Test
    fun theSpareIsReadySoonerOnACutLine() {
        fun due(cut: Boolean) = com.v2ray.ang.automode.sup.StandbyLogic.due(null, 1_040_000L, 0L, 1_000_000L, "live", null, cut)
        assertTrue(due(true))
        assertFalse(due(false))
    }

    @Test fun searchesRestLongerThanOneHealthTick() = assertTrue(LiveTiming.ALONE_HOLD_MS >= 4 * LiveTiming.HEALTH_MS)

    @Test
    fun aWorkingServerIsLeftOnlyForAClearlyFasterOne() {
        fun better(live: Double, other: Double) = HealthHysteresis().mayPrefer(live, other, 1_000L, LiveTiming.CLEARLY_FASTER)
        assertFalse(better(100.0, 190.0))
        assertTrue(better(100.0, 200.0))
        assertTrue(better(0.0, 5.0))
        assertFalse(better(0.0, 0.0))
    }

    @Test
    fun `on a cut the spare is checked again sooner and believed for a shorter time`() {
        val s = com.v2ray.ang.automode.sup.Standby("b", "fb", 1_000_000L, 50.0)
        val l = com.v2ray.ang.automode.sup.StandbyLogic
        fun at(ms: Long) = s.verifiedAt + ms
        assertTrue(l.isValid(s, at(290_000), "a", "fa", cut = true))
        assertFalse(l.isValid(s, at(310_000), "a", "fa", cut = true))
        assertTrue(l.isValid(s, at(310_000), "a", "fa"))
        assertFalse(l.due(s, at(170_000), 0, 1, "a", "fa", cut = true))
        assertTrue(l.due(s, at(190_000), 0, 1, "a", "fa", cut = true))
        assertFalse(l.due(s, at(190_000), 0, 1, "a", "fa"))
    }
}
