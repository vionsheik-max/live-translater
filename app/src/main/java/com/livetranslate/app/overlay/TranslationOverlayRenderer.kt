package com.livetranslate.app.overlay

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.view.View
import com.livetranslate.app.model.TextRegion

class TranslationOverlayRenderer(private val overlayView: View) {

    private val paint = Paint().apply {
        antiAlias = true
        textAlign = Paint.Align.LEFT
        shadowLayer = 2f
        color = android.graphics.Color.WHITE
        textSize = 16f
        typeface = Typeface.DEFAULT
    }

    /** Render translated text regions onto the overlay */
    fun render(regions: List<TextRegion>) {
        val canvas = overlayView.drawableHolder?.canvas
        if (canvas == null) return

        canvas.save()

        regions.forEach { region ->
            // Set up text area within original bounding box
            val clipRect = region.boundingRect
            canvas.clipRect(clipRect)

            // Render translation text
            val translation = region.translation
            if (translation.isNotBlank()) {
                paint.textSize = calculateTextSize(region.boundingRect.width(), translation)
                canvas.drawText(
                    translation,
                    clipRect.left,
                    clipRect.bottom - paint.descent,
                    paint
                )
            } else {
                // Render original text if no translation
                paint.color = android.graphics.Color.GRAY
                canvas.drawText(
                    region.text,
                    clipRect.left,
                    clipRect.bottom - paint.descent,
                    paint
                )
            }
        }

        canvas.restore()
    }

    /** Calculate appropriate text size for the given area */
    private fun calculateTextSize(availableWidth: Float, text: String): Float {
        // Binary search for appropriate text size
        var minSize = 12f
        var maxSize = 48f
        var bestSize = minSize

        while (minSize <= maxSize) {
            val testSize = (minSize + maxSize) / 2
            paint.textSize = testSize
            val measuredWidth = paint.measureText(text)

            if (measuredWidth <= availableWidth) {
                bestSize = testSize
                minSize = testSize + 1f
            } else {
                maxSize = testSize - 1f
            }
        }

        return bestSize
    }

    /** Get the bounding rectangle for a region */
    private fun TextRegion.boundingRect: RectF {
        // Return the bounding box, adjusted for insets if needed
        return boundingBox
    }
}