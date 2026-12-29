package com.v2ray.ang.ui.dashboard

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Milliseconds since [startedAt] (elapsedRealtime), 0 when it is not set. Always read off the
 * clock rather than counted, so a dropped frame or a trip to another screen cannot skew it.
 */
@Composable
fun rememberElapsedSince(startedAt: Long): Long {
    var elapsed by remember(startedAt) { mutableLongStateOf(elapsedSince(startedAt)) }
    LaunchedEffect(startedAt) {
        while (startedAt > 0) {
            elapsed = elapsedSince(startedAt)
            delay(1000 - elapsed % 1000)
        }
    }
    return elapsed
}

private fun elapsedSince(startedAt: Long): Long =
    if (startedAt <= 0) 0 else (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(0)

/** `m:ss`, growing an hour field only when there is an hour to show. */
fun formatDuration(millis: Long): String {
    val total = (millis / 1000).coerceAtLeast(0)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s) else String.format(Locale.US, "%d:%02d", m, s)
}
