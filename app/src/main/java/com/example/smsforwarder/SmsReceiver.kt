package com.example.smsforwarder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.SmsManager
import android.telephony.SmsMessage
import android.util.Log

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != "android.provider.Telephony.SMS_RECEIVED") return

        val sender = Prefs.getSender(context)
        val target = Prefs.getTarget(context)

        if (sender.isBlank() || target.isBlank()) {
            Log.w(TAG, "Brak skonfigurowanego nadawcy lub numeru docelowego, pomijam")
            return
        }

        val pdus = extractPdus(intent)
        if (pdus.isEmpty()) return

        // Złóż wiadomość z części (SMS może być podzielony na kilka segmentów)
        val originatingAddress = StringBuilder()
        val fullBody = StringBuilder()

        for (pdu in pdus) {
            val format = intent.getStringExtra("format")
            val msg: SmsMessage = if (format != null) {
                SmsMessage.createFromPdu(pdu as ByteArray, format)
            } else {
                @Suppress("DEPRECATION")
                SmsMessage.createFromPdu(pdu as ByteArray)
            }
            if (originatingAddress.isEmpty()) {
                originatingAddress.append(msg.originatingAddress ?: "")
            }
            fullBody.append(msg.messageBody)
        }

        val from = originatingAddress.toString()

        // Porównanie numeru nadawcy (dopuszczamy dopasowanie częściowe, np. bez prefiksu kraju)
        if (!numberMatches(from, sender)) {
            Log.d(TAG, "Nadawca $from nie pasuje do filtra $sender, pomijam")
            return
        }

        forwardSms(context, target, "Od: $from\n${fullBody}")
    }

    private fun extractPdus(intent: Intent): Array<*> {
        val bundle = intent.extras ?: return emptyArray<Any>()
        return (bundle.get("pdus") as? Array<*>) ?: emptyArray<Any>()
    }

        private fun numberMatches(received: String, filter: String): Boolean {
        val filterIsNumeric = filter.any { it.isDigit() } && filter.all { it.isDigit() || it == '+' || it == ' ' }
        return if (filterIsNumeric) {
            val cleanReceived = received.replace(Regex("[^0-9+]"), "")
            val cleanFilter = filter.replace(Regex("[^0-9+]"), "")
            cleanFilter.isNotEmpty() && (cleanReceived.endsWith(cleanFilter) || cleanFilter.endsWith(cleanReceived))
        } else {
            received.trim().equals(filter.trim(), ignoreCase = true) ||
                received.contains(filter, ignoreCase = true)
        }
    }

    private fun forwardSms(context: Context, target: String, body: String) {
        try {
            val smsManager = SmsManager.getDefault()
            val parts = smsManager.divideMessage(body)
            smsManager.sendMultipartTextMessage(target, null, parts, null, null)
            Log.i(TAG, "Wiadomość przekazana na $target")
        } catch (e: Exception) {
            Log.e(TAG, "Błąd podczas przekazywania SMS", e)
        }
    }

    companion object {
        private const val TAG = "SmsReceiver"
    }
}
