package com.riderspecial.app

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class ScreenTapSlideService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false
    private var modeSlide = false
    private var tapX = 540f
    private var tapY = 1200f
    private var endX = 540f
    private var endY = 500f
    private var intervalMs = 150L

    private val loopRunnable = object : Runnable {
        override fun run() {
            if (!isRunning) return
            if (modeSlide) {
                performSlide(tapX, tapY, endX, endY, 220L)
            } else {
                performTap(tapX, tapY)
            }
            handler.postDelayed(this, intervalMs)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    }

    override fun onInterrupt() {
        stopAction()
    }

    override fun onDestroy() {
        stopAction()
        instance = null
        super.onDestroy()
    }

    fun startTapLoop(x: Float, y: Float, delayMs: Long = 150L) {
        tapX = x
        tapY = y
        intervalMs = delayMs.coerceAtLeast(50L)
        modeSlide = false
        isRunning = true
        handler.removeCallbacks(loopRunnable)
        handler.post(loopRunnable)
    }

    fun startSlideLoop(startX: Float, startY: Float, endX: Float, endY: Float, delayMs: Long = 350L) {
        this.tapX = startX
        this.tapY = startY
        this.endX = endX
        this.endY = endY
        intervalMs = delayMs.coerceAtLeast(100L)
        modeSlide = true
        isRunning = true
        handler.removeCallbacks(loopRunnable)
        handler.post(loopRunnable)
    }

    fun stopAction() {
        isRunning = false
        handler.removeCallbacks(loopRunnable)
    }

    fun performTap(x: Float, y: Float) {
        val path = Path().apply {
            moveTo(x, y)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, 40L))
            .build()
        dispatchGesture(gesture, null, null)
    }

    fun performSlide(startX: Float, startY: Float, endX: Float, endY: Float, durationMs: Long = 220L) {
        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(endX, endY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, durationMs))
            .build()
        dispatchGesture(gesture, null, null)
    }

    companion object {
        var instance: ScreenTapSlideService? = null
            private set
    }
}
