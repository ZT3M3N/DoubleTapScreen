package com.example.doubletapscreen

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var serviceRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnOverlay = findViewById<Button>(R.id.btnOverlayPermission)
        val btnToggleService = findViewById<Button>(R.id.btnToggleService)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        btnOverlay.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            } else {
                updateStatus(tvStatus)
            }
        }

        btnToggleService.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                updateStatus(tvStatus, "Falta el permiso de superposición.")
                return@setOnClickListener
            }

            if (!serviceRunning) {
                val intent = Intent(this, OverlayService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(intent)
                } else {
                    startService(intent)
                }
                serviceRunning = true
                btnToggleService.text = "Detener simulador"
            } else {
                stopService(Intent(this, OverlayService::class.java))
                serviceRunning = false
                btnToggleService.text = "Iniciar simulador"
            }
            updateStatus(tvStatus)
        }

        updateStatus(tvStatus)
    }

    private fun updateStatus(tv: TextView, extra: String = "") {
        val overlayOk = Settings.canDrawOverlays(this)
        tv.text = "Permiso de superposición: ${if (overlayOk) "OK" else "Falta"}\n$extra"
    }
}
