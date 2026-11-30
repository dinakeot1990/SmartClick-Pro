package com.riderspecial.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var store: AppConfigStore
    private var pickMode = 0 // 1 = profile photo, 2 = block screenshot, 3 = hd chat photo

    private val vehicleOptions = listOf(
        "Bike",
        "Petrol Bike",
        "E-Bike",
        "E-Scooty",
        "Car",
        "Auto",
        "E-Rickshaw",
        "GoGo Auto"
    )

    private val mediaPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@registerForActivityResult
        contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        when (pickMode) {
            1 -> {
                store.customerPhotoUri = uri.toString()
                findViewById<ImageView>(R.id.ivCustomerPhoto).setImageURI(uri)
            }
            2 -> {
                store.lastHdPhotoUri = uri.toString()
                findViewById<ImageView>(R.id.ivBlockScreenshotPreview).setImageURI(uri)
            }
            3 -> {
                store.lastHdPhotoUri = uri.toString()
                findViewById<TextView>(R.id.tvChatHistory).append("\n[HD Photo Attached]")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        store = AppConfigStore(this)

        val btnAdmin = findViewById<Button>(R.id.btnOpenAdminPanel)
        val btnThreeDots = findViewById<ImageButton>(R.id.btnCustomerThreeDots)
        val etName = findViewById<EditText>(R.id.etCustomerName)
        val etMobileId = findViewById<EditText>(R.id.etCustomerMobileId)
        val ivPhoto = findViewById<ImageView>(R.id.ivCustomerPhoto)
        val spinner = findViewById<Spinner>(R.id.spVehicleType)

        etName.setText(store.customerName)
        etMobileId.setText(store.customerMobileId)
        if (store.customerPhotoUri.isNotEmpty()) {
            ivPhoto.setImageURI(Uri.parse(store.customerPhotoUri))
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, vehicleOptions).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spinner.adapter = adapter
        val savedIndex = vehicleOptions.indexOf(store.customerVehicleType).coerceAtLeast(0)
        spinner.setSelection(savedIndex)

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val chosen = vehicleOptions[position]
                store.customerVehicleType = chosen
                updateTopVehicleBadge(chosen)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        btnAdmin.setOnClickListener {
            val passInput = EditText(this).apply {
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                hint = "Admin Password"
            }
            AlertDialog.Builder(this)
                .setTitle("Admin Login")
                .setView(passInput)
                .setPositiveButton("Unlock") { _, _ ->
                    if (store.verifyAdminPassword(passInput.text.toString().trim())) {
                        startActivity(Intent(this, AdminPanelActivity::class.java))
                    } else {
                        Toast.makeText(this, "Wrong Password", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        btnThreeDots.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menu.add("About")
            popup.menu.add("Language (Assamese / Hindi / English)")
            popup.menu.add("Auto Update")
            popup.menu.add("WhatsApp Group & Telegram")
            popup.menu.add("Social Media (YT / FB / TG / WA Channel)")
            popup.setOnMenuItemClickListener { item ->
                when (item.title) {
                    "About" -> AlertDialog.Builder(this)
                        .setTitle("About")
                        .setMessage(store.aboutText)
                        .setPositiveButton("OK", null)
                        .show()
                    "Language (Assamese / Hindi / English)" -> showLanguageDialog()
                    "Auto Update" -> openUrl(store.updateUrl)
                    "WhatsApp Group & Telegram" -> openUrl(store.waGroupUrl)
                    "Social Media (YT / FB / TG / WA Channel)" -> showSocialDialog()
                }
                true
            }
            popup.show()
        }

        findViewById<Button>(R.id.btnPickCustomerPhoto).setOnClickListener {
            pickMode = 1
            mediaPicker.launch(arrayOf("image/*"))
        }

        findViewById<Button>(R.id.btnSaveCustomerId).setOnClickListener {
            val name = etName.text.toString().trim()
            val mobileId = etMobileId.text.toString().trim()
            if (name.isEmpty() || mobileId.isEmpty()) {
                Toast.makeText(this, "Name aur Mobile ID zaroori hai", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            store.customerName = name
            store.customerMobileId = mobileId
            store.customerVehicleType = vehicleOptions[spinner.selectedItemPosition]
            refreshBlockedOrActiveState()
            Toast.makeText(this, "ID Created (No OTP): $mobileId", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnPickBlockScreenshot).setOnClickListener {
            pickMode = 2
            mediaPicker.launch(arrayOf("image/*"))
        }

        findViewById<Button>(R.id.btnSendBlockRequest).setOnClickListener {
            val msg = findViewById<EditText>(R.id.etBlockRequestMsg).text.toString().trim()
            if (msg.isEmpty()) {
                Toast.makeText(this, "200 akshar ke andar wajah likhein", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            store.lastBlockRequest =
                "ID ${store.customerMobileId} (${store.customerVehicleType}): $msg"
            Toast.makeText(this, "Block reason request bhej di gayi", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnEnableAccessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        findViewById<Button>(R.id.btnStartTap).setOnClickListener {
            val svc = ScreenTapSlideService.instance
            if (svc == null) {
                Toast.makeText(this, "Accessibility ON karein", Toast.LENGTH_SHORT).show()
            } else {
                svc.startTapLoop(540f, 1200f, 150L)
            }
        }

        findViewById<Button>(R.id.btnStartSlide).setOnClickListener {
            val svc = ScreenTapSlideService.instance
            if (svc == null) {
                Toast.makeText(this, "Accessibility ON karein", Toast.LENGTH_SHORT).show()
            } else {
                svc.startSlideLoop(540f, 1400f, 540f, 600f, 350L)
            }
        }

        findViewById<Button>(R.id.btnStopTapSlide).setOnClickListener {
            ScreenTapSlideService.instance?.stopAction()
        }

        findViewById<Button>(R.id.btnPayUpi).setOnClickListener {
            val uri = Uri.parse("upi://pay?pa=${store.upiId}&pn=SmartClickPro")
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        }

        findViewById<Button>(R.id.btnAttachHdPhoto).setOnClickListener {
            pickMode = 3
            mediaPicker.launch(arrayOf("image/*"))
        }

        findViewById<Button>(R.id.btnSendChat).setOnClickListener {
            val etMsg = findViewById<EditText>(R.id.etChatMessage)
            val txt = etMsg.text.toString().trim()
            if (txt.isNotEmpty()) {
                findViewById<TextView>(R.id.tvChatHistory).append("\nYou: $txt")
                etMsg.setText("")
            }
        }

        updateTopVehicleBadge(store.customerVehicleType)
        refreshBlockedOrActiveState()
    }

    override fun onResume() {
        super.onResume()
        updateTopVehicleBadge(store.customerVehicleType)
        refreshBlockedOrActiveState()
        val enabled = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: ""
        val isOn = enabled.contains(packageName, ignoreCase = true)
        findViewById<TextView>(R.id.tvServiceStatus).text =
            if (isOn) "Accessibility Service: ON" else "Accessibility Service: OFF"
    }

    private fun updateTopVehicleBadge(vehicle: String) {
        findViewById<TextView>(R.id.tvTopVehicleTitle).text = "VEHICLE: ${vehicle.uppercase()}"
        val idPart = if (store.customerMobileId.isNotEmpty()) store.customerMobileId else "Not Set"
        val namePart = if (store.customerName.isNotEmpty()) store.customerName else "Customer"
        findViewById<TextView>(R.id.tvTopCustomerSummary).text = "$namePart | ID: $idPart | 3D HD"
    }

    private fun refreshBlockedOrActiveState() {
        val blocked = store.isUserBlocked(store.customerMobileId)
        findViewById<LinearLayout>(R.id.layoutBlockedBox).visibility =
            if (blocked) View.VISIBLE else View.GONE
        findViewById<LinearLayout>(R.id.layoutTapSlideControls).visibility =
            if (blocked) View.GONE else View.VISIBLE

        findViewById<TextView>(R.id.tvTrialBanner).text =
            "Trial: ${store.trialDays} Days | Plans: ${store.plan1Month}, ${store.plan2Month}, ${store.plan3Month}"
        findViewById<TextView>(R.id.tvUpiIdDisplay).text = "UPI ID: ${store.upiId}"
    }

    private fun showLanguageDialog() {
        val langs = arrayOf("Assamese", "Hindi", "English", "Bengali")
        AlertDialog.Builder(this)
            .setTitle("Select Language")
            .setItems(langs) { _, which ->
                Toast.makeText(this, "Selected: ${langs[which]}", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showSocialDialog() {
        val items = arrayOf("YouTube", "Facebook", "Telegram", "WhatsApp Channel")
        val urls = arrayOf(store.youtubeUrl, store.facebookUrl, store.telegramUrl, store.waChannelUrl)
        AlertDialog.Builder(this)
            .setTitle("Social Media")
            .setItems(items) { _, which -> openUrl(urls[which]) }
            .show()
    }

    private fun openUrl(url: String) {
        if (url.isNotBlank()) {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }
}
