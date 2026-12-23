package com.v2ray.ang.automode

import com.v2ray.ang.enums.EConfigType
import org.junit.Assert.*
import org.junit.Test

class ScoreWeightsTest {
    private fun feat(proto: Int, grpc: Boolean = false, hist: Boolean = false, stab: Double = 0.5, pos: Double = 0.5) =
        ConfigFeatures(0.5, 0.5, 0.0, 0.0, 0.0, 0.5, proto, 0.0, 0.0, pos, grpc, stab, hist)

    @Test fun refitValuesPresent() {
        val h = ScoreWeights.DEFAULT_HISTORY
        val c = ScoreWeights.DEFAULT_COLD
        assertEquals(h.size, c.size)
        assertEquals(feat(0).toArray().size, h.size)
        assertEquals(1.20, h[7], 1e-9); assertEquals(-1.16, h[10], 1e-9); assertEquals(1.22, h[15], 1e-9)
        assertEquals(1.48, c[7], 1e-9); assertEquals(-1.31, c[10], 1e-9); assertEquals(0.0, c[15], 1e-9)
        assertEquals(0.43, h[1], 1e-9); assertEquals(0.56, c[1], 1e-9)
    }

    @Test fun protocolCodes() {
        assertEquals(ConfigFeatures.PROTO_SS, ConfigFeatures.protoCode(EConfigType.SHADOWSOCKS))
        assertEquals(ConfigFeatures.PROTO_TROJAN, ConfigFeatures.protoCode(EConfigType.TROJAN))
        assertEquals(ConfigFeatures.PROTO_OTHER, ConfigFeatures.protoCode(EConfigType.HYSTERIA2))
        assertTrue(ConfigFeatures.isGrpc("GRPC"))
        assertFalse(ConfigFeatures.isGrpc("ws"))
    }

    @Test fun shadowsocksBeatsTrojanInBothSets() {
        for (hist in listOf(false, true)) {
            val w = ScoreWeights.let { if (hist) it.DEFAULT_HISTORY else it.DEFAULT_COLD }
            val ss = ConfigScorer.pWorks(feat(ConfigFeatures.PROTO_SS, hist = hist), w)
            val tr = ConfigScorer.pWorks(feat(ConfigFeatures.PROTO_TROJAN, hist = hist), w)
            assertTrue(ss > tr)
        }
    }

    @Test fun coldSetIgnoresStabilityHistorySetUsesIt() {
        val good = feat(ConfigFeatures.PROTO_VLESS, hist = true, stab = 0.9)
        val bad = feat(ConfigFeatures.PROTO_VLESS, hist = true, stab = 0.1)
        assertTrue(ConfigScorer.pWorks(good, ScoreWeights.DEFAULT_HISTORY) > ConfigScorer.pWorks(bad, ScoreWeights.DEFAULT_HISTORY))
        assertEquals(ConfigScorer.pWorks(good, ScoreWeights.DEFAULT_COLD), ConfigScorer.pWorks(bad, ScoreWeights.DEFAULT_COLD), 1e-12)
        // No history: the stability slot is zero whatever the stored number says.
        assertEquals(0.0, feat(0, hist = false, stab = 0.9).toArray()[15], 0.0)
        assertEquals(2.0, feat(0, hist = true, stab = 1.0).toArray()[15], 1e-9)
    }

    @Test fun earlierInSubScoresHigher() {
        for (w in listOf(ScoreWeights.DEFAULT_HISTORY, ScoreWeights.DEFAULT_COLD)) {
            assertTrue(ConfigScorer.pWorks(feat(1, pos = 1.0), w) > ConfigScorer.pWorks(feat(1, pos = 0.0), w))
        }
    }

    @Test fun fastDefaults() {
        assertEquals(100, FastPlan.TOP_N)
        assertEquals(12, FastConnect.WORKERS)
        assertEquals(6L * 3600_000, LastGoodPool.TTL_MS)
    }
}
