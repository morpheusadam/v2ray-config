package com.v2ray.ang.ui.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * A dark rounded panel. Everything on the dashboard sits in one of these.
 */
@Composable
fun SecuroCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(Securo.CardRadius))
            .background(Securo.Card)
            .border(1.dp, Securo.CardBorder, RoundedCornerShape(Securo.CardRadius))
            .padding(18.dp)
    ) {
        content()
    }
}

/**
 * A pill that reads as something you press.
 *
 * The dashboard is not a Material surface, so it has no Material buttons; the first
 * attempt at "next connection" was a bare `TextButton`, which on a dark panel full of
 * labels looked like one more label. A press target has to announce itself — a filled
 * ground, a border and a shape nothing else on the screen has.
 *
 * @param subdued renders it as present but inert, for when pressing it would do nothing.
 */
@Composable
fun SecuroPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = Securo.Green,
    enabled: Boolean = true,
    subdued: Boolean = false,
) {
    val tint = if (enabled && !subdued) accent else Securo.TextSecondary
    val shape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .clip(shape)
            .background(tint.copy(alpha = if (enabled && !subdued) 0.14f else 0.06f))
            .border(1.dp, tint.copy(alpha = if (enabled && !subdued) 0.55f else 0.25f), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = Securo.Label, color = tint)
    }
}

@Composable
fun SecuroLabel(text: String, color: Color = Securo.TextSecondary, modifier: Modifier = Modifier) {
    Text(text = text, style = Securo.Label, color = color, modifier = modifier)
}

/**
 * The horizontal segmented meter under each figure. Same idea as the ring, unrolled.
 */
@Composable
fun SegmentedBar(
    fraction: Float,
    accent: Color,
    modifier: Modifier = Modifier,
    segments: Int = 22,
) {
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500),
        label = "segmented-bar",
    )

    Canvas(modifier = modifier.height(10.dp)) {
        val gap = size.width * 0.012f
        val segWidth = (size.width - gap * (segments - 1)) / segments
        val lit = (segments * animated).toInt()
        for (i in 0 until segments) {
            drawRect(
                color = if (i < lit) accent else Securo.Track,
                topLeft = Offset(i * (segWidth + gap), 0f),
                size = Size(segWidth, size.height),
            )
        }
    }
}

/**
 * The two-up cards: a label, a big figure with its unit, and a meter.
 */
@Composable
fun MetricCard(
    label: String,
    value: String,
    unit: String,
    accent: Color,
    fraction: Float,
    modifier: Modifier = Modifier,
) {
    SecuroCard(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SecuroLabel(label)

            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 10.dp)) {
                Text(text = value, style = Securo.ReadoutSmall, color = Securo.TextPrimary)
                Text(
                    text = unit,
                    style = Securo.Unit,
                    color = Securo.TextSecondary,
                    modifier = Modifier.padding(start = 6.dp, bottom = 4.dp),
                )
            }

            SegmentedBar(
                fraction = fraction,
                accent = accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
            )
        }
    }
}
