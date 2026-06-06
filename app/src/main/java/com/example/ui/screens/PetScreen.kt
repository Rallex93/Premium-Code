package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.CatchingPokemon
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.model.Pokemon
import com.example.viewmodel.PetViewModel
import com.example.ui.components.InteractionLogSheet

import android.Manifest
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.CameraSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.example.utils.MotionDetector
import java.util.concurrent.Executors
import androidx.lifecycle.compose.LocalLifecycleOwner

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PetScreen(
    onNavigateToPokedex: () -> Unit,
    onNavigateToCatch: () -> Unit,
    viewModel: PetViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val pet by viewModel.petState.collectAsStateWithLifecycle()
    val logs by viewModel.recentLogs.collectAsStateWithLifecycle()
    var showLogs by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    val recordAudioPermissionState = rememberPermissionState(Manifest.permission.RECORD_AUDIO)

    val voiceRecognizer = remember {
        com.example.utils.VoiceCommandRecognizer(
            context = context,
            onCommandReceived = { text ->
                val command = text.lowercase()
                when {
                    command.contains("feed") || command.contains("eat") || command.contains("food") -> viewModel.feed()
                    command.contains("play") || command.contains("game") -> viewModel.play()
                    command.contains("sleep") || command.contains("rest") -> viewModel.sleep()
                }
            },
            onListenStateChanged = { listening ->
                isListening = listening
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceRecognizer.destroy()
        }
    }

    LaunchedEffect(cameraPermissionState.status) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    DisposableEffect(cameraPermissionState.status.isGranted) {
        if (cameraPermissionState.status.isGranted) {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                
                val executor = Executors.newSingleThreadExecutor()
                imageAnalysis.setAnalyzer(executor, MotionDetector {
                    viewModel.play()
                })
                
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_FRONT_CAMERA,
                        imageAnalysis
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(context))
            
            onDispose {
                val future = ProcessCameraProvider.getInstance(context)
                future.addListener({
                    future.get().unbindAll()
                }, ContextCompat.getMainExecutor(context))
            }
        } else {
            onDispose {}
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HeaderSection(
                pet = pet,
                onNavigateToPokedex = onNavigateToPokedex,
                onNavigateToCatch = onNavigateToCatch,
                onShowLogs = { showLogs = true },
                onMicClick = {
                    if (recordAudioPermissionState.status.isGranted) {
                        if (isListening) voiceRecognizer.stopListening() else voiceRecognizer.startListening()
                    } else {
                        recordAudioPermissionState.launchPermissionRequest()
                    }
                },
                isListening = isListening
            )
            Spacer(modifier = Modifier.height(32.dp))
            com.example.ui.components.PetAvatar(pet = pet, modifier = Modifier.height(250.dp))
            Spacer(modifier = Modifier.height(16.dp))
            StatsSection(pet)
            Spacer(modifier = Modifier.height(24.dp))
            com.example.ui.components.PetProgressChart(
                dataPoints = listOf(
                    pet.health,
                    pet.happiness,
                    pet.energy,
                    pet.hunger,
                    pet.friendship
                )
            )
            Spacer(modifier = Modifier.height(32.dp))
            ActionsSection(viewModel)
        }
        
        com.example.ui.components.PerformanceDashboard()
    }

    if (showLogs) {
        InteractionLogSheet(
            logs = logs,
            onDismissRequest = { showLogs = false }
        )
    }
}

@Composable
fun HeaderSection(
    pet: Pokemon,
    onNavigateToPokedex: () -> Unit,
    onNavigateToCatch: () -> Unit,
    onShowLogs: () -> Unit,
    onMicClick: () -> Unit,
    isListening: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = pet.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Level ${pet.level} • ${pet.type.name}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
                shape = CircleShape,
                color = if (isListening) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(48.dp).clickable(onClick = onMicClick)
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Voice Command",
                    tint = if (isListening) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(48.dp).clickable(onClick = onNavigateToCatch)
            ) {
                Icon(
                    imageVector = Icons.Default.Camera,
                    contentDescription = "Catch",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(48.dp).clickable(onClick = onShowLogs)
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = "Logs",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(48.dp).clickable(onClick = onNavigateToPokedex)
            ) {
                Icon(
                    imageVector = Icons.Default.CatchingPokemon,
                    contentDescription = "Pokedex",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}



@Composable
fun StatsSection(pet: Pokemon) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatBar(label = "Health", value = pet.health, color = getDynamicColor(pet.health))
            StatBar(label = "Hunger", value = pet.hunger, color = getDynamicColor(pet.hunger))
            StatBar(label = "Energy", value = pet.energy, color = getDynamicColor(pet.energy))
            StatBar(label = "Happiness", value = pet.happiness, color = getDynamicColor(pet.happiness))
            StatBar(label = "Friendship", value = pet.friendship, color = Color(0xFFFF69B4)) // Pink
            
            // XP Bar
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "XP: ${pet.xp} / ${pet.maxXp}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            val animatedXpProgress by animateFloatAsState(
                targetValue = pet.xp.toFloat() / pet.maxXp,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                label = "xp progress"
            )
            LinearProgressIndicator(
                progress = { animatedXpProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
            )
        }
    }
}

@Composable
fun StatBar(label: String, value: Float, color: Color) {
    val animatedProgress by animateFloatAsState(
        targetValue = value / 100f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "$label progress"
    )

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${value.toInt()}%",
                style = MaterialTheme.typography.bodyLarge,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun ActionsSection(viewModel: PetViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ActionButton(
            icon = Icons.Default.Fastfood,
            label = "Feed",
            onClick = { viewModel.feed() }
        )
        ActionButton(
            icon = Icons.Default.SportsEsports,
            label = "Play",
            onClick = { viewModel.play() }
        )
        ActionButton(
            icon = Icons.Default.Bed,
            label = "Sleep",
            onClick = { viewModel.sleep() }
        )
    }
}

@Composable
fun ActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FilledIconButton(
            onClick = onClick,
            modifier = Modifier.size(64.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun getDynamicColor(value: Float): Color {
    val animatedColor by animateColorAsState(
        targetValue = when {
            value > 60f -> Color(0xFF4CAF50)
            value > 30f -> Color(0xFFFFC107)
            else -> Color(0xFFF44336)
        },
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "dynamic color"
    )
    return animatedColor
}
