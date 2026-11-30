package com.riderspecial.app

import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.OutputStream

class AdminPanelActivity : AppCompatActivity() {

    private lateinit var prefs: AppConfigStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_panel)
        prefs = AppConfigStore(this)

        val btnThreeDots = findViewById<ImageButton>(R.id.btnAdminThreeDots)
        val etTargetMobileId = findViewById<EditText>(R.id.etTargetMobileId)
        val etTrialDaysInput = findViewById<EditText>(R.id.etTrialDaysInput)
        val btnBlockCustomer = findViewById<Button>(R.id.btnBlockCustomer)
        val btnUnblockCustomer = findViewById<Button>(R.id.btnUnblockCustomer)
        val tvRequestsLog = findViewById<TextView>(R.id.tvCustomerRequestsLog)
        val ivHdPhoto = findViewById<ImageView>(R.id.ivAdminReceivedHdPhoto)
        val btnDownloadHd = findViewById<Button>(R.id.btnDownloadHdPhoto)

        etTrialDaysInput.setText(prefs.trialDays.toString())

        val lastReq = prefs.lastBlockRequest
        val lastHdUri = prefs.lastHdPhotoUri
        if (lastReq.isNotEmpty() || lastHdUri.isNotEmpty()) {
            val vehicleInfo = "Vehicle: ${prefs.customerVehicleType}"
            tvRequestsLog.text = if (lastReq.isNotEmpty()) {
                "$lastReq\n[$vehicleInfo]"
            } else {
                "HD Photo Received\n[$vehicleInfo]"
            }
            if (lastHdUri.isNotEmpty()) {
                ivHdPhoto.setImageURI(Uri.parse(lastHdUri))
            }
        }

        btnThreeDots.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menu.add("QR Code & UPI ID")
            popup.menu.add("30-Day Trial & 3-Month Plans")
            popup.menu.add("Auto Update / Group / Telegram Link")
            popup.menu.add("Social Links (YT, FB, TG, WA Channel)")
            popup.setOnMenuItemClickListener { item ->
                when (item.title) {
                    "QR Code & UPI ID" -> showQrUpiDialog()
                    "30-Day Trial & 3-Month Plans" -> showPlansDialog()
                    "Auto Update / Group / Telegram Link" -> showUpdateLinksDialog()
                    "Social Links (YT, FB, TG, WA Channel)" -> showSocialLinksDialog()
                }
                true
            }
            popup.show()
        }

        btnBlockCustomer.setOnClickListener {
            val mobileId = etTargetMobileId.text.toString().trim()
            if (mobileId.isEmpty()) {
                Toast.makeText(this, "Mobile ID dalein", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.setUserBlocked(mobileId, true)
            Toast.makeText(this, "ID $mobileId Block kar di gayi", Toast.LENGTH_SHORT).show()
        }

        btnUnblockCustomer.setOnClickListener {
            val mobileId = etTargetMobileId.text.toString().trim()
            val days = etTrialDaysInput.text.toString().toIntOrNull() ?: 30
            prefs.trialDays = days
            if (mobileId.isNotEmpty()) {
                prefs.setUserBlocked(mobileId, false)
            }
            Toast.makeText(this, "Saved (Trial: $days days)", Toast.LENGTH_SHORT).show()
        }

        btnDownloadHd.setOnClickListener {
            val drawable = ivHdPhoto.drawable
            if (drawable is BitmapDrawable && drawable.bitmap != null) {
                saveBitmapToGallery(drawable.bitmap, "SmartClick_HD_${System.currentTimeMillis()}")
            } else {
                Toast.makeText(this, "Download ke liye photo uplabdh nahi hai", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showQrUpiDialog() {
        val input = EditText(this).apply {
            setText(prefs.upiId)
            hint = "New UPI ID"
        }
        AlertDialog.Builder(this)
            .setTitle("QR / UPI ID Badlein")
            .setView(input)
            .setPositiveButton("Save UPI") { _, _ ->
                prefs.upiId = input.text.toString().trim()
                Toast.makeText(this, "UPI ID update ho gayi", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("Pick QR Image") { _, _ ->
                startActivity(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "image/*"
                })
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showPlansDialog() {
        val input = EditText(this).apply {
            setText("${prefs.trialDays}|${prefs.plan1Month}|${prefs.plan2Month}|${prefs.plan3Month}")
            hint = "TrialDays|1M|2M|3M"
        }
        AlertDialog.Builder(this)
            .setTitle("Trial & 3-Month Plans Badlein")
            .setMessage("Format: TrialDays|Month1Price|Month2Price|Month3Price")
            .setView(input)
            .setPositiveButton("Update") { _, _ ->
                val parts = input.text.toString().split("|")
                if (parts.size == 4) {
                    prefs.trialDays = parts[0].toIntOrNull() ?: 30
                    prefs.plan1Month = parts[1].trim()
                    prefs.plan2Month = parts[2].trim()
                    prefs.plan3Month = parts[3].trim()
                    Toast.makeText(this, "Plans update ho gaye", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showUpdateLinksDialog() {
        val input = EditText(this).apply {
            setText("${prefs.updateUrl}|${prefs.waGroupUrl}|${prefs.telegramUrl}")
            hint = "UpdateURL|WhatsAppGroupURL|TelegramURL"
        }
        AlertDialog.Builder(this)
            .setTitle("Auto Update / Group / Telegram Links")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val parts = input.text.toString().split("|")
                if (parts.isNotEmpty()) prefs.updateUrl = parts[0].trim()
                if (parts.size > 1) prefs.waGroupUrl = parts[1].trim()
                if (parts.size > 2) prefs.telegramUrl = parts[2].trim()
                Toast.makeText(this, "Update links save ho gaye", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showSocialLinksDialog() {
        val input = EditText(this).apply {
            setText("${prefs.youtubeUrl}|${prefs.facebookUrl}|${prefs.telegramUrl}|${prefs.waChannelUrl}")
            hint = "YT|FB|TG|WA_Channel"
        }
        AlertDialog.Builder(this)
            .setTitle("Social Media Links")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val parts = input.text.toString().split("|")
                if (parts.isNotEmpty()) prefs.youtubeUrl = parts[0].trim()
                if (parts.size > 1) prefs.facebookUrl = parts[1].trim()
                if (parts.size > 2) prefs.telegramUrl = parts[2].trim()
                if (parts.size > 3) prefs.waChannelUrl = parts[3].trim()
                Toast.makeText(this, "Social links save ho gaye", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveBitmapToGallery(bitmap: Bitmap, displayName: String) {
        val resolver = contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "$displayName.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/SmartClickPro")
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        if (uri != null) {
            val out: OutputStream? = resolver.openOutputStream(uri)
            out?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            Toast.makeText(this, "HD Photo Gallery mein save ho gayi", Toast.LENGTH_SHORT).show()
        }
    }
}
