package com.livetranslate.app.screen

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.media.projection.MediaProjection
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.annotation.RequiresApi
import com.livetranslate.app.model.TextRegion
import com.livetranslate.app.engine.TranslationEngine

class ScreenCaptureManager(
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private val mediaProjection: MediaProjection,
    private val onCaptureReady: (Bitmap) -> Unit,
    private val onRegionDetected: (List<TextRegion>) -> Unit
) {

    private var isCapturing = false
    private val captureWidth: Int
    private val captureHeight: Int
    private val handler = Handler(Looper.getMainLooper())

    initBlock {
        // Get capture dimensions from projection
        captureWidth = mediaProjection.getWidth()
        captureHeight = mediaProjection.getHeight()
    }

    /** Start screen capture */
    fun startCapture() {
        if (isCapturing) return
        isCapturing = true
        captureLoop()
    }

    /** Stop screen capture */
    fun stopCapture() {
        isCapturing = false
    }

    /** Request a refresh of the current capture */
    fun requestRefresh() {
        captureLoop()
    }

    /** Main capture loop - captures continuously while LIVE is active */
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private fun captureLoop() {
        if (!isCapturing) return

        // Capture screen via MediaProjection
        try {
            val intent = mediaProjection.createScreenCapture()
            // Handle the capture intent result via onCaptureReady callback
            // In a full implementation, we'd use ImageReader or SurfaceTexture
            // for continuous capture. Here we capture once and re-schedule.
            onCaptureReady(Bitmap.createBitmap(captureWidth, captureHeight, Bitmap.Config.ARGB_8888))
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Re-schedule loop if still capturing (approx. 3 FPS minimum)
        if (isCapturing) {
            handler.postDelayed({ captureLoop() }, 333L) // ~3 FPS
        }
    }

    /** Process the captured frame */
    fun processFrame(bitmap: Bitmap) {
        // Detect text regions using OCR
        try {
            onRegionDetected(detectRegions(bitmap))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /** Detect text regions in a bitmap */
    private fun detectRegions(bitmap: Bitmap): List<TextRegion> {
        // Integrate with OCRProcessor
        // For now, return empty list - will be implemented with ML Kit
        return emptyList()
    }

    /** Render translated text regions onto the overlay */
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    fun renderTranslations(translatedRegions: List<TranslationEngine.TranslatedTextRegion>) {
        // Update overlay view with translated text
        // This method is called from the TranslationViewModel after translation
        // In a full implementation, this would update the WindowManager layout
        // with the new translation positions and text

        // For now, log the translations for debugging
        translatedRegions.forEach { region ->
            Log.d("ScreenCapture", "Rendering translation: ${region.originalText} -> ${region.translatedText}")
        }
    }
}