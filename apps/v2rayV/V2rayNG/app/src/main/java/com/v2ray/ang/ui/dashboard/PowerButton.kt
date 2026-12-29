package com.v2ray.ang.ui.dashboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R
import kotlin.math.cos
import kotlin.math.sin

enum class PowerPhase { IDLE, SEARCHING, CONNECTED }

val PowerPhase.accent: Color
    get() = when (this) {
        PowerPhase.IDLE -> Securo.TextSecondary
        PowerPhase.SEARCHING -> Securo.Violet
        PowerPhase.CONNECTED -> Securo.Green
    }

private const val DOTS = 45

/** The arc is open at the bottom, and the clock sits in the opening. */
private const val ARC_START = 140f
private const val ARC_SWEEP = 260f

/** How much of the arc the moving light covers while searching. */
private const val TAIL = 0.35f

/**
 * The one control that matters, with its clock: how long the search has been going, then how
 * long the connection has been up. The phase shows in the glyph and in the arc (dark, a moving
 * light, fully lit) as well as in the colour, so it survives colour blindness.
 */
@Composable
fun PowerButton(phase: PowerPhase, time: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val accent by animateColorAsState(phase.accent, tween(300), label = "power-accent")
    // Composed only while searching: an infinite transition runs a frame loop for as long as it exists.
    val head = if (phase == PowerPhase.SEARCHING) {
        val turn by rememberInfiniteTransition(label = "power-turn").animateFloat(
            initialValue = 0f,
            targetValue = 1f + TAIL,
            animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
            label = "power-head",
        )
        turn
    } else 0f

    Box(modifier = modifier.size(272.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val dot = 3.5.dp.toPx()
            val radius = size.minDimension / 2 - dot
            repeat(DOTS) { i ->
                val at = i / (DOTS - 1f)
                val lit = when (phase) {
                    PowerPhase.IDLE -> 0f
                    PowerPhase.CONNECTED -> 1f
                    PowerPhase.SEARCHING -> if (at <= head) (1f - (head - at) / TAIL).coerceAtLeast(0f) else 0f
                }
                val angle = Math.toRadians((ARC_START + ARC_SWEEP * at).toDouble())
                drawCircle(
                    color = lerp(Securo.Track, accent, lit),
                    radius = dot,
                    center = center + Offset((radius * cos(angle)).toFloat(), (radius * sin(angle)).toFloat()),
                )
            }
            // Rings of light around the core, strongest nearest to it.
            drawCircle(accent.copy(alpha = 0.10f), radius = 104.dp.toPx())
            drawCircle(accent.copy(alpha = 0.16f), radius = 82.dp.toPx())
            drawCircle(accent.copy(alpha = 0.28f), radius = 62.dp.toPx())
        }
        Box(
            modifier = Modifier
                .size(208.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(88.dp).background(accent, CircleShape), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(
                        if (phase == PowerPhase.SEARCHING) R.drawable.ic_stop_24dp else R.drawable.ic_power_settings_24dp
                    ),
                    // Names what the press does, not what the button is.
                    contentDescription = stringResource(
                        when (phase) {
                            PowerPhase.IDLE -> R.string.acc_start
                            PowerPhase.SEARCHING -> R.string.acc_stop_scan
                            PowerPhase.CONNECTED -> R.string.acc_stop
                        }
                    ),
                    tint = Securo.Background,
                    modifier = Modifier.size(40.dp),
                )
            }
        }
        if (phase != PowerPhase.IDLE) {
            Text(
                time,
                style = Securo.ReadoutSmall,
                color = Securo.TextPrimary,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}
