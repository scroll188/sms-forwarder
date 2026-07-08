package com.example.smsforwarder

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var senderInput: EditText
    private lateinit var targetInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rootView = findViewById<android.view.View>(android.R.id.content)
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, insets ->
        val systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars())
        view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
        insets
        }

        senderInput = findViewById(R.id.senderInput)
        targetInput = findViewById(R.id.targetInput)
        val statusText: TextView = findViewById(R.id.statusText)
        val saveButton: Button = findViewById(R.id.saveButton)
        val permissionButton: Button = findViewById(R.id.permissionButton)

        senderInput.setText(Prefs.getSender(this))
        targetInput.setText(Prefs.getTarget(this))

        updateStatus(statusText)

        permissionButton.setOnClickListener {
            requestSmsPermissions()
        }

        saveButton.setOnClickListener {
            val sender = senderInput.text.toString().trim()
            val target = targetInput.text.toString().trim()
            if (sender.isEmpty() || target.isEmpty()) {
                Toast.makeText(this, "Uzupełnij oba pola", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Prefs.saveConfig(this, sender, target)
            Toast.makeText(this, "Zapisano ustawienia", Toast.LENGTH_SHORT).show()
            updateStatus(statusText)
        }
    }

    override fun onResume() {
        super.onResume()
        val statusText: TextView? = findViewById(R.id.statusText)
        statusText?.let { updateStatus(it) }
    }

    private fun updateStatus(statusText: TextView) {
        val hasPermissions = hasSmsPermissions()
        statusText.text = if (hasPermissions) {
            "Uprawnienia SMS: przyznane"
        } else {
            "Uprawnienia SMS: BRAK - kliknij przycisk poniżej"
        }
    }

    private fun hasSmsPermissions(): Boolean {
        val receive = ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS)
        val send = ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
        return receive == PackageManager.PERMISSION_GRANTED &&
                send == PackageManager.PERMISSION_GRANTED
    }

    private fun requestSmsPermissions() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.SEND_SMS),
            REQUEST_CODE_SMS
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        val statusText: TextView = findViewById(R.id.statusText)
        updateStatus(statusText)
    }

    companion object {
        private const val REQUEST_CODE_SMS = 1001
    }
}
