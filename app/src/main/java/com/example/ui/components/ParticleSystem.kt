package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.random.Random

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val life: Float,
    val maxLife: Float,
    val type: ParticleType,
    val color: Color,
    val rotation: Float,
    val rotationSpeed: Float
)

enum class ParticleType { HEART, SPARKLE }

@Composable
fun ParticleSystem(
    trigger: Any,
    modifier: Modifier = Modifier
) {
    var particles by remember { mutableStateOf(emptyList<Particle>()) }
    var timeMillis by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        var lastTime = withFrameNanos { it }
        while (true) {
            val nanoTime = withFrameNanos { it }
            val dtSec = (nanoTime - lastTime) / 1_000_000_000f
            lastTime = nanoTime
            
            if (particles.isNotEmpty()) {
                val updated = particles.mapNotNull { p ->
                    val newLife = p.life - dtSec
                    if (newLife <= 0) null
                    else p.copy(
                        x = p.x + p.vx * dtSec * 60f,
                        y = p.y + p.vy * dtSec * 60f,
                        vy = p.vy + 0.3f * dtSec * 60f, // gravity
                        rotation = p.rotation + p.rotationSpeed * dtSec * 60f,
                        life = newLife
                    )
                }
                particles = updated
                timeMillis = nanoTime / 1_000_000L // trigger redraw
            }
        }
    }

    LaunchedEffect(trigger) {
        // Randomly generate particles on trigger change
        if (trigger != 0 && trigger != Unit && trigger != false && trigger != 0f) {
            val colors = listOf(Color(0xFFFF5252), Color(0xFFFF4081), Color(0xFFFFD740), Color(0xFF18FFFF), Color(0xFFE040FB))
            val newParticles = List(20) {
                val isHeart = Random.nextBoolean()
                Particle(
                    x = Random.nextFloat() * 40f - 20f, 
                    y = Random.nextFloat() * 20f - 10f,
                    vx = Random.nextFloat() * 12f - 6f,
                    vy = Random.nextFloat() * -15f - 5f,
                    life = 1.5f + Random.nextFloat() * 0.5f,
                    maxLife = 2f,
                    type = if (isHeart) ParticleType.HEART else ParticleType.SPARKLE,
                    color = colors.random(),
                    rotation = Random.nextFloat() * 360f,
                    rotationSpeed = Random.nextFloat() * 8f - 4f
                )
            }
            particles = particles + newParticles
        }
    }

    Canvas(modifier = modifier) {
        val t = timeMillis // read to enforce recomposition
        val centerX = size.width / 2
        val centerY = size.height / 2

        particles.forEach { p ->
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            translate(left = centerX + p.x, top = centerY + p.y) {
                rotate(degrees = p.rotation) {
                    if (p.type == ParticleType.HEART) {
                        drawHeart(p.color.copy(alpha = alpha), 24f)
                    } else {
                        drawSparkle(p.color.copy(alpha = alpha), 18f)
                    }
                }
            }
        }
    }
}

fun DrawScope.drawHeart(color: Color, size: Float) {
    val path = Path().apply {
        moveTo(0f, size / 4)
        cubicTo(-size, -size/2, -size/2, -size, 0f, -size/4)
        moveTo(0f, size / 4)
        cubicTo(size, -size/2, size/2, -size, 0f, -size/4)
    }
    drawPath(path, color)
}

fun DrawScope.drawSparkle(color: Color, size: Float) {
    val path = Path().apply {
        moveTo(0f, -size)
        quadraticBezierTo(size/4f, -size/4f, size, 0f)
        quadraticBezierTo(size/4f, size/4f, 0f, size)
        quadraticBezierTo(-size/4f, size/4f, -size, 0f)
        quadraticBezierTo(-size/4f, -size/4f, 0f, -size)
    }
    drawPath(path, color)
}
