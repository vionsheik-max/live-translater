package com.livetranslate.app.model

import android.graphics.RectF

data class TextRegion(
    val id: String,
    val text: String,
    val boundingBox: RectF,
    val confidence: Float,
    val language: String,
    val sourceLanguage: String = "auto", // Auto-detected source language
    var translation: String = "",        // Translated text
    var isCached: Boolean = false,       // Whether translation is cached
    var trackId: String = ""             // Tracking identity
) {
    /** Check if this region's text is empty/null */
    val isEmpty: Boolean
        get = text.isBlank()

    /** Check if translation is available */
    val hasTranslation: Boolean
        get = translation.isNotBlank()

    /** Get display text - translation if available, otherwise original */
    val displayText: String
        get = if (translation.isNotBlank()) translation else text

    /** Calculate center point of the bounding box */
    val centerX: Float
        get = (boundingBox.left + boundingBox.right) / 2

    val centerY: Float
        get = (boundingBox.top + boundingBox.bottom) / 2

    /** Check if this region overlaps with another */
    fun overlaps(other: TextRegion): Boolean {
        val left1 = boundingBox.left
        val top1 = boundingBox.top
        val right1 = boundingBox.right
        val bottom1 = boundingBox.bottom

        val left2 = other.boundingBox.left
        val top2 = other.boundingBox.top
        val right2 = other.boundingBox.right
        val bottom2 = other.boundingBox.bottom

        return left1 < right2 && right1 > left2 && top1 < bottom2 && bottom1 > top2
    }
}