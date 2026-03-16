package com.example.astonmartinoutlet

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class StreetSpotterActivity : AppCompatActivity() {

    private lateinit var cameraExecutor: ExecutorService
    private var imageCapture: ImageCapture? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (!isGranted) finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cameraExecutor = Executors.newSingleThreadExecutor()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        setContent {
            var serverResult by remember { mutableStateOf<String?>(null) }
            var isAnalyzing by remember { mutableStateOf(false) }
            val context = LocalContext.current

            Box(modifier = Modifier.fillMaxSize()) {
                CameraPreview(onImageCaptureReady = { imageCapture = it })
                ScannerOverlay(resultText = serverResult, modifier = Modifier.fillMaxSize())

                Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 64.dp), contentAlignment = Alignment.Center) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(color = Color(0xFF004225))
                    } else if (serverResult != null && serverResult!!.contains("ASTON", ignoreCase = true)) {
                        ExtendedFloatingActionButton(
                            onClick = { routeToWeb(context) },
                            containerColor = Color(0xFF004225),
                            contentColor = Color.White,
                            icon = { Icon(Icons.Default.Build, contentDescription = "Configure") },
                            text = { Text("Configure $serverResult", fontWeight = FontWeight.Bold) }
                        )
                    } else {
                        ExtendedFloatingActionButton(
                            onClick = {
                                isAnalyzing = true
                                serverResult = null
                                takePhotoAndAnalyze { result ->
                                    serverResult = result
                                    isAnalyzing = false
                                }
                            },
                            containerColor = Color.White,
                            contentColor = Color.Black,
                            icon = { Icon(Icons.Default.Search, contentDescription = "Scan") },
                            text = { Text(if (serverResult != null) "Scan Again" else "Analyze Target", fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            }
        }
    }

    private fun takePhotoAndAnalyze(onResult: (String) -> Unit) {
        val capture = imageCapture ?: return
        capture.takePicture(
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val buffer = image.planes[0].buffer
                    val bytes = ByteArray(buffer.remaining())
                    buffer.get(bytes)
                    val base64String = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    image.close()

                    kotlinx.coroutines.GlobalScope.launch {
                        val result = CloudVisionEngine.identifyCarModel(base64String)
                        runOnUiThread { onResult(result) }
                    }
                }
                override fun onError(exception: ImageCaptureException) {
                    onResult("CAPTURE FAILED")
                }
            }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}

fun routeToWeb(context: Context) {
    val url = "https://configurator.astonmartin.com/GB/configuration/AM8V"
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}

@Composable
fun CameraPreview(onImageCaptureReady: (ImageCapture) -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val imageCapture = ImageCapture.Builder().build()
                onImageCaptureReady(imageCapture)

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture)
                } catch (exc: Exception) {}
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun ScannerOverlay(resultText: String?, modifier: Modifier = Modifier) {
    val textMeasurer = rememberTextMeasurer()
    Canvas(modifier = modifier) {
        val boxSize = size.width * 0.75f
        val topLeftX = (size.width - boxSize) / 2f
        val topLeftY = (size.height - boxSize) / 2f

        val boxColor = if (resultText != null && resultText.contains("ASTON", ignoreCase = true)) Color.Green else Color.White.copy(alpha = 0.6f)

        drawRect(color = boxColor, topLeft = Offset(topLeftX, topLeftY), size = Size(boxSize, boxSize), style = Stroke(width = 8f))

        val statusText = resultText ?: "ALIGN CAR IN FRAME"
        val textLayout = textMeasurer.measure(
            text = statusText,
            style = TextStyle(color = if (boxColor == Color.Green) Color.Green else Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, background = Color.Black.copy(alpha = 0.5f))
        )
        drawText(textLayoutResult = textLayout, topLeft = Offset((size.width - textLayout.size.width) / 2f, topLeftY - 80f))
    }
}