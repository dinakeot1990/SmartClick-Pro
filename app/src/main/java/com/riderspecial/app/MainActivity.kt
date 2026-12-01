package com.riderspecial.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var tvAccessibilityStatus: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvAccessibilityStatus = findViewById(R.id.tvAccessibilityStatus)

        findViewById<View>(R.id.btnEnableAccessibility)?.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        findViewById<Button>(R.id.btnStartTap)?.setOnClickListener {
            openOverlayService("ACTION_SHOW_POPUP")
        }

        findViewById<View>(R.id.btnStartSlide)?.setOnClickListener {
            openOverlayService("ACTION_SHOW_POPUP")
        }

        findViewById<View>(R.id.btnStopAction)?.setOnClickListener {
            val intent = Intent(this, ScreenTapSlideService::class.java).apply {
                action = "ACTION_HIDE_POPUP"
            }
            startService(intent)
        }

        findViewById<View>(R.id.btnOpenAdmin)?.setOnClickListener {
            startActivity(Intent(this, AdminPanelActivity::class.java))
        }

        updateAccessibilityLabel()
    }

    override fun onResume() {
        super.onResume()
        updateAccessibilityLabel()
    }

    private fun openOverlayService(actionName: String) {
        if (!isAccessibilityEnabled()) {
            Toast.makeText(
                this,
                "पहले Accessibility Service में SmartClick-Pro Auto Clicker चालू करें",
                Toast.LENGTH_SHORT
            ).show()
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            return
        }

        val intent = Intent(this, ScreenTapSlideService::class.java).apply {
            action = actionName
        }
        startService(intent)
        Toast.makeText(
            this,
            "साइड बार और डॉट चालू — ▶ दबाकर ऑटो-टैप शुरू करें",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun updateAccessibilityLabel() {
        val enabled = isAccessibilityEnabled()
        tvAccessibilityStatus?.text = if (enabled) {
            "Accessibility Service: ON"
        } else {
            "Accessibility Service: OFF"
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val expectedService = "$packageName/${ScreenTapSlideService::class.java.canonicalName}"
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            if (splitter.next().equals(expectedService, ignoreCase = true)) {
                return true
            }
        }
        return false
    }
}
