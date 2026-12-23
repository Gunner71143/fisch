package com.example.fischmacro

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MacroAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var panel: View? = null
    private lateinit var windowManager: WindowManager

    private val tapLoop = object : Runnable {
        override fun run() {
            if (!running) return
            val prefs = getSharedPreferences("macro", MODE_PRIVATE)
            val x = prefs.getInt("x", 600).toFloat()
            val y = prefs.getInt("y", 500).toFloat()
            val interval = prefs.getLong("interval", 1200L).coerceIn(500L, 60000L)
            performTap(x, y)
            handler.postDelayed(this, interval)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showPanel()
    }

    private fun showPanel() {
        if (panel != null) return
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(0xEE20242B.toInt())
        }
        val title = TextView(this).apply { text = "Fisch Macro"; textSize = 16f; setTextColor(0xFFFFFFFF.toInt()) }
        val status = TextView(this).apply {
            text = "Stopped"; setTextColor(0xFFFFD166.toInt()); setPadding(0, 6, 0, 8)
        }
        val start = Button(this).apply {
            text = "Start"
            setOnClickListener {
                if (!running) {
                    running = true
                    status.text = "Running"
                    status.setTextColor(0xFF8CE99A.toInt())
                    handler.post(tapLoop)
                }
            }
        }
        val stop = Button(this).apply {
            text = "Stop"
            setOnClickListener {
                running = false
                handler.removeCallbacks(tapLoop)
                status.text = "Stopped"
                status.setTextColor(0xFFFFD166.toInt())
            }
        }
        val close = Button(this).apply {
            text = "Close panel"
            setOnClickListener {
                running = false
                handler.removeCallbacks(tapLoop)
                panel?.let { windowManager.removeView(it) }
                panel = null
            }
        }
        layout.addView(title); layout.addView(status); layout.addView(start); layout.addView(stop); layout.addView(close)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 20; y = 120 }
        title.setOnTouchListener(object : View.OnTouchListener {
            var downX = 0; var downY = 0; var startX = 0; var startY = 0
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> { downX = event.rawX.toInt(); downY = event.rawY.toInt(); startX = params.x; startY = params.y; return true }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = startX + event.rawX.toInt() - downX
                        params.y = startY + event.rawY.toInt() - downY
                        windowManager.updateViewLayout(layout, params)
                        return true
                    }
                }
                return false
            }
        })
        panel = layout
        windowManager.addView(layout, params)
    }

    private fun performTap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0, 80)
        dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }

    override fun onAccessibilityEvent(event: android.view.accessibility.AccessibilityEvent?) {}
    override fun onInterrupt() { running = false; handler.removeCallbacks(tapLoop) }
    override fun onDestroy() {
        running = false
        handler.removeCallbacks(tapLoop)
        panel?.let { windowManager.removeView(it) }
        panel = null
        super.onDestroy()
    }
}
