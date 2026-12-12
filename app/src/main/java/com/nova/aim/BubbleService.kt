package com.nova.aim

import android.app.Service
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.*
import android.widget.*

class BubbleService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var panelParams: WindowManager.LayoutParams? = null
    private val purple = Color.rgb(164, 96, 255)
    private val dark = Color.rgb(25, 21, 39)

    override fun onCreate() {
        super.onCreate()
        startPanelNotification()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showBubble()
    }

    private fun startPanelNotification() {
        val channelId = "nova_aim_panel"
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "NOVA AIM", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("NOVA AIM работает")
            .setContentText("Плавающая панель активна")
            .setOngoing(true)
            .build()
        startForeground(1, notification)
    }

    private fun params(w: Int, h: Int) = WindowManager.LayoutParams(
        w, h, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.START; x = dp(16); y = dp(120) }

    private fun showBubble() {
        if (bubble != null) return
        bubble = TextView(this).apply {
            text = "N"
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            background = shape(purple, dp(100).toFloat())
            setOnTouchListener(dragListener { openPanel() })
        }
        bubbleParams = params(dp(58), dp(58))
        wm.addView(bubble, bubbleParams)
    }

    private fun openPanel() {
        if (panel != null) { closePanel(); return }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = shape(dark, dp(18).toFloat()).apply { setStroke(dp(1), purple) }
        }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val heading = TextView(this).apply {
            text = "NOVA AIM"
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        val close = TextView(this).apply {
            text = "  ×  "
            textSize = 25f
            setTextColor(Color.WHITE)
            setOnClickListener { closePanel() }
        }
        header.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(close)
        box.addView(header)
        val hint = TextView(this).apply {
            text = "ДЕМО-НАСТРОЙКИ • НЕ ВЛИЯЮТ НА ИГРУ"
            textSize = 9f
            setTextColor(purple)
            setPadding(0, 2, 0, 12)
        }
        box.addView(hint)
        addSlider(box, "Скорость поворота", 50)
        addSlider(box, "Плавность", 65)
        addSlider(box, "Дистанция (демо)", 40)
        addSlider(box, "Контроль отдачи (демо)", 0)
        addSlider(box, "Размер кнопки", 58, 32, 90) { size ->
            bubble?.let { v ->
                bubbleParams?.let { p -> p.width = dp(size); p.height = dp(size); wm.updateViewLayout(v, p) }
            }
        }
        addSlider(box, "Прозрачность кнопки", 100) { alpha ->
            bubble?.alpha = alpha / 100f
        }
        val stop = TextView(this).apply {
            text = "ОСТАНОВИТЬ ПАНЕЛЬ"
            gravity = Gravity.CENTER
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = shape(purple, dp(10).toFloat())
            setPadding(dp(10), dp(10), dp(10), dp(10))
            setOnClickListener { stopSelf() }
        }
        box.addView(stop)
        panel = box
        panelParams = params(dp(286), -2).apply { x = dp(8); y = dp(70) }
        wm.addView(box, panelParams)
    }

    private fun addSlider(parent: LinearLayout, label: String, initial: Int, min: Int = 0, maxValue: Int = 100, changed: (Int) -> Unit = {}) {
        val title = TextView(this).apply {
            text = "$label: $initial"
            textSize = 12f
            setTextColor(Color.WHITE)
        }
        parent.addView(title)
        val seek = SeekBar(this).apply {
            max = maxValue - min
            progress = initial.coerceIn(min, maxValue) - min
            progressTintList = android.content.res.ColorStateList.valueOf(purple)
            thumbTintList = android.content.res.ColorStateList.valueOf(purple)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                    val value = p + min
                    title.text = "$label: $value"
                    if (user) changed(value)
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        parent.addView(seek)
    }

    private fun closePanel() {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null
    }

    private fun dragListener(onTap: () -> Unit) = object : View.OnTouchListener {
        var sx = 0f; var sy = 0f; var ox = 0; var oy = 0; var moved = false
        override fun onTouch(v: View, e: MotionEvent): Boolean {
            val p = bubbleParams ?: return false
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx=e.rawX; sy=e.rawY; ox=p.x; oy=p.y; moved=false; return true }
                MotionEvent.ACTION_MOVE -> {
                    if (kotlin.math.abs(e.rawX-sx) > 7 || kotlin.math.abs(e.rawY-sy) > 7) moved=true
                    p.x=ox+(e.rawX-sx).toInt(); p.y=oy+(e.rawY-sy).toInt()
                    bubble?.let { wm.updateViewLayout(it,p) }; return true
                }
                MotionEvent.ACTION_UP -> { if (!moved) onTap(); return true }
            }
            return false
        }
    }

    private fun shape(color: Int, radius: Float) = GradientDrawable().apply {
        setColor(color); cornerRadius = radius
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        closePanel()
        bubble?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        bubble = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
