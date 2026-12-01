package com.riderspecial.app

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Color
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class ScreenTapSlideService : AccessibilityService() {

    companion object {
        var isRunning: Boolean = false
        var instance: ScreenTapSlideService? = null
    }

    private data class TargetPoint(
        val index: Int,
        val view: TextView,
        val params: WindowManager.LayoutParams,
        var x: Float,
        var y: Float
    )

    private var windowManager: WindowManager? = null
    private var sideBar: View? = null
    private val targets = mutableListOf<TargetPoint>()
    private val handler = Handler(Looper.getMainLooper())

    private var isPlaying = false
    private var currentIndex = 0
    private var intervalMs = 10L // 0.00s के सबसे करीब तेज़ रिपीट

    private val loopRunnable = object : Runnable {
        override fun run() {
            if (!isPlaying || targets.isEmpty()) return
            val target = targets[currentIndex % targets.size]
            performTapAt(target.x, target.y)
            currentIndex = (currentIndex + 1) % targets.size
            handler.postDelayed(this, intervalMs)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "ACTION_SHOW_POPUP" -> {
                showSideBar()
                if (targets.isEmpty()) {
                    addTargetPoint(600f, 1000f)
                }
            }
            "ACTION_HIDE_POPUP" -> hideAll()
        }
        return START_STICKY
    }

    private fun showSideBar() {
        if (windowManager == null) {
            windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        }
        if (sideBar != null) return

        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 14, 10, 14)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#E6141418"))
                cornerRadius = 24f
                setStroke(2, Color.parseColor("#F6D365"))
            }
        }

        fun makeBtn(label: String, bgHex: String, fgColor: Int): Button {
            return Button(this).apply {
                text = label
                textSize = 14f
                setTextColor(fgColor)
                setBackgroundColor(Color.parseColor(bgHex))
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = 6
                    bottomMargin = 6
                }
                layoutParams = lp
                minWidth = 0
                minimumWidth = 0
                minHeight = 0
                minimumHeight = 0
                setPadding(18, 10, 18, 10)
            }
        }

        val playBtn = makeBtn("▶", "#2E7D32", Color.WHITE)
        val addBtn = makeBtn("+", "#F6D365", Color.parseColor("#0A0A0D"))
        val removeBtn = makeBtn("−", "#E53935", Color.WHITE)
        val speedBtn = makeBtn("0.00s", "#263238", Color.parseColor("#F6D365"))
        val closeBtn = makeBtn("✕", "#424242", Color.WHITE)

        playBtn.setOnClickListener {
            isPlaying = !isPlaying
            isRunning = isPlaying
            if (isPlaying) {
                playBtn.text = "❚❚"
                playBtn.setBackgroundColor(Color.parseColor("#E53935"))
                currentIndex = 0
                handler.post(loopRunnable)
            } else {
                playBtn.text = "▶"
                playBtn.setBackgroundColor(Color.parseColor("#2E7D32"))
                handler.removeCallbacks(loopRunnable)
            }
        }

        addBtn.setOnClickListener {
            val offset = targets.size * 90f
            addTargetPoint(450f + (offset % 300f), 800f + (offset % 400f))
        }

        removeBtn.setOnClickListener {
            if (targets.isNotEmpty()) {
                val last = targets.removeAt(targets.lastIndex)
                try {
                    windowManager?.removeView(last.view)
                } catch (_: Exception) {
                }
            }
        }

        speedBtn.setOnClickListener {
            if (intervalMs == 10L) {
                intervalMs = 50L
                speedBtn.text = "0.05s"
            } else if (intervalMs == 50L) {
                intervalMs = 200L
                speedBtn.text = "0.20s"
            } else {
                intervalMs = 10L
                speedBtn.text = "0.00s"
            }
        }

        closeBtn.setOnClickListener {
            hideAll()
        }

        bar.addView(playBtn)
        bar.addView(addBtn)
        bar.addView(removeBtn)
        bar.addView(speedBtn)
        bar.addView(closeBtn)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 12
            y = 320
        }

        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f

        bar.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = (initialX + (event.rawX - touchX)).toInt().coerceAtLeast(0)
                    params.y = (initialY + (event.rawY - touchY)).toInt().coerceAtLeast(0)
                    windowManager?.updateViewLayout(bar, params)
                    true
                }
                else -> false
            }
        }

        sideBar = bar
        windowManager?.addView(bar, params)
    }

    private fun addTargetPoint(startX: Float, startY: Float) {
        val num = targets.size + 1
        val sizePx = (48 * resources.displayMetrics.density).toInt()

        val dot = TextView(this).apply {
            text = num.toString()
            setTextColor(Color.WHITE)
            textSize = 15f
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#B31E88E5"))
                setStroke(4, Color.parseColor("#90CAF9"))
            }
        }

        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = startX.toInt()
            y = startY.toInt()
        }

        val point = TargetPoint(
            index = num,
            view = dot,
            params = params,
            x = params.x + (sizePx / 2f),
            y = params.y + (sizePx / 2f)
        )

        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f

        dot.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = (initialX + (event.rawX - touchX)).toInt().coerceAtLeast(0)
                    params.y = (initialY + (event.rawY - touchY)).toInt().coerceAtLeast(0)
                    point.x = params.x + (sizePx / 2f)
                    point.y = params.y + (sizePx / 2f)
                    windowManager?.updateViewLayout(dot, params)
                    true
                }
                else -> false
            }
        }

        targets.add(point)
        windowManager?.addView(dot, params)
    }

    private fun hideAll() {
        isPlaying = false
        isRunning = false
        handler.removeCallbacks(loopRunnable)

        for (t in targets) {
            try {
                windowManager?.removeView(t.view)
            } catch (_: Exception) {
            }
        }
        targets.clear()

        sideBar?.let {
            try {
                windowManager?.removeView(it)
            } catch (_: Exception) {
            }
        }
        sideBar = null
    }

    private fun performTapAt(x: Float, y: Float) {
        val path = Path().apply {
            moveTo(x, y)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0L, 1L)
        val gesture = GestureDescription.Builder()
            .addStroke(stroke)
            .build()
        dispatchGesture(gesture, null, null)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {
        isPlaying = false
        isRunning = false
        handler.removeCallbacks(loopRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        hideAll()
        instance = null
    }
}
