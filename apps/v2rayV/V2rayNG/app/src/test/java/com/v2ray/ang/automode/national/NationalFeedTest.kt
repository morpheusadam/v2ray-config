package com.v2ray.ang.automode.national

import com.v2ray.ang.automode.RemoteFeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NationalFeedTest {
    private fun feed(at: String, top: String = """{"u":"trojan://p@1.2.3.4:443","k":"1.2.3.4:443","s":90,"tier":1}""") =
        """{"v":1,"updatedAt":"$at","nextAt":"$at","ttlHours":1440,"top":[$top]}"""

    @Test fun `only a newer non-empty feed replaces the copy on the phone`() {
        val have = RemoteFeed.parse(feed("2027-01-05T00:00:00Z"))
        assertTrue(NationalFeed.newer(feed("2027-01-05T03:00:00Z"), have))
        assertFalse(NationalFeed.newer(feed("2027-01-04T00:00:00Z"), have))
        assertFalse(NationalFeed.newer(feed("2027-01-06T00:00:00Z", ""), have))
        assertFalse(NationalFeed.newer("<html>blocked</html>", have))
        assertTrue(NationalFeed.newer(feed("2027-01-04T00:00:00Z"), null))
    }

    @Test fun `mirrors are https and end with a slash`() {
        assertEquals(
            listOf("https://a.ir/x/", "https://b.ir/"),
            NationalFeed.parseMirrors("""{"v":1,"national":["https://a.ir/x","http://c.ir/","https://b.ir/","https://b.ir"]}"""),
        )
        assertTrue(NationalFeed.parseMirrors("""{"v":1,"national":[]}""").isEmpty())
        assertTrue(NationalFeed.parseMirrors("nope").isEmpty())
        assertTrue(NationalFeed.parseMirrors(null).isEmpty())
    }
}
