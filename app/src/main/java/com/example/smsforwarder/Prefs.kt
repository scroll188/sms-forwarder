package com.example.smsforwarder

import android.content.Context

object Prefs {
    private const val PREFS_NAME = "sms_forwarder_prefs"
    private const val KEY_SENDER = "sender_filter"
    private const val KEY_TARGET = "target_number"

    fun saveConfig(context: Context, sender: String, target: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_SENDER, sender.trim())
            .putString(KEY_TARGET, target.trim())
            .apply()
    }

    fun getSender(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SENDER, "") ?: ""
    }

    fun getTarget(context: Context): String {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_TARGET, "") ?: ""
    }
}
