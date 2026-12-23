package com.v2ray.ang.automode.ai

import org.junit.Assert.*
import org.junit.Test

class StabilityLearnerTest {
    private val H = 3600_000L

    @Test fun betaUpdate() {
        val s = StabilityLearner(null)
        val now = 10 * H
        s.survived("fp", "sub", "b", now)
        s.survived("fp", "sub", "b", now)
        s.dropped("fp", "sub", "b", now)
        val (a, b) = s.posterior("fp", "sub", "b", now)
        assertTrue(a > b)
        assertTrue(s.mean("c:fp", now) > 0.5)
    }

    @Test fun hasObservationsOnlyForTheConfigItself() {
        val s = StabilityLearner(null)
        val now = 10 * H
        assertFalse(s.hasObservations("fp", now))
        s.survived("fp", "sub", "b", now)
        assertTrue(s.hasObservations("fp", now))
        assertFalse(s.hasObservations("other", now))
    }

    @Test fun decayHalvesEvidenceAfterSixHours() {
        val s = StabilityLearner(null)
        val t0 = 100 * H
        repeat(10) { s.survived("fp", "sub", "b", t0) }
        val fresh = s.mean("c:fp", t0)
        val later = s.mean("c:fp", t0 + 6 * H)
        val muchLater = s.mean("c:fp", t0 + 120 * H)
        assertTrue(fresh > later)
        assertTrue(later > muchLater)
        assertEquals(0.5, muchLater, 0.05)
    }

    @Test fun rankingOrderStableBeatsDropper() {
        val s = StabilityLearner(null)
        val t = 50 * H
        repeat(5) { s.survived("good", "sub", "b", t) }
        repeat(5) { s.dropped("bad", "sub", "b", t) }
        assertTrue(s.score("good", "sub", "b", t) > s.score("bad", "sub", "b", t))
        assertTrue(s.finalScore(0.8, 0.9) > s.finalScore(0.8, 0.1))
    }

    @Test fun newConfigInheritsSubPrior() {
        val s = StabilityLearner(null)
        val t = 50 * H
        repeat(8) { s.survived("old$it", "goodsub", "b", t) }
        repeat(8) { s.dropped("old2$it", "badsub", "b2", t) }
        assertTrue(s.score("new1", "goodsub", "b", t) > s.score("new2", "badsub", "b2", t))
    }

    @Test fun persistsThroughKeyValue() {
        val store = HashMap<String, String>()
        val kv = object : StabilityLearner.KeyValue {
            override fun get(key: String) = store[key]
            override fun put(key: String, value: String) { store[key] = value }
        }
        val s = StabilityLearner(kv)
        val t = System.currentTimeMillis()
        repeat(3) { s.survived("fp", "sub", "b", t) }
        s.save()
        assertTrue(StabilityLearner(kv).mean("c:fp", t) > 0.6)
        s.reset()
        assertEquals(0.5, StabilityLearner(kv).mean("c:fp", t), 1e-9)
    }

    @Test fun finalScoreRange() {
        val s = StabilityLearner(null)
        assertEquals(0.5, s.finalScore(1.0, 0.0), 1e-9)
        assertEquals(1.0, s.finalScore(1.0, 1.0), 1e-9)
    }
}
