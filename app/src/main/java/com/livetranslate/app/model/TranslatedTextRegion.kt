package com.livetranslate.app.model

import android.graphics.RectF

data class TranslatedTextRegion(
    val originalText: String,
    val translatedText: String,
    val boundingBox: RectF,
    val sourceLanguage: String,
    val targetLanguage: String
)