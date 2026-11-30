package com.riderspecial.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var btnEnableAccessibility: Button
    private lateinit var btnStartTap: Button
    private lateinit var btnStartSlide: Button
    private lateinit var btnStopAction: Button
    private lateinit var btnTestToast: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        btnEnableAccessibility = findViewById(R.id.btnEnableAccessibility)
        btnStartTap = findViewById(R.id.btnStartTap)
        btnStartSlide = findViewById(R.id.btnStartSlide)
        btnStopAction = findViewById(R.id.btnStopAction)
        btnTestToast = findViewById(R.id.btnTestToast)

        btnEnableAccessibility.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        btnStartTap.setOnClickListener {
            val service = ScreenTapSlideService.instance
            if (service == null) {
                Toast.makeText(this, "पहले Accessibility ON करें", Toast.LENGTH_SHORT).show()
            } else {
                service.startTapLoop(540f, 1200f, 150L)
                Toast.makeText(this, "Continuous Tap शुरू", Toast.LENGTH_SHORT).show()
            }
        }

        btnStartSlide.setOnClickListener {
            val service = ScreenTapSlideService.instance
            if (service == null) {
                Toast.makeText(this, "पहले Accessibility ON करें", Toast.LENGTH_SHORT).show()
            } else {
                service.startSlideLoop(540f, 1400f, 540f, 600f, 350L)
                Toast.makeText(this, "Continuous Slide शुरू", Toast.LENGTH_SHORT).show()
            }
        }

        btnStopAction.setOnClickListener {
            ScreenTapSlideService.instance?.stopAction()
            Toast.makeText(this, "Tap / Slide बंद किया गया", Toast.LENGTH_SHORT).show()
        }

        btnTestToast.setOnClickListener {
            Toast.makeText(this, "SmartClick Pro ready", Toast.LENGTH_SHORT).show()
        }

        updateStatusText()
    }

    override fun onResume() {
        super.onResume()
        updateStatusText()
    }

    private fun updateStatusText() {
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: ""
        val isServiceEnabled = enabledServices.contains(packageName, ignoreCase = true)
        tvStatus.text = if (isServiceEnabled) {
            "Accessibility Service: ON"
        } else {
            "Accessibility Service: OFF"
        }
    }
}
