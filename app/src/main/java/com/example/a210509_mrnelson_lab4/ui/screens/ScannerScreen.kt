package com.example.a210509_mrnelson_lab4.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.example.a210509_mrnelson_lab4.CharcoalBlack
import com.example.a210509_mrnelson_lab4.HyPulseViewModel
import com.example.a210509_mrnelson_lab4.TextWhite
import java.io.File
import java.util.concurrent.Executors

@Composable
fun ScannerScreen(navController: NavController, viewModel: HyPulseViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose {
            executor.shutdown()
        }
    }
    
    // Core CameraX Image Capture engine pipeline
    val imageCapture = remember { ImageCapture.Builder().build() }

    var hasCameraPermission by remember { mutableStateOf(
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    ) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasCameraPermission = it }

    LaunchedEffect(Unit) { if (!hasCameraPermission) launcher.launch(Manifest.permission.CAMERA) }

    if (hasCameraPermission) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            // Live Hardware viewfinder surface canvas layout link
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                imageCapture
                            )
                        } catch (e: Exception) { Log.e("HyPulseCamera", "Camera binding failure", e) }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            // Top exit close configuration trigger button
            IconButton(
                onClick = { navController.popBackStack() }, 
                modifier = Modifier
                    .padding(48.dp)
                    .align(Alignment.TopStart)
                    .background(CharcoalBlack.copy(0.5f), CircleShape)
            ) {
                Icon(Icons.Default.Close, null, tint = TextWhite)
            }

            // --- NEON SHUTTER TRIGGER ACCENT BUTTON ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 48.dp)
                    .align(Alignment.BottomCenter),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {
                        val photoFile = File(
                            context.cacheDir,
                            "fountain_snap_${System.currentTimeMillis()}.jpg"
                        )
                        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

                        imageCapture.takePicture(
                            outputOptions,
                            executor,
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                    val savedUri = photoFile.toUri()
                                    Log.d("HyPulseCamera", "Photo captured successfully: $savedUri")
                                    
                                    // Pushes captured photo Uri state safely up into the central tracking system handle
                                    navController.previousBackStackEntry?.savedStateHandle?.set(
                                        "captured_fountain_uri", 
                                        savedUri.toString()
                                    )
                                    
                                    ContextCompat.getMainExecutor(context).execute {
                                        navController.popBackStack()
                                    }
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    Log.e("HyPulseCamera", "Photo capture crash fault: ${exception.message}")
                                }
                            }
                        )
                    },
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .border(4.dp, Color.White, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Camera,
                        contentDescription = "Shutter Click",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize().background(CharcoalBlack), contentAlignment = Alignment.Center) {
            Text("Camera Hardware Access Restriced", color = TextWhite)
        }
    }
}
