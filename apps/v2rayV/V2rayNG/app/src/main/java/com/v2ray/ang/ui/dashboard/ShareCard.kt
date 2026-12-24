package com.v2ray.ang.ui.dashboard

import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R
import com.v2ray.ang.handler.SettingsManager
import com.v2ray.ang.util.QRCodeDecoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** A compact switch tile. [enabled] false draws it present but inert, for the placeholder. */
@Composable
fun SwitchTile(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    SecuroCard(modifier = modifier) {
        // The whole row flips the switch: people tap the title, not the small thumb.
        Row(
            modifier = Modifier.fillMaxWidth().toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                SecuroLabel(
                    text = title,
                    color = if (enabled) Securo.Green else Securo.TextSecondary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = Securo.Unit,
                    color = Securo.TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = Securo.Green,
                    checkedThumbColor = Securo.Background,
                    uncheckedTrackColor = Securo.Track,
                    uncheckedThumbColor = Securo.TextSecondary,
                    uncheckedBorderColor = Securo.CardBorder,
                    disabledUncheckedTrackColor = Securo.Track,
                    disabledUncheckedThumbColor = Securo.TextSecondary.copy(alpha = 0.5f),
                    disabledUncheckedBorderColor = Securo.CardBorder,
                ),
            )
        }
    }
}

/**
 * String for a detected line state, or "checking" while nothing has been detected yet.
 * When the line is national-only or cut and the mode is off, the hint to turn it on wins:
 * the app never switches the mode on by itself.
 */
fun nationalSubtitleRes(
    enabled: Boolean,
    state: com.v2ray.ang.automode.national.NetworkState?,
): Int {
    val s = state ?: return R.string.dashboard_national_detecting
    val restricted = s == com.v2ray.ang.automode.national.NetworkState.NATIONAL_ONLY ||
        s == com.v2ray.ang.automode.national.NetworkState.TOTAL
    if (restricted && !enabled) return R.string.dashboard_national_hint
    return when (s) {
        com.v2ray.ang.automode.national.NetworkState.OPEN -> R.string.national_state_open
        com.v2ray.ang.automode.national.NetworkState.FILTERED -> R.string.national_state_filtered
        com.v2ray.ang.automode.national.NetworkState.TIERED -> R.string.national_state_tiered
        com.v2ray.ang.automode.national.NetworkState.NATIONAL_ONLY -> R.string.national_state_national_only
        com.v2ray.ang.automode.national.NetworkState.TOTAL -> R.string.national_state_total
    }
}

/**
 * Two tiles side by side: sharing, and the national-internet switch. The second persists
 * the national pref and shows the state the detector saw on the real line.
 */
@Composable
fun ShareRow(
    shareEnabled: Boolean,
    onShareToggle: (Boolean) -> Unit,
    nationalEnabled: Boolean = false,
    nationalState: com.v2ray.ang.automode.national.NetworkState? = null,
    onNationalToggle: (Boolean) -> Unit = {},
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Securo.CardGap),
    ) {
        SwitchTile(
            title = stringResource(R.string.dashboard_share_title),
            subtitle = stringResource(
                if (shareEnabled) R.string.dashboard_share_on else R.string.dashboard_share_off
            ),
            checked = shareEnabled,
            enabled = true,
            onCheckedChange = onShareToggle,
            modifier = Modifier.weight(1f),
        )
        SwitchTile(
            title = stringResource(R.string.dashboard_national_title),
            subtitle = stringResource(nationalSubtitleRes(nationalEnabled, nationalState)),
            checked = nationalEnabled,
            enabled = true,
            onCheckedChange = onNationalToggle,
            modifier = Modifier.weight(1f),
        )
    }
}

/** Address, ports and QR of the shared proxy. Shown only while sharing is on. */
@Composable
fun ShareDetailsCard() {
    var ip by remember { mutableStateOf<String?>(null) }
    var looked by remember { mutableStateOf(false) }
    val socks = remember { SettingsManager.getSocksPort() }
    val http = remember { SettingsManager.getHttpPort() }

    // The hotspot can come up after the switch is flipped, so keep looking while shown.
    LaunchedEffect(Unit) {
        while (true) {
            ip = withContext(Dispatchers.IO) { ShareAddress.current() }
            looked = true
            delay(4000)
        }
    }

    val address = ip
    val qr = remember(address, socks) {
        address?.let { QRCodeDecoder.createQRCode(ShareAddress.proxyUri(it, socks), 512) }
    }

    SecuroCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = address ?: stringResource(
                        if (looked) R.string.dashboard_share_no_ip else R.string.dashboard_no_address
                    ),
                    style = Securo.ReadoutSmall,
                    color = Securo.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "SOCKS  $socks    HTTP  $http",
                    style = Securo.Unit,
                    color = Securo.Green,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.dashboard_share_hint),
                    style = Securo.Unit,
                    color = Securo.TextSecondary,
                )
            }
            if (qr != null) {
                Image(
                    bitmap = qr.asImageBitmap(),
                    contentDescription = stringResource(R.string.dashboard_share_qr),
                    modifier = Modifier
                        .size(112.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(6.dp),
                )
            }
        }
    }
}
