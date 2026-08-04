package com.example.doubletapscreen

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager

    private var bubbleView: View? = null
    private var blackoutView: View? = null

    private lateinit var bubbleParams: WindowManager.LayoutParams
    private lateinit var blackoutParams: WindowManager.LayoutParams

    private lateinit var bubbleGestureDetector: GestureDetector
    private lateinit var blackoutGestureDetector: GestureDetector

    private var isScreenSimulatedOff = false

    override fun onCreate() {
        super.onCreate()
        startForegroundWithNotification()

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        setupBubble()
        setupBlackout()

        showBubble()
    }

    private fun startForegroundWithNotification() {
        val channelId = "double_tap_screen_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Simulador doble toque",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val stopIntent = Intent(this, OverlayService::class.java).apply { action = ACTION_STOP }
        val stopPendingIntent = PendingIntent.getService(
            this, 0, stopIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Simulador activo")
            .setContentText("Doble toque para simular apagar/encender la pantalla")
            .setSmallIcon(android.R.drawable.ic_lock_power_off)
            .addAction(0, "Detener", stopPendingIntent)
            .setOngoing(true)
            .build()

        startForeground(1, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
        }
        return START_STICKY
    }

    private fun overlayLayoutType(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
    }

    // ---------- BURBUJA (estado: pantalla "encendida") ----------

    private fun setupBubble() {
        val size = (56 * resources.displayMetrics.density).toInt()

        bubbleView = View(this).apply {
            setBackgroundColor(Color.parseColor("#3F51B5"))
        }

        bubbleParams = WindowManager.LayoutParams(
            size,
            size,
            overlayLayoutType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 300
        }

        bubbleGestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                simulateScreenOff()
                return true
            }
        })

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        bubbleView?.setOnTouchListener { _, event ->
            bubbleGestureDetector.onTouchEvent(event)
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = bubbleParams.x
                    initialY = bubbleParams.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    bubbleParams.x = initialX + (event.rawX - initialTouchX).toInt()
                    bubbleParams.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(bubbleView, bubbleParams)
                    true
                }
                else -> true
            }
        }
    }

    // ---------- PANTALLA NEGRA (estado: pantalla "apagada") ----------

    private fun setupBlackout() {
        blackoutView = View(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        blackoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            overlayLayoutType(),
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.OPAQUE
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }

        blackoutGestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                simulateScreenOn()
                return true
            }
        })

        blackoutView?.setOnTouchListener { _, event ->
            blackoutGestureDetector.onTouchEvent(event)
            true
        }
    }

    // ---------- Transiciones ----------

    private fun simulateScreenOff() {
        if (isScreenSimulatedOff) return
        isScreenSimulatedOff = true
        hideBubble()
        showBlackout()
    }

    private fun simulateScreenOn() {
        if (!isScreenSimulatedOff) return
        isScreenSimulatedOff = false
        hideBlackout()
        showBubble()
    }

    private fun showBubble() {
        if (bubbleView?.isAttachedToWindow != true) {
            windowManager.addView(bubbleView, bubbleParams)
        }
    }

    private fun hideBubble() {
        if (bubbleView?.isAttachedToWindow == true) {
            windowManager.removeView(bubbleView)
        }
    }

    private fun showBlackout() {
        if (blackoutView?.isAttachedToWindow != true) {
            windowManager.addView(blackoutView, blackoutParams)
        }
    }

    private fun hideBlackout() {
        if (blackoutView?.isAttachedToWindow == true) {
            windowManager.removeView(blackoutView)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        hideBubble()
        hideBlackout()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_STOP = "com.example.doubletapscreen.ACTION_STOP"
    }
}
