package com.additionalany.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Live ticking hh:mm:ss countdown with a small per-digit-group slide
 * animation each time a segment changes, so the timer feels alive rather
 * than just re-rendering text every second. */
@Composable
fun CountdownTimer(
    endTimeMillis: Long,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit = {}
) {
    var remaining by remember(endTimeMillis) {
        mutableLongStateOf(endTimeMillis - System.currentTimeMillis())
    }

    LaunchedEffect(endTimeMillis) {
        while (remaining > 0) {
            delay(1000)
            remaining = endTimeMillis - System.currentTimeMillis()
        }
        onFinished()
    }

    if (remaining <= 0) return

    val totalSeconds = remaining / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    Row(modifier = modifier) {
        TimerSegment("%02d".format(hours))
        Text(":", style = MaterialTheme.typography.labelLarge)
        TimerSegment("%02d".format(minutes))
        Text(":", style = MaterialTheme.typography.labelLarge)
        TimerSegment("%02d".format(seconds))
    }
}

@Composable
private fun TimerSegment(value: String) {
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            (slideInVertically(animationSpec = tween(220)) { it } togetherWith
                slideOutVertically(animationSpec = tween(220)) { -it })
        },
        label = "timer_segment"
    ) { animatedValue ->
        Text(
            text = animatedValue,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}
