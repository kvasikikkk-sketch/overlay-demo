package com.example.overlaydemo

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.View
import android.view.WindowManager
import kotlin.math.cos
import kotlin.math.sin

class OverlayService : Service() {
    private var overlayView: EspOverlayView? = null
    private lateinit var wm: WindowManager
    private val handler = Handler(Looper.getMainLooper())
    private var phase = 0f

    private val animate = object : Runnable {
        override fun run() {
            phase += 0.04f
            overlayView?.updateTarget(0.5f + 0.3f * cos(phase), 0.5f + 0.3f * sin(phase))
            handler.postDelayed(this, 16L)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        startForegroundNotification()
        addOverlay()
        handler.post(animate)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        overlayView?.let { runCatching { wm.removeView(it) } }
        overlayView = null
    }

    private fun addOverlay() {
        val view = EspOverlayView(this)
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        runCatching { wm.addView(view, params) }.onSuccess { overlayView = view }
    }

    private fun startForegroundNotification() {
        val channelId = "overlay_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(channelId) == null) {
                nm.createNotificationChannel(NotificationChannel(channelId, "Overlay", NotificationManager.IMPORTANCE_LOW))
            }
        }
        val notif = Notification.Builder(this, channelId)
            .setContentTitle("Overlay запущен")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(1, notif, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, notif)
        }
    }

    class EspOverlayView(context: Context) : View(context) {
        private val density = resources.displayMetrics.density
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.RED
            style = Paint.Style.STROKE
            strokeWidth = 3f * density
        }
        private var tx = 0.5f
        private var ty = 0.5f
        private val boxSizePx = 120f * density

        fun updateTarget(x: Float, y: Float) {
            tx = x; ty = y; invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = tx * width; val cy = ty * height
            val half = boxSizePx / 2f
            canvas.drawRect(cx - half, cy - half, cx + half, cy + half, paint)
        }
    }
}
