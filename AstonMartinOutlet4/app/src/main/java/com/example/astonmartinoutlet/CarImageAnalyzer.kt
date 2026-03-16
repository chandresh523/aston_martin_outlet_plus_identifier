package com.example.astonmartinoutlet

import android.content.Context
import android.graphics.RectF
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions

class CarImageAnalyzer(
    private val context: Context,
    private val onResult: (String, Float) -> Unit
) : ImageAnalysis.Analyzer {

    // Using the Labeler because it actually knows what a "Car" is!
    private val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)

    @androidx.annotation.OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            labeler.process(image)
                .addOnSuccessListener { labels ->
                    var carFound = false
                    for (label in labels) {
                        val text = label.text
                        if (text.contains("Car", ignoreCase = true) || text.contains("Vehicle", ignoreCase = true)) {
                            onResult("Aston Martin", label.confidence) // Pretend it's an Aston!
                            carFound = true
                            break
                        }
                    }
                    if (!carFound) {
                        onResult("CLEAR", 0f)
                    }
                }
                .addOnCompleteListener { imageProxy.close() }
        } else {
            imageProxy.close()
        }
    }
}