package com.v2ray.ang.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.v2ray.ang.AppConfig
import com.v2ray.ang.R
import com.v2ray.ang.automode.AutoModeStage
import com.v2ray.ang.util.Utils
import java.util.Locale

/**
 * The screen the app opens on. Its first view answers one question, "am I connected?", and
 * offers one action. Everything a normal day does not need sits folded under "more".
 *
 * Deliberately not a Material surface: a fixed dark panel with its own palette, the same
 * whichever theme the rest of the app is running in.
 */
@Composable
fun DashboardScreen(
    state: DashboardState,
    autoModeRunning: Boolean,
    autoModeStage: AutoModeStage,
    onTogglePower: () -> Unit,
    onNextConnection: () -> Unit,
    onAutoModeSettings: () -> Unit,
    onOpenServers: () -> Unit,
    onOpenMenu: () -> Unit,
    onShareToggle: (Boolean) -> Unit = {},
    onNationalToggle: (Boolean) -> Unit = {},
    onSmartLineToggle: (Boolean) -> Unit = {},
    onNoticeAction: () -> Unit = {},
    onNoticeDismiss: () -> Unit = {},
    golden: List<GoldenRow> = emptyList(),
    onGoldenTap: (String) -> Unit = {},
) {
    // Connected wins: a run still filling the reserve behind a live tunnel is not a connection in progress.
    val phase = when {
        state.connected -> PowerPhase.CONNECTED
        state.connecting || autoModeRunning -> PowerPhase.SEARCHING
        else -> PowerPhase.IDLE
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Securo.Background)
            .background(Brush.verticalGradient(0f to phase.accent.copy(alpha = 0.14f), 0.5f to Color.Transparent))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = Securo.ScreenPadding)
                .padding(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(Securo.CardGap),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BarIcon(R.drawable.ic_menu_24dp, R.string.acc_open_menu, onOpenMenu)
                Text(stringResource(R.string.app_name), style = Securo.Title, color = Securo.TextPrimary)
                BarIcon(R.drawable.ic_servers_24dp, R.string.dashboard_open_servers, onOpenServers)
            }

            NoticeCard(notice = state.notice, onAction = onNoticeAction, onDismiss = onNoticeDismiss)

            // Searching with no run left means the server is chosen and its tunnel is coming up.
            Hero(state, phase, if (autoModeRunning) autoModeStage else AutoModeStage.DONE, onTogglePower)

            if (state.connected) {
                SpeedCard(state)
                HealthLine(connected = true, measuring = autoModeRunning)
                SecuroPillButton(
                    text = if (state.reserveTotal > 0 && state.reservePosition > 0) {
                        stringResource(R.string.dashboard_next_connection_n, state.reservePosition, state.reserveTotal)
                    } else {
                        stringResource(R.string.dashboard_next_connection)
                    },
                    onClick = onNextConnection,
                    // Nothing to move to until the run in flight has produced it.
                    enabled = !autoModeRunning,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            TogglesCard(
                shareEnabled = state.shareEnabled,
                onShareToggle = onShareToggle,
                nationalEnabled = state.nationalEnabled,
                nationalState = state.nationalState,
                onNationalToggle = onNationalToggle,
                smartLine = state.smartLine,
                onSmartLineToggle = onSmartLineToggle,
            )
            if (state.shareEnabled) ShareDetailsCard()

            More(state, golden, onGoldenTap, onAutoModeSettings)
        }
        GithubLink(Modifier.align(Alignment.CenterHorizontally).navigationBarsPadding())
    }
}

@Composable
private fun GithubLink(modifier: Modifier) {
    val context = LocalContext.current
    Row(
        modifier = modifier
            .clickable(role = Role.Button, onClick = { Utils.openUri(context, AppConfig.PROJECT_URL) })
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_source_code_24dp), "GitHub", tint = Securo.Green, modifier = Modifier.size(18.dp))
        Text(stringResource(R.string.dashboard_footer), style = Securo.Label, color = Securo.TextPrimary)
    }
}

@Composable
private fun BarIcon(icon: Int, description: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(painterResource(icon), stringResource(description), tint = Securo.TextPrimary, modifier = Modifier.size(24.dp))
    }
}

