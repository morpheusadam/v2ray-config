package com.v2ray.ang.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R
import com.v2ray.ang.automode.LastGoodPool
import com.v2ray.ang.handler.MmkvManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** One member of the live pool, ready to draw. */
data class PoolRow(val guid: String, val name: String, val proto: String, val pingMs: Long, val active: Boolean)

/** Short, non-identifying label: keeps the first 14 characters of the remark (or a masked host). */
internal fun poolLabel(remarks: String?, host: String?): String {
    val r = remarks?.trim().orEmpty()
    if (r.isNotEmpty()) return if (r.length > 14) r.take(14) + "…" else r
    val h = host?.trim().orEmpty()
    return if (h.length <= 4) "••••" else h.take(2) + "••••" + h.takeLast(2)
}

/** Reads the pool and the stored ping of each member. Cheap: two MMKV reads per row, no network. */
internal fun loadPoolRows(): List<PoolRow> {
    val sel = MmkvManager.getSelectServer()
    return LastGoodPool.snapshot().mapNotNull { it ->
        val p = it.profile ?: return@mapNotNull null
        PoolRow(
            guid = it.guid,
            name = poolLabel(p.remarks, p.server),
            proto = p.configType.name,
            pingMs = MmkvManager.decodeServerAffiliationInfo(it.guid)?.testDelayMillis ?: 0L,
            active = it.guid == sel,
        )
    }
}

/**
 * Compact read-only list of the current pool members (#8). Refreshes itself every 5 s from the
 * stored pool state; it never starts a test.
 */
@Composable
fun PoolCard() {
    var rows by remember { mutableStateOf<List<PoolRow>>(emptyList()) }
    LaunchedEffect(Unit) {
        while (true) {
            rows = withContext(Dispatchers.IO) { runCatching { loadPoolRows() }.getOrDefault(emptyList()) }
            delay(5_000)
        }
    }
    SecuroCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                SecuroLabel(text = stringResource(R.string.pool_title))
                Text(text = rows.size.toString(), style = Securo.Unit, color = Securo.TextSecondary)
            }
            if (rows.isEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(text = stringResource(R.string.pool_empty), style = Securo.Unit, color = Securo.TextSecondary)
            } else {
                rows.forEach { r ->
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = r.name, style = Securo.Unit,
                            color = if (r.active) Securo.Green else Securo.TextPrimary,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                        )
                        Text(text = r.proto, style = Securo.Unit, color = Securo.TextSecondary, modifier = Modifier.padding(horizontal = 8.dp))
                        Text(
                            text = if (r.pingMs > 0) "${r.pingMs}ms" else "-", style = Securo.Unit,
                            color = Securo.TextSecondary, modifier = Modifier.width(56.dp),
                        )
                        if (r.active) Text(text = stringResource(R.string.pool_active), style = Securo.Unit, color = Securo.Green)
                    }
                }
            }
        }
    }
}
