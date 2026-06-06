package com.example.ui.screens

import android.Manifest
import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CatchScreen(
    onNavigateBack: () -> Unit,
    viewModel: com.example.viewmodel.CatchViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (cameraPermissionState.status.isGranted) {
            CameraPreview()
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Camera permission required", color = Color.White)
            }
        }
        
        CatchOverlay(onNavigateBack, viewModel)
    }
}

@Composable
fun CameraPreview() {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                
                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner, cameraSelector, preview
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        },
        onRelease = { view ->
            val future = ProcessCameraProvider.getInstance(view.context)
            future.addListener({
                future.get().unbindAll()
            }, ContextCompat.getMainExecutor(view.context))
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun CatchOverlay(onNavigateBack: () -> Unit, viewModel: com.example.viewmodel.CatchViewModel) {
    var throwing by remember { mutableStateOf(false) }
    var throwResult by remember { mutableStateOf<Boolean?>(null) }
    var currentTarget by remember { mutableStateOf("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/25.png") }
    val scope = rememberCoroutineScope()
    
    // Animate target scale
    val infiniteTransition = rememberInfiniteTransition(label = "target")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "targetScale"
    )

    // Flash state
    var showFlash by remember { mutableStateOf(false) }
    val flashAlpha by animateFloatAsState(targetValue = if (showFlash) 1f else 0f, animationSpec = tween(150), label = "")

    Box(modifier = Modifier.fillMaxSize()) {
        // Back Button
        IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.padding(24.dp).align(Alignment.TopStart)
        ) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
        }

        if (throwResult == null) {
            // Target
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 120.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = currentTarget,
                    contentDescription = "Target",
                    modifier = Modifier.size(200.dp).scale(scale)
                )
                
                // Reticle
                Box(modifier = Modifier.size(220.dp).scale(scale).border(3.dp, Color.White.copy(alpha=0.5f), CircleShape))
            }

            // Pokeball & Controls
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 48.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color.Red)
                        .border(4.dp, Color.White, CircleShape)
                        .clickable(enabled = !throwing) {
                            throwing = true
                            scope.launch {
                                // Simulate throw
                                delay(300)
                                showFlash = true
                                delay(150)
                                showFlash = false
                                delay(1500) // Simulate shaking
                                val success = Random.nextBoolean()
                                throwResult = success
                                if (success) {
                                    viewModel.capturePokemon(25, "Pikachu", "Pokeball")
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(80.dp).background(Color.White.copy(alpha=0.2f)))
                    Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(Color.White).border(2.dp, Color.Black, CircleShape))
                }
            }
        } else {
            // Result screen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha=0.8f))
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (throwResult == true) "Gotcha!" else "Oh no! It broke free!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = {
                        if (throwResult == true) {
                            onNavigateBack() // Or process capture
                        } else {
                            throwResult = null
                            throwing = false
                        }
                    }) {
                        Text(if (throwResult == true) "Continue" else "Try Again")
                    }
                }
            }
        }
        
        // Flash Overlay
        if (flashAlpha > 0) {
            Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = flashAlpha)))
        }
    }
}
