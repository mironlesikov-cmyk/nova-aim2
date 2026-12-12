package com.nova.aim

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val purple = Color.rgb(157, 91, 255)
    private val bg = Color.rgb(17, 15, 28)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 34, 24, 24)
            setBackgroundColor(bg)
        }
        val title = TextView(this).apply {
            text = "NOVA AIM"
            textSize = 30f
            setTextColor(Color.WHITE)
            letterSpacing = .16f
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "NEON TRAINING PANEL"
            textSize = 11f
            setTextColor(purple)
            gravity = Gravity.CENTER
        }
        layout.addView(title)
        layout.addView(subtitle)
        val info = TextView(this).apply {
            text = "Плавающая панель с демонстрационными настройками. Значения сохраняются только в интерфейсе и не управляют играми."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 28, 0, 22)
        }
        layout.addView(info)

        val permission = Button(this).apply {
            text = "Разрешить отображение поверх окон"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")))
                } else startBubble()
            }
        }
        layout.addView(permission, matchWidth())

        val start = Button(this).apply {
            text = "ЗАПУСТИТЬ NOVA AIM"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) startBubble()
                else Toast.makeText(this@MainActivity, "Сначала разреши отображение поверх окон", Toast.LENGTH_LONG).show()
            }
        }
        layout.addView(start, matchWidth())

        val note = TextView(this).apply {
            text = "Панель можно перетаскивать по экрану. Нажми на круглую кнопку, чтобы открыть настройки."
            setTextColor(Color.GRAY)
            textSize = 12f
            setPadding(0, 24, 0, 0)
        }
        layout.addView(note)
        setContentView(layout)
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = 12 }

    private fun startBubble() {
        startService(Intent(this, BubbleService::class.java))
        Toast.makeText(this, "NOVA AIM запущен", Toast.LENGTH_SHORT).show()
    }
}