/** Status, the button with its clock, and one line under it: where you are, or what is happening. */
@Composable
private fun Hero(state: DashboardState, phase: PowerPhase, stage: AutoModeStage, onTogglePower: () -> Unit) {
    val searched = rememberElapsedSince(state.searchStartedAt)
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(
                when (phase) {
                    PowerPhase.CONNECTED -> R.string.dashboard_connected
                    // Only a run that ends in a connection may say "connecting"; a refresh is a scan.
                    PowerPhase.SEARCHING -> if (state.connecting) R.string.dashboard_connecting else R.string.dashboard_scanning
                    PowerPhase.IDLE -> R.string.dashboard_not_connected
                }
            ),
            style = Securo.Headline,
            color = phase.accent,
        )
        Spacer(Modifier.height(20.dp))
        PowerButton(
            phase = phase,
            time = formatDuration(if (phase == PowerPhase.CONNECTED) state.elapsedMillis else searched),
            onClick = onTogglePower,
        )
        Spacer(Modifier.height(20.dp))
        // Fixed height, so the cards below do not jump as the phase changes.
        Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.TopCenter) {
            when (phase) {
                PowerPhase.SEARCHING -> SearchProgress(stage)
                PowerPhase.CONNECTED -> ExitLine(state)
                PowerPhase.IDLE -> Text(
                    stringResource(R.string.dashboard_tap_to_connect),
                    style = Securo.Body,
                    color = Securo.TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun ExitLine(state: DashboardState) {
    val code = state.country ?: state.serverCountry
    val flag = countryFlag(code)
    val locale = LocalConfiguration.current.locales[0]
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (flag != null) {
            Text("$flag  ${Locale("", code!!).getDisplayCountry(locale)}", style = Securo.Title, color = Securo.TextPrimary)
        }
        Text(
            text = state.ipAddress ?: stringResource(R.string.dashboard_no_address),
            style = Securo.Body,
            color = Securo.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SpeedCard(state: DashboardState) {
    SecuroCard(Modifier.fillMaxWidth()) {
        Row {
            SpeedFigure(R.string.dashboard_download, state.downSpeed, Securo.Green, Modifier.weight(1f))
            SpeedFigure(R.string.dashboard_upload, state.upSpeed, Securo.Violet, Modifier.weight(1f))
        }
    }
}

@Composable
private fun SpeedFigure(label: Int, bytesPerSecond: Long, accent: Color, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        SecuroLabel(stringResource(label), color = accent)
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 4.dp)) {
            Text(formatSpeedValue(bytesPerSecond), style = Securo.ReadoutSmall, color = Securo.TextPrimary)
            Text("KB/s", style = Securo.Unit, color = Securo.TextSecondary, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
        }
    }
}

/** Everything a normal day does not need: measured speeds, Auto Mode settings, golden and live pool. */
@Composable
private fun More(
    state: DashboardState,
    golden: List<GoldenRow>,
    onGoldenTap: (String) -> Unit,
    onAutoModeSettings: () -> Unit,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    val turn by animateFloatAsState(if (open) 180f else 0f, label = "more")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) { open = !open }
            .padding(horizontal = 8.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.dashboard_more), style = Securo.Body, color = Securo.TextSecondary)
        Icon(
            painterResource(R.drawable.ic_expand_more_24dp),
            contentDescription = null,
            tint = Securo.TextSecondary,
            modifier = Modifier.size(24.dp).rotate(turn),
        )
    }
    AnimatedVisibility(open) {
        Column(verticalArrangement = Arrangement.spacedBy(Securo.CardGap)) {
            // Side by side on one scale: the pair is the answer to "is this server any good".
            Row(horizontalArrangement = Arrangement.spacedBy(Securo.CardGap)) {
                val scale = maxOf(state.lineMbps, state.vpnMbps)
                MetricCard(
                    label = stringResource(R.string.dashboard_line_speed),
                    value = formatMeasured(state.lineMbps),
                    unit = "MB/s",
                    accent = Securo.Violet,
                    fraction = ratioOf(state.lineMbps, scale),
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    label = stringResource(R.string.dashboard_vpn_speed),
                    value = formatMeasured(state.vpnMbps),
                    unit = "MB/s",
                    accent = Securo.Green,
                    fraction = ratioOf(state.vpnMbps, scale),
                    modifier = Modifier.weight(1f),
                )
            }
            SecuroPillButton(
                text = stringResource(R.string.automode_acc_settings),
                onClick = onAutoModeSettings,
                modifier = Modifier.fillMaxWidth(),
            )
            GoldenCard(rows = golden, onTap = onGoldenTap)
            PoolCard()
        }
    }
}

private fun ratioOf(value: Double, max: Double): Float =
    if (max <= 0.0) 0f else (value / max).toFloat().coerceIn(0f, 1f)
