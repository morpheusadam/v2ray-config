package com.v2ray.ang.ui

import com.v2ray.ang.ui.dashboard.formatDuration
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatDurationTest {
    @Test fun countsUpFromZeroAndGrowsAnHourField() {
        assertEquals("0:00", formatDuration(0))
        assertEquals("0:00", formatDuration(-5_000))
        assertEquals("0:09", formatDuration(9_999))
        assertEquals("1:05", formatDuration(65_000))
        assertEquals("1:00:00", formatDuration(3_600_000))
    }
}
