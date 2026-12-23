package com.v2ray.ang.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R

/** One row of the golden basket on the dashboard. */
data class GoldenRow(val key: String, val label: String, val detail: String)

val GoldAccent = Color(0xFFE8B84A)

/** «گلدن کانفیگ»: configs that proved themselves across sessions. Tap one to connect (still gated). */
@Composable
fun GoldenCard(rows: List<GoldenRow>, onTap: (String) -> Unit) {
    SecuroCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                SecuroLabel(text = stringResource(R.string.golden_title), color = GoldAccent)
                Text(text = rows.size.toString(), style = Securo.Unit, color = GoldAccent)
            }
            if (rows.isEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(text = stringResource(R.string.golden_empty), style = Securo.Unit, color = Securo.TextSecondary)
            } else {
                rows.forEach { r ->
                    Spacer(Modifier.height(10.dp))
                    Column(modifier = Modifier.fillMaxWidth().clickable { onTap(r.key) }.padding(vertical = 2.dp)) {
                        Text(text = r.label, style = Securo.Unit, color = Securo.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(text = r.detail, style = Securo.Unit, color = Securo.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
