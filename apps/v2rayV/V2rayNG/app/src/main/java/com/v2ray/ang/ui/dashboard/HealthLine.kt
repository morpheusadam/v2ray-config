package com.v2ray.ang.ui.dashboard

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import com.v2ray.ang.automode.health.Health
import com.v2ray.ang.automode.health.HealthGuard
import com.v2ray.ang.automode.health.HealthStatus
import com.v2ray.ang.handler.MmkvManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** One small line: how the active config compares with its own baseline (ping and speed). */
@Composable
fun HealthLine(connected: Boolean, measuring: Boolean, modifier: Modifier = Modifier) {
    if (!connected && !measuring) return
    val status by produceState<HealthStatus?>(null, connected, measuring) {
        while (true) {
            value = withContext(Dispatchers.IO) { HealthGuard.status(MmkvManager.getSelectServer()) }
            delay(4_000)
        }
    }
    val st = status
    val (label, color) = when {
        st == null -> stringResource(R.string.health_measuring) to Securo.TextSecondary
        st.verdict == Health.BAD -> stringResource(R.string.health_bad_switched) to Securo.Red
        st.verdict == Health.DEGRADED -> stringResource(R.string.health_degraded) to Securo.Violet
        st.verdict == Health.STABLE -> stringResource(R.string.health_stable) to Securo.Green
        else -> stringResource(R.string.health_measuring) to Securo.TextSecondary
    }
    val detail = if (st == null) "" else stringResource(
        R.string.health_detail, st.rttMs, st.baseRttMs, st.kbps.toInt(), st.baseKbps.toInt(),
    )
    Row(modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
        Text(label, color = color, fontSize = 12.sp, maxLines = 1)
        if (detail.isNotEmpty() && st != null && st.baseRttMs > 0) {
            Text("  " + detail, color = Securo.TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
