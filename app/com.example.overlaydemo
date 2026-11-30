package com.example.overlaydemo

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        val status = TextView(this).apply {
            text = "Разрешение: ${if (canOverlay()) "есть ✓" else "нет ✗"}"
        }

        val btnPermission = Button(this).apply {
            text = "Выдать разрешение"
            setOnClickListener {
                if (!canOverlay()) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                } else {
                    Toast.makeText(this@MainActivity, "Уже есть", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val btnStart = Button(this).apply {
            text = "Запустить оверлей"
            setOnClickListener {
                if (!canOverlay()) {
                    Toast.makeText(this@MainActivity, "Сначала разрешение!", Toast.LENGTH_SHORT).show()
                } else {
                    val i = Intent(this@MainActivity, OverlayService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i) else startService(i)
                }
            }
        }

        val btnStop = Button(this).apply {
            text = "Остановить оверлей"
            setOnClickListener {
                stopService(Intent(this@MainActivity, OverlayService::class.java))
            }
        }

        layout.addView(status)
        layout.addView(btnPermission)
        layout.addView(btnStart)
        layout.addView(btnStop)
        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        recreate()
    }

    private fun canOverlay(): Boolean = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.canDrawOverlays(this) else true
}
