package com.example.ui.components

import android.view.Choreographer
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun PerformanceDashboard() {
    var isExpanded by remember { mutableStateOf(false) }
    var fps by remember { mutableStateOf(0f) }
    var memoryUsage by remember { mutableStateOf("0 MB") }

    // Memory tracking
    LaunchedEffect(isExpanded) {
        if (isExpanded) {
            while (isActive) {
                val runtime = Runtime.getRuntime()
                val usedMemInMB = (runtime.totalMemory() - runtime.freeMemory()) / 1048576L
                val maxMemInMB = runtime.maxMemory() / 1048576L
                memoryUsage = "$usedMemInMB / $maxMemInMB MB"
                delay(1000)
            }
        }
    }

    // FPS tracking
    DisposableEffect(isExpanded) {
        var lastFrameTimeNanos: Long = 0
        var frameCount = 0
        var lastCalculateTime: Long = System.currentTimeMillis()

        val frameCallback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                val currentTime = System.currentTimeMillis()
                frameCount++
                if (currentTime - lastCalculateTime >= 1000) {
                    fps = frameCount.toFloat()
                    frameCount = 0
                    lastCalculateTime = currentTime
                }
                lastFrameTimeNanos = frameTimeNanos
                if (isExpanded) {
                    Choreographer.getInstance().postFrameCallback(this)
                }
            }
        }

        if (isExpanded) {
            Choreographer.getInstance().postFrameCallback(frameCallback)
        }

        onDispose {
            Choreographer.getInstance().removeFrameCallback(frameCallback)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp, end = 16.dp),
        contentAlignment = Alignment.TopEnd
    ) {
        Column(
            modifier = Modifier
                .background(Color.Black.copy(alpha = 0.7f), MaterialTheme.shapes.small)
                .padding(8.dp)
                .clickable { isExpanded = !isExpanded },
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = if (isExpanded) "Hide Perf Metrics" else "Show Perf Metrics",
                color = Color.Green,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
            
            if (isExpanded) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("FPS: ${fps.toInt()}", color = if (fps >= 55) Color.Green else Color.Red, style = MaterialTheme.typography.bodySmall)
                Text("RAM: $memoryUsage", color = Color.White, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
