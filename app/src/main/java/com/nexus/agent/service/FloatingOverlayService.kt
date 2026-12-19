package com.nexus.agent.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import com.nexus.agent.JarvisVoiceActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

class FloatingOverlayService : Service() {

    companion object {
        const val ACTION_UPDATE = "com.nexus.agent.OVERLAY_UPDATE"
        const val ACTION_IDLE_ORB = "com.nexus.agent.OVERLAY_IDLE_ORB"
        const val EXTRA_TEXT = "extra_text"

        private val _stopRequested = MutableStateFlow(0L)
        val stopRequested = _stopRequested.asStateFlow()

        fun showIdleOrb(context: Context) {
            if (!Settings.canDrawOverlays(context)) return
            val intent = Intent(context, FloatingOverlayService::class.java).apply {
                action = ACTION_IDLE_ORB
            }
            context.startService(intent)
        }

        fun showOrUpdate(context: Context, text: String) {
            if (!Settings.canDrawOverlays(context)) return
            val intent = Intent(context, FloatingOverlayService::class.java).apply {
                action = ACTION_UPDATE
                putExtra(EXTRA_TEXT, text)
            }
            context.startService(intent)
        }

        fun hide(context: Context) {
            context.stopService(Intent(context, FloatingOverlayService::class.java))
        }
    }

    private var windowManager: WindowManager? = null
    private var pillView: LinearLayout? = null
    private var statusTextView: TextView? = null
    private var stopButtonView: TextView? = null
    private var isIdleMode = true

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        createOverlayView()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (pillView == null) {
            createOverlayView()
        }
        when (intent?.action) {
            ACTION_IDLE_ORB -> {
                isIdleMode = true
                statusTextView?.text = "JARVIS"
                stopButtonView?.visibility = View.GONE
            }
            ACTION_UPDATE -> {
                isIdleMode = false
                val text = intent.getStringExtra(EXTRA_TEXT).orEmpty().ifBlank { "Running..." }
                statusTextView?.text = text.take(38)
                stopButtonView?.visibility = View.VISIBLE
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        pillView?.let {
            try {
                windowManager?.removeView(it)
            } catch (_: Exception) {
            }
        }
        pillView = null
        statusTextView = null
        stopButtonView = null
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createOverlayView() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(26, 16, 22, 16)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F004070D"))
                cornerRadius = 16f
                setStroke(4, Color.parseColor("#00F0FF"))
            }
        }

        val statusTv = TextView(this).apply {
            text = "JARVIS"
            setTextColor(Color.parseColor("#00F0FF"))
            textSize = 12f
            typeface = android.graphics.Typeface.MONOSPACE
            setPadding(4, 0, 10, 0)
        }

        val stopTv = TextView(this).apply {
            text = "ABORT"
            setTextColor(Color.WHITE)
            textSize = 11f
            typeface = android.graphics.Typeface.MONOSPACE
            setPadding(16, 8, 16, 8)
            visibility = View.GONE
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#FF2A85"))
                cornerRadius = 10f
            }
            setOnClickListener {
                _stopRequested.value = System.currentTimeMillis()
            }
        }

        container.addView(statusTv)
        container.addView(stopTv)

        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 24
            y = 240
        }

        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false

        container.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (abs(dx) > 12 || abs(dy) > 12) {
                        moved = true
                    }
                    // Gravity is TOP | END so x grows leftward
                    params.x = initialX - dx
                    params.y = initialY + dy
                    windowManager?.updateViewLayout(container, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved && isIdleMode) {
                        val voiceIntent = Intent(this@FloatingOverlayService, JarvisVoiceActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        startActivity(voiceIntent)
                    }
                    true
                }
                else -> false
            }
        }

        windowManager?.addView(container, params)
        pillView = container
        statusTextView = statusTv
        stopButtonView = stopTv
    }
}
