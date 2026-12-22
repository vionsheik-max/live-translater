package com.livetranslate.app.ui.floating

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.MotionEvent
import com.livetranslate.app.R

@RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
class FloatingTranslatorButton(context: Context) : View(context) {

    private var windowManager: WindowManager? = null
    private var params: WindowManager.LayoutParams? = null
    private var view: View? = null

    init {
        // Inflate the floating button layout
        view = LayoutInflater.from(context).inflate(R.layout.floating_button, this)

        // Set up window parameters for system overlay
        windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

        // Set up layout params
        params = WindowManager.LayoutParams(
            72, // size
            72,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        params?.gravity = Gravity.TOP or Gravity.START
        params?.x = 100f
        params?.y = 100f

        // Set up click listener
        view?.setOnClickListener {
            // Toggle between expanded and collapsed state
        }

        // Set up touch listener for dragging
        view?.setOnTouchListener { v, event ->
            // Handle dragging logic
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = event.rawX
                    initialY = event.rawY
                    initialTouchX = v.x
                    initialTouchY = v.y
                }
                MotionEvent.ACTION_MOVE -> {
                    v.x = initialTouchX + (event.rawX - initialX)
                    v.y = initialTouchY + (event.rawY - initialY)
                }
            }
            true
        }
    }

    // Drag state
    private var initialX = 0f
    private var initialY = 0f
    private var initialTouchX = 0f
    private var initialTouchY = 0f

    /** Update position */
    fun updatePosition(x: Float, y: Float) {
        params?.x = x
        params?.y = y
        windowManager?.updateViewLayout(view, params)
    }

    /** Get current position */
    fun getPosition(): (Float, Float) {
        return (params?.x ?: 0f, params?.y ?: 0f)
    }

    /** Stop and remove the floating button */
    fun stop() {
        if (view != null && windowManager != null) {
            windowManager?.removeView(view)
            view = null
        }
        if (params != null) {
            params = null
        }
    }
}