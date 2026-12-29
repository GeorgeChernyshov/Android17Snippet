package com.example.post37.ui.screen

import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import com.example.post37.R
import com.example.post37.ui.components.AppBar
import com.example.post37.ui.navigation.Screen
import com.example.post37.ui.theme.ThemePreviewWrapper
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MessageQueueScreen(onNextClick: () -> Unit) {
    val scope = rememberCoroutineScope()

    var isRunning by remember { mutableStateOf(false) }
    var deliveryTime by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = { AppBar(name = stringResource(Screen.MessageQueue.resourceId)) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Animation()
            Text(
                text = stringResource(R.string.message_queue_time),
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = deliveryTime?.let { "$it ms" } ?: "—",
                style = MaterialTheme.typography.displayMedium
            )

            Text(stringResource(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN)
                    R.string.message_queue_impl_non_blocking
                else R.string.message_queue_impl_blocking
            ))

            Button(
                enabled = !isRunning,
                onClick = {
                    scope.launch {
                        isRunning = true

                        try {
                            deliveryTime = runQueueExperiment()
                        } finally {
                            isRunning = false
                        }
                    }
                }
            ) {
                Text(stringResource(R.string.message_queue_button))
            }

            Button(onClick = onNextClick) {
                Text(stringResource(R.string.button_next))
            }
        }
    }
}

@Preview
@PreviewWrapper(ThemePreviewWrapper::class)
@Composable
fun Animation() {
    val transition = rememberInfiniteTransition()

    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1500,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        )
    )

    val color = MaterialTheme.colorScheme.primary

    Canvas(modifier = Modifier.size(200.dp)) {
        val radius = size.minDimension / 2 - 12.dp.toPx()

        drawCircle(
            color = color.copy(alpha = 0.2f),
            radius = radius,
            style = Stroke(width = 2.dp.toPx())
        )

        rotate(rotation) {
            drawCircle(
                color = color,
                radius = 10.dp.toPx(),
                center = center + Offset(radius, 0f)
            )
        }
    }
}

@Composable
@Preview
@PreviewWrapper(ThemePreviewWrapper::class)
fun MessageQueueScreenPreview() {
    MessageQueueScreen(onNextClick = {})
}

private suspend fun runQueueExperiment(): Long = withContext(Dispatchers.IO) {
    val looper = Looper.getMainLooper()
    val handler = Handler.createAsync(looper)
    val result = CompletableDeferred<Long>()

    synchronized(looper.queue) {
        val start = SystemClock.uptimeMillis()

        handler.post {
            result.complete(
                SystemClock.uptimeMillis() - start
            )
        }

        Thread.sleep(1_000)
    }

    result.await()
}