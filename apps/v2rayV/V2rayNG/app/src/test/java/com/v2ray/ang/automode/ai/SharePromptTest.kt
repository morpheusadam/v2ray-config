package com.v2ray.ang.automode.ai

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SharePromptTest {
    private val d = SharePrompt.DAY_MS
    private val t0 = 10_000 * d

    @Test fun neverOnFirstLaunch() = assertFalse(SharePrompt.due(0, 0, false, false, t0))
    @Test fun notBeforeThreeDays() = assertFalse(SharePrompt.due(t0, 0, false, false, t0 + 3 * d - 1))
    @Test fun firstAskAfterThreeDays() = assertTrue(SharePrompt.due(t0, 0, false, false, t0 + 3 * d))
    @Test fun thenOnlyAfterSevenDays() {
        assertFalse(SharePrompt.due(t0, t0 + 3 * d, false, false, t0 + 9 * d))
        assertTrue(SharePrompt.due(t0, t0 + 3 * d, false, false, t0 + 10 * d))
    }
    @Test fun neverWhileConnectingOrAfterNever() {
        assertFalse(SharePrompt.due(t0, 0, false, true, t0 + 30 * d))
        assertFalse(SharePrompt.due(t0, 0, true, false, t0 + 30 * d))
    }
}
