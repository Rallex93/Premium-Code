package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun PetProgressChart(
    dataPoints: List<Float>,
    modifier: Modifier = Modifier
) {
    var isLoading by remember { mutableStateOf(true) }
    var displayedData by remember { mutableStateOf<List<Float>>(emptyList()) }

    // Defer loading to prevent blocking
    LaunchedEffect(dataPoints) {
        isLoading = true
        delay(600) // Simulate deferred loading frame drop prevention
        displayedData = dataPoints
        isLoading = false
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                "Growth Trends", 
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            if (isLoading || displayedData.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val maxValue = displayedData.maxOrNull() ?: 100f
                    val minValue = displayedData.minOrNull() ?: 0f
                    val range = (maxValue - minValue).coerceAtLeast(1f)
                    
                    val stepX = size.width / (displayedData.size - 1).coerceAtLeast(1)
                    val chartHeight = size.height

                    val path = Path()
                    val points = mutableListOf<Offset>()

                    displayedData.forEachIndexed { index, value ->
                        val x = index * stepX
                        // Normalize y
                        val normalizedY = 1f - ((value - minValue) / range)
                        val y = normalizedY * chartHeight
                        
                        val offset = Offset(x, y)
                        points.add(offset)
                        
                        if (index == 0) {
                            path.moveTo(x, y)
                        } else {
                            path.lineTo(x, y)
                        }
                    }

                    // Draw the line
                    drawPath(
                        path = path,
                        color = Color(0xFF6200EA),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Draw points
                    points.forEach { point ->
                        drawCircle(
                            color = Color(0xFF03DAC5),
                            radius = 4.dp.toPx(),
                            center = point
                        )
                    }
                }
            }
        }
    }
}
