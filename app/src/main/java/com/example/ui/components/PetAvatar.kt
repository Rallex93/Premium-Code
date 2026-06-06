package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.Pokemon

@Composable
fun PetAvatar(
    pet: Pokemon,
    modifier: Modifier = Modifier
) {
    // Determine mood
    val isSleeping = pet.isSleeping
    val isHungry = pet.hunger < 30f
    val isLowEnergy = pet.energy < 20f
    val isHappy = pet.happiness > 80f

    // Triggers
    var interactionTrigger by remember { mutableStateOf(0) }
    var previousHappiness by remember { mutableStateOf(pet.happiness) }
    
    if (pet.happiness > previousHappiness) {
        interactionTrigger++
        previousHappiness = pet.happiness
    } else if (pet.happiness < previousHappiness) {
        previousHappiness = pet.happiness
    }

    // Animations
    val infiniteTransition = rememberInfiniteTransition(label = "pet_animations")
    
    // Breathing
    val breathingDuration = if (isLowEnergy || isSleeping) 2500 else if (isHappy) 1000 else 1500
    val scaleY by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(breathingDuration, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing"
    )
    
    // Bouncing (if very happy)
    val floatY by infiniteTransition.animateFloat(
        initialValue = if (isHappy && !isSleeping) -10f else 0f,
        targetValue = if (isHappy && !isSleeping) 10f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isHappy) 800 else 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floating"
    )

    // Wiggle (if hungry)
    val rotation by infiniteTransition.animateFloat(
        initialValue = if (isHungry && !isSleeping) -3f else 0f,
        targetValue = if (isHungry && !isSleeping) 3f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wiggle"
    )

    // Glow
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        // Glow effect
        if (isHappy) {
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFD700).copy(alpha = glowAlpha),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Pet Image
        AsyncImage(
            model = pet.imageUrl,
            contentDescription = pet.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(220.dp)
                .offset(y = floatY.dp)
                .graphicsLayer(
                    scaleY = scaleY,
                    rotationZ = rotation
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (!isSleeping) {
                        interactionTrigger++
                    }
                }
                .then(if (isSleeping) Modifier.alpha(0.6f) else Modifier),
            colorFilter = if (isSleeping) ColorFilter.tint(Color.DarkGray, BlendMode.Multiply) else null
        )

        // Particles
        ParticleSystem(
            trigger = interactionTrigger,
            modifier = Modifier.fillMaxSize()
        )

        // Zzz particles if sleeping
        if (isSleeping) {
            Text(
                "Zzz...",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .offset(x = 60.dp, y = (-80).dp)
                    .graphicsLayer(scaleX = scaleY, scaleY = scaleY)
            )
        }
    }
}
