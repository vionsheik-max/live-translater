package com.livetranslate.app.ocr

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.livetranslate.app.model.TextRegion
import com.livetranslate.app.engine.TextRegionTracker
import java.util.Locale

class OCRProcessor {

    private lateinit var textRecognizer: TextRecognizer

    initBlock {
        // Initialize English text recognizer
        textRecognizer = TextRecognition.getClient(
            InputImage.DEFAULT_GENERAL_TEXT_MODEL
        )
    }

    /** Detect text in a bitmap image */
    fun detectText(bitmap: Bitmap): List<TextRegion> {
        val inputImage = InputImage.fromBitmap(bitmap, 0)
        val result: Text = textRecognizer.process(inputImage)

        return parseTextRegions(result)
    }

    /** Parse ML Kit result into TextRegion objects */
    private fun parseTextRegions(text: Text): List<TextRegion> {
        val regions = mutableListOf<TextRegion>()

        text.textBlocks.forEach { textBlock ->
            val boundingBox = textBlock.boundingBox
            val text = textBlock.text.trim()

            if (text.isNotEmpty()) {
                regions.add(TextRegion(
                    id = System.currentTimeMillis().toString(),
                    text = text,
                    boundingBox = boundingBox,
                    confidence = textBlock.confidence,
                    language = detectLanguage(text)
                ))
            }
        }

        return regions
    }

    /** Simple language detection based on character patterns */
    private fun detectLanguage(text: String): String {
        // Check for non-ASCII characters (e.g., Chinese, Japanese, Arabic)
        if (text.any { it.codePointAt(0) > 127 }) {
            // Heuristic: check for common scripts
            val hasChinese = text.any { it.isIdeographic }
            val hasArabic = text.any { it.isLetter && it.code > 1535 && it.code < 1610 }
            val hasJapanese = text.any { it.isHiragana || it.isKatakana }

            if (hasChinese) return "zh"
            if (hasJapanese) return "ja"
            if (hasArabic) return "ar"
            return "unknown"
        }

        // Latin script
        return "en"
    }

    /** Stop the OCR processor and release resources */
    fun stop() {
        if (textRecognizer != null) {
            textRecognizer.close()
        }
    }
}