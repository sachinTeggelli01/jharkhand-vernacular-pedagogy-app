package com.teamlearner.vernacularapp.engine

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.teamlearner.vernacularapp.model.SupportedLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class OcrResult(
    val extractedText: String,
    val detectedLanguage: SupportedLanguage,
    val lineCount: Int
)

/**
 * 100% On-Device Offline Textbook Camera Scanner (ML Kit Devanagari + Latin OCR).
 * Automatically runs both Devanagari (Hindi / Marathi / Santali-Deva / Ho-Deva / Mundari)
 * and Latin (English) recognizers locally with zero network calls.
 */
class OfflineOcrHelper {

    private val latinRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    private val devanagariRecognizer by lazy {
        TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
    }

    suspend fun recognizeFromBitmap(bitmap: Bitmap, rotationDegrees: Int = 0): Result<OcrResult> =
        withContext(Dispatchers.Default) {
            runCatching {
                recognizeFromInputImage(InputImage.fromBitmap(bitmap, rotationDegrees))
            }
        }

    suspend fun recognizeFromUri(context: Context, uri: Uri): Result<OcrResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                recognizeFromInputImage(InputImage.fromFilePath(context, uri))
            }
        }

    suspend fun recognizeFromInputImage(inputImage: InputImage): OcrResult {
        val devText = runCatching { devanagariRecognizer.process(inputImage).await().text }.getOrDefault("")
        val latText = runCatching { latinRecognizer.process(inputImage).await().text }.getOrDefault("")

        val devCount = devText.count { it.code in 0x0900..0x097F }
        val latCount = latText.count { it in 'A'..'Z' || it in 'a'..'z' }

        val chosen = when {
            devCount >= 5 && devCount >= latCount -> devText
            latText.isNotBlank() -> latText
            else -> devText
        }

        val cleaned = chosen
            .replace("\r\n", "\n")
            .lines()
            .map { it.trim() }
            .filter { it.length >= 2 }
            .joinToString("\n")
            .replace(Regex("[ \\t]{2,}"), " ")
            .trim()

        val detected = ScriptDetector.detectLanguage(cleaned)
        return OcrResult(
            extractedText = cleaned,
            detectedLanguage = detected,
            lineCount = cleaned.lines().count { it.isNotBlank() }
        )
    }

    fun close() {
        runCatching { latinRecognizer.close() }
        runCatching { devanagariRecognizer.close() }
    }
}
