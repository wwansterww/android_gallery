package com.example.afinal.presentation.screens.detail

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Lab 12: Firebase ML Kit — two APIs:
 *   1. Image Labeling (ImageLabeling)
 *   2. Text Recognition (TextRecognition)
 * Plus Gemini API for AI description.
 *
 * Usage: call MlAnalysisCard(bitmap) from DetailScreen when bitmap is available.
 */
@Composable
fun MlAnalysisCard(bitmap: Bitmap) {
    val scope = rememberCoroutineScope()

    var labels by remember { mutableStateOf<List<String>>(emptyList()) }
    var recognizedText by remember { mutableStateOf("") }
    var geminiDescription by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("AI Analysis", style = MaterialTheme.typography.titleMedium)

            Button(
                onClick = {
                    scope.launch {
                        isLoading = true
                        try {
                            val image = InputImage.fromBitmap(bitmap, 0)

                            // ML Kit 1: Image Labeling
                            val labeler = ImageLabeling.getClient(
                                ImageLabelerOptions.Builder().setConfidenceThreshold(0.7f).build()
                            )
                            val labelResults = labeler.process(image).await()
                            labels = labelResults.map { "${it.text} (${(it.confidence * 100).toInt()}%)" }

                            // ML Kit 2: Text Recognition
                            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                            val textResult = recognizer.process(image).await()
                            recognizedText = textResult.text.ifBlank { "No text found" }

                            // Gemini API
                            val model = GenerativeModel(
                                modelName = "gemini-2.0-flash",
                                apiKey = "AIzaSyChUJKU5j-mXmzFnw8utz634jTQNiSHt0g"
                            )
                            val prompt = "Describe this image briefly based on these labels: ${labels.take(5).joinToString()}"
                            val response = model.generateContent(prompt)
                            geminiDescription = response.text ?: ""

                        } catch (e: Exception) {
                            geminiDescription = "Error: ${e.message}"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text("Analyze with AI")
                }
            }

            if (labels.isNotEmpty()) {
                Text("Labels:", style = MaterialTheme.typography.labelLarge)
                labels.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
            }

            if (recognizedText.isNotBlank()) {
                Text("Text in image:", style = MaterialTheme.typography.labelLarge)
                Text(recognizedText, style = MaterialTheme.typography.bodySmall)
            }

            if (geminiDescription.isNotBlank()) {
                Text("Gemini:", style = MaterialTheme.typography.labelLarge)
                Text(geminiDescription, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
