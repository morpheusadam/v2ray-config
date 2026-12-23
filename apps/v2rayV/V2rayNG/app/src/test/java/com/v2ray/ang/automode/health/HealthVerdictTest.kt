package com.v2ray.ang.automode.health

import org.junit.Assert.assertEquals
import org.junit.Test

class HealthVerdictTest {
    private fun base(samples: Int = 5, rtt: Double = 200.0, dev: Double = 10.0, kbps: Double = 1000.0) =
        HealthBaseline.Snapshot(rtt, dev, kbps, samples, 0)

    @Test fun unknownWithoutEnoughSamples() {
        assertEquals(Health.UNKNOWN, HealthVerdict.judge(null, 300, 500.0))
        assertEquals(Health.UNKNOWN, HealthVerdict.judge(base(samples = 2), 5000, 1.0))
    }

    @Test fun stableWithinThresholds() {
        assertEquals(Health.STABLE, HealthVerdict.judge(base(), 200, 1000.0))
        assertEquals(Health.STABLE, HealthVerdict.judge(base(), 320, 600.0)) // 200*1.5+20 = 320, 0.6x speed
    }

    @Test fun degradedBetweenStableAndBad() {
        assertEquals(Health.DEGRADED, HealthVerdict.judge(base(), 400, 1000.0)) // rtt 2x
        assertEquals(Health.DEGRADED, HealthVerdict.judge(base(), 200, 450.0)) // speed 0.45x
    }

    @Test fun badOnRttSpeedOrFailedProbe() {
        assertEquals(Health.BAD, HealthVerdict.judge(base(), 601, 1000.0)) // > 3x
        assertEquals(Health.BAD, HealthVerdict.judge(base(), 200, 299.0)) // < 0.3x
        assertEquals(Health.BAD, HealthVerdict.judge(base(), 200, 1000.0, probeOk = false))
        assertEquals(Health.BAD, HealthVerdict.judge(null, 0, 0.0))
    }

    @Test fun rttOnlyWhenNoThroughputSample() {
        assertEquals(Health.STABLE, HealthVerdict.judge(base(), 250, 0.0))
        assertEquals(Health.DEGRADED, HealthVerdict.judge(base(), 400, 0.0))
        assertEquals(Health.BAD, HealthVerdict.judge(base(), 700, 0.0))
    }
}
