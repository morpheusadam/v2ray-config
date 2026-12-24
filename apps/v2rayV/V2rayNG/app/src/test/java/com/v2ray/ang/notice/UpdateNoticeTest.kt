package com.v2ray.ang.notice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateNoticeTest {
    private val url = "https://github.com/morpheusadam/v2rayV/releases/download/v2.8.0/app.apk"

    @Test fun newerReleaseGivesRedNonDismissableInstallCard() {
        val n = UpdateNotice.build("2.8.0", url, "2.7.0")
        assertNotNull(n)
        n!!
        assertEquals("red", n.accent)
        assertFalse(n.dismissible)
        assertTrue(n.action!!.isInstall && n.action!!.isUsable)
        assertTrue(n.appliesTo(750))
    }

    @Test fun sameOrOlderOrMissingGivesNothing() {
        assertNull(UpdateNotice.build("2.7.0", url, "2.7.0"))
        assertNull(UpdateNotice.build("2.6.0", url, "2.7.0"))
        assertNull(UpdateNotice.build(null, url, "2.7.0"))
        assertNull(UpdateNotice.build("2.8.0", null, "2.7.0"))
        assertNull(UpdateNotice.build("2.8.0", "http://insecure/x.apk", "2.7.0"))
    }
}
