package com.v2ray.ang.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R
import com.v2ray.ang.automode.AutoModeStage

/** Stages drawn as steps, in order. [AutoModeStage.DONE] is the end, not a step. */
private val WAITING = setOf(AutoModeStage.NO_INTERNET, AutoModeStage.NO_ROUTE, AutoModeStage.NO_ANSWER)
private val STEPS = AutoModeStage.entries - AutoModeStage.DONE - WAITING

/** What the search is doing right now, in words, over a row of steps. */
@Composable
fun SearchProgress(stage: AutoModeStage, remainingMillis: Long = 0, modifier: Modifier = Modifier) {
    val index = STEPS.indexOf(stage).let { if (it < 0) STEPS.lastIndex else it }
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = stringResource(stageLabel(stage)), style = Securo.Body, color = Securo.TextPrimary, textAlign = TextAlign.Center)
        if (stage in WAITING) {
            val left = (remainingMillis + 999) / 1000
            if (left > 0) Text(stringResource(R.string.stage_next_try, left.toInt()), style = Securo.Body, color = Securo.TextSecondary)
            return@Column
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            STEPS.indices.forEach { i ->
                Box(
                    Modifier
                        .width(if (i == index) 24.dp else 12.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(if (i <= index) Securo.Violet else Securo.Track)
                )
            }
        }
    }
}

private fun stageLabel(stage: AutoModeStage): Int = when (stage) {
    AutoModeStage.RECHECKING -> R.string.stage_rechecking
    AutoModeStage.MEASURING -> R.string.stage_measuring
    AutoModeStage.ROUTING -> R.string.stage_routing
    AutoModeStage.FETCHING -> R.string.stage_fetching
    AutoModeStage.NO_INTERNET -> R.string.stage_no_internet
    AutoModeStage.NO_ROUTE -> R.string.stage_no_route
    AutoModeStage.NO_ANSWER -> R.string.stage_no_answer
    AutoModeStage.IMPORTING -> R.string.stage_importing
    AutoModeStage.PROBING -> R.string.stage_probing
    AutoModeStage.TUNNELING -> R.string.stage_tunneling
    AutoModeStage.MEASURING_SERVERS -> R.string.stage_measuring_servers
    AutoModeStage.DONE -> R.string.stage_done
}
