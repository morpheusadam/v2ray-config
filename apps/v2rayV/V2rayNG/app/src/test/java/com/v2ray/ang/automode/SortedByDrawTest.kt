package com.v2ray.ang.automode

import org.junit.Assert.assertEquals
import org.junit.Test

class SortedByDrawTest {
    @Test fun randomKeyNeverBreaksTheSort() {
        val items = (0 until 500).toList()
        repeat(300) { assertEquals(items, items.sortedByDrawDescending { Math.random() }.sorted()) }
    }

    @Test fun bestFirst() = assertEquals(listOf(3, 2, 1), listOf(2, 3, 1).sortedByDrawDescending { it.toDouble() })
}
