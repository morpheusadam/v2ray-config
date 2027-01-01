package com.v2ray.ang.automode

import org.junit.Assert.assertEquals
import org.junit.Test

class SoftLiveTest {
    private fun at(now: Long, kbps: Double, bytes: Long) = FastConnect.softReadyAt(0, now, kbps, bytes)

    @Test
    fun slowButSolidServerWaitsThreeSeconds() = assertEquals(8_000L, at(5_000, 190.0, 262_144))

    @Test
    fun aFewKilobytesProveNoSpeed() = assertEquals(12_000L, at(5_000, 246.0, 12_607))

    @Test
    fun lateFindGoesLiveAtOnce() {
        assertEquals(15_000L, at(15_000, 59.0, 15_396))
        assertEquals(15_000L, at(15_000, 190.0, 262_144))
    }
}
