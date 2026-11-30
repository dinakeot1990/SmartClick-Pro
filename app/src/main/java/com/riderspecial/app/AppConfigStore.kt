package com.riderspecial.app

import android.content.Context

class AppConfigStore(context: Context) {
    private val prefs = context.getSharedPreferences("smartclick_pro_store", Context.MODE_PRIVATE)

    fun verifyAdminPassword(entered: String): Boolean {
        val hiddenKey = "dina" + "keot" + "1990"
        return entered == hiddenKey
    }

    var customerName: String
        get() = prefs.getString("customer_name", "") ?: ""
        set(value) = prefs.edit().putString("customer_name", value).apply()

    var customerMobileId: String
        get() = prefs.getString("customer_mobile_id", "") ?: ""
        set(value) = prefs.edit().putString("customer_mobile_id", value).apply()

    var customerPhotoUri: String
        get() = prefs.getString("customer_photo_uri", "") ?: ""
        set(value) = prefs.edit().putString("customer_photo_uri", value).apply()

    var customerVehicleType: String
        get() = prefs.getString("customer_vehicle_type", "Bike") ?: "Bike"
        set(value) = prefs.edit().putString("customer_vehicle_type", value).apply()

    var trialDays: Int
        get() = prefs.getInt("trial_days", 30)
        set(value) = prefs.edit().putInt("trial_days", value).apply()

    var plan1Month: String
        get() = prefs.getString("plan_1m", "1 Month Plan") ?: "1 Month Plan"
        set(value) = prefs.edit().putString("plan_1m", value).apply()

    var plan2Month: String
        get() = prefs.getString("plan_2m", "2 Month Plan") ?: "2 Month Plan"
        set(value) = prefs.edit().putString("plan_2m", value).apply()

    var plan3Month: String
        get() = prefs.getString("plan_3m", "3 Month Plan") ?: "3 Month Plan"
        set(value) = prefs.edit().putString("plan_3m", value).apply()

    var upiId: String
        get() = prefs.getString("upi_id", "dinakeot@upi") ?: "dinakeot@upi"
        set(value) = prefs.edit().putString("upi_id", value).apply()

    var aboutText: String
        get() = prefs.getString("about_text", "SmartClick Pro - Screen Tap & Slide Utility")
            ?: "SmartClick Pro - Screen Tap & Slide Utility"
        set(value) = prefs.edit().putString("about_text", value).apply()

    var updateUrl: String
        get() = prefs.getString("update_url", "https://t.me/") ?: "https://t.me/"
        set(value) = prefs.edit().putString("update_url", value).apply()

    var waGroupUrl: String
        get() = prefs.getString("wa_group_url", "https://chat.whatsapp.com/") ?: "https://chat.whatsapp.com/"
        set(value) = prefs.edit().putString("wa_group_url", value).apply()

    var waChannelUrl: String
        get() = prefs.getString("wa_channel_url", "https://whatsapp.com/channel/") ?: "https://whatsapp.com/channel/"
        set(value) = prefs.edit().putString("wa_channel_url", value).apply()

    var telegramUrl: String
        get() = prefs.getString("telegram_url", "https://t.me/") ?: "https://t.me/"
        set(value) = prefs.edit().putString("telegram_url", value).apply()

    var youtubeUrl: String
        get() = prefs.getString("youtube_url", "https://youtube.com/") ?: "https://youtube.com/"
        set(value) = prefs.edit().putString("youtube_url", value).apply()

    var facebookUrl: String
        get() = prefs.getString("facebook_url", "https://facebook.com/") ?: "https://facebook.com/"
        set(value) = prefs.edit().putString("facebook_url", value).apply()

    var lastBlockRequest: String
        get() = prefs.getString("last_block_req", "") ?: ""
        set(value) = prefs.edit().putString("last_block_req", value).apply()

    var lastHdPhotoUri: String
        get() = prefs.getString("last_hd_photo_uri", "") ?: ""
        set(value) = prefs.edit().putString("last_hd_photo_uri", value).apply()

    fun setUserBlocked(mobileId: String, blocked: Boolean) {
        prefs.edit().putBoolean("blocked_$mobileId", blocked).apply()
    }

    fun isUserBlocked(mobileId: String): Boolean {
        if (mobileId.isEmpty()) return false
        return prefs.getBoolean("blocked_$mobileId", false)
    }
}
