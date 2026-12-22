package com.livetranslate.app.screen

import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import com.livetranslate.app.model.TextRegion

@RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
class OverlayController(
    private val windowManager: WindowManager,
    private val context: android.content.Context
) {

    private var overlayView: View? = null
    private var params: WindowManager.LayoutParams? = null

    /** Create the translation overlay window */
    fun createOverlay() {
        val inflater = android.view.LayoutInflater.from(context)
        overlayView = inflater.inflate(R.layout.overlay_container, null)

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                or WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION,
            PixelFormat.TRANSLUCENT
        )

        params?.gravity = Gravity.TOP or Gravity.START
        params?.x = 0f
        params?.y = 0f

        windowManager.addView(overlayView, params)
    }

    /** Remove the overlay window */
    fun removeOverlay() {
        windowManager?.removeView(overlayView)
        overlayView = null
    }

    /** Update overlay with translation regions */
    fun updateOverlay(regions: List<TextRegion>) {
        if (overlayView == null) return

        // Find the overlay container
        val container = overlayView?.findViewById<android.view.View>(R.id.overlay_container)
        if (container == null) return

        // Clear existing translations
        container.removeAllViews()

        // Render each translation region
        regions.forEach { region ->
            val translationView = android.widget.TextView(context).apply {
                text = region.translation
                textSize = 14f
                textColor = android.graphics.Color.WHITE
                alpha = 0.9f
                background = android.graphics.drawableShape(
                    backgroundColor = android.graphics.Color.TRANSPARENT
                )
                visibility = if (region.translation.isNotBlank()) VISIBLE else GONE
            }

            // Position based on original bounding box
            val params = android.view.WindowManager.LayoutParams(
                WRAP_CONTENT,
                WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            )

            params.gravity = Gravity.TOP or Gravity.START
            params.x = region.boundingBox.left
            params.y = region.boundingBox.top

            container.addView(translationView, params)
        }
    }

    /** Set the position of the overlay */
    fun setPosition(x: Float, y: Float) {
        params?.x = x
        params?.y = y
        windowManager?.updateViewLayout(overlayView, params)
    }

    /** Check if overlay is currently showing */
    fun isOverlayShowing(): Boolean {
        return overlayView != null && windowManager != null
    }

    /** Stop and clean up the overlay */
    fun stop() {
        removeOverlay()
        params = null
    }
}