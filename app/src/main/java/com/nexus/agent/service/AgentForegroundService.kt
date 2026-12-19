package com.nexus.agent.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.nexus.agent.MainActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AgentForegroundService : Service() {

    companion object {
        private const val CHANNEL_ID = "nexus_agent_runner"
        private const val NOTIF_ID = 4001
        const val ACTION_STOP = "com.nexus.agent.ACTION_STOP_TASK"
        private const val ACTION_JARVIS_START = "com.nexus.agent.ACTION_JARVIS_START"
        private const val ACTION_JARVIS_STOP = "com.nexus.agent.ACTION_JARVIS_STOP"
        private const val ACTION_TASK_FINISHED = "com.nexus.agent.ACTION_TASK_FINISHED"
        const val EXTRA_STATUS = "extra_status"

        @Volatile private var jarvisActive = false
        @Volatile private var taskActive = false

        private val _stopSignal = MutableStateFlow(0L)
        val stopSignal = _stopSignal.asStateFlow()

        fun start(context: Context, status: String = "Agent running...") {
            taskActive = true
            dispatch(context, Intent(context, AgentForegroundService::class.java).putExtra(EXTRA_STATUS, status))
        }

        fun startJarvis(context: Context) {
            jarvisActive = true
            dispatch(context, Intent(context, AgentForegroundService::class.java).setAction(ACTION_JARVIS_START))
        }

        fun stopJarvis(context: Context) {
            jarvisActive = false
            if (taskActive) {
                dispatch(context, Intent(context, AgentForegroundService::class.java).setAction(ACTION_JARVIS_STOP))
            } else {
                context.stopService(Intent(context, AgentForegroundService::class.java))
            }
        }

        fun taskFinished(context: Context) {
            taskActive = false
            if (jarvisActive) {
                dispatch(context, Intent(context, AgentForegroundService::class.java).setAction(ACTION_TASK_FINISHED))
            } else {
                context.stopService(Intent(context, AgentForegroundService::class.java))
            }
        }

        private fun dispatch(context: Context, intent: Intent) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
            else context.startService(intent)
        }

        fun updateStatus(context: Context, status: String) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(NOTIF_ID, buildNotification(context, status))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, AgentForegroundService::class.java))
        }

        private fun buildNotification(context: Context, status: String): Notification {
            val openAppIntent = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val stopIntent = PendingIntent.getService(
                context,
                1,
                Intent(context, AgentForegroundService::class.java).apply { action = ACTION_STOP },
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            return NotificationCompat.Builder(context, CHANNEL_ID)
                .setContentTitle("NexusAgent Active")
                .setContentText(status)
                .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .setContentIntent(openAppIntent)
                .addAction(android.R.drawable.ic_delete, "Stop", stopIntent)
                .setOngoing(true)
                .setSilent(true)
                .build()
        }
    }

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        if (intent?.action == ACTION_STOP) {
            jarvisActive = false
            taskActive = false
            _stopSignal.value = System.currentTimeMillis()
            stopSelf()
            return START_NOT_STICKY
        }

        when (intent?.action) {
            ACTION_JARVIS_START -> jarvisActive = true
            ACTION_JARVIS_STOP -> jarvisActive = false
            ACTION_TASK_FINISHED -> taskActive = false
        }

        if (!jarvisActive && !taskActive && intent?.action != null) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val status = intent?.getStringExtra(EXTRA_STATUS)
            ?: if (jarvisActive) "Jarvis listening in background..." else "Agent running..."
        val notification = buildNotification(this, status)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val serviceTypes = (if (taskActive) ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC else 0) or
                (if (jarvisActive && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE else 0)
            startForeground(
                NOTIF_ID,
                notification,
                serviceTypes
            )
        } else {
            startForeground(NOTIF_ID, notification)
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "NexusAgent Execution",
                NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }
}
