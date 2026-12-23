package com.v2ray.ang.automode.national

import org.junit.Assert.*
import org.junit.Test

class StarlinkRangesTest {
    @Test fun listLoaded() { assertTrue(StarlinkRanges.prefixCount() > 100) }
    @Test fun insideFirstPrefix() {
        assertTrue(StarlinkRanges.isStarlink("9.161.65.1"))
        assertTrue(StarlinkRanges.isStarlink("9.161.65.255"))
        assertTrue(StarlinkRanges.isStarlink("9.161.67.10")) // inside the /23 at .66
    }
    @Test fun outside() {
        assertFalse(StarlinkRanges.isStarlink("9.161.64.255"))
        assertFalse(StarlinkRanges.isStarlink("8.8.8.8"))
        assertFalse(StarlinkRanges.isStarlink("1.1.1.1"))
    }
    @Test fun garbageIsFalse() {
        assertFalse(StarlinkRanges.isStarlink("example.com"))
        assertFalse(StarlinkRanges.isStarlink("999.1.1.1"))
        assertFalse(StarlinkRanges.isStarlink("2001:db8::1"))
        assertFalse(StarlinkRanges.isStarlink(""))
    }
}
