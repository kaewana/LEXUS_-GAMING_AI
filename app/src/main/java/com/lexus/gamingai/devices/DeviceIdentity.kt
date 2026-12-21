package com.lexus.gamingai.devices

import android.content.Context
import java.util.UUID

object DeviceIdentity {
    private const val PREFS = "lexus_device"
    private const val KEY_DEVICE_ID = "device_id"

    fun getOrCreate(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_DEVICE_ID, null)
        if (existing != null) return existing

        val created = "LX-" + UUID.randomUUID().toString().take(8).uppercase()
        prefs.edit().putString(KEY_DEVICE_ID, created).apply()
        return created
    }
}
