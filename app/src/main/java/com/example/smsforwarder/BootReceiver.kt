package com.example.smsforwarder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Receiver manifestowy dla SMS_RECEIVED działa automatycznie po starcie systemu,
 * nawet bez tego BootReceivera - Android sam uruchamia aplikację, gdy przyjdzie SMS.
 * Ten receiver służy głównie do logowania i jako miejsce na ewentualną dodatkową
 * inicjalizację (np. start foreground service, jeśli w przyszłości będzie potrzebny).
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.i("BootReceiver", "System wystartował, SmsForwarder gotowy do pracy")
        }
    }
}
