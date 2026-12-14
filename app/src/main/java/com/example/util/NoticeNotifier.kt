package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object NoticeNotifier {
    private const val NOTICES_CHANNEL_ID = "udvabon_notices_channel"
    private const val MESSAGES_CHANNEL_ID = "udvabon_messages_channel"
    const val EXTRA_NAV_TARGET = "udvabon_nav_target"
    const val NAV_TARGET_NOTICE = "notice"
    const val NAV_TARGET_CHAT = "chat"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val noticeChannel = NotificationChannel(
                NOTICES_CHANNEL_ID,
                "Udvabon Notices",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Official notices and organizational updates from Udvabon Joypurhat"
                enableVibration(true)
            }
            val messageChannel = NotificationChannel(
                MESSAGES_CHANNEL_ID,
                "Udvabon Messages & Prep Chat",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Incoming messages from Program Prep, Secretariat, and Wing chats"
                enableVibration(true)
            }
            manager.createNotificationChannel(noticeChannel)
            manager.createNotificationChannel(messageChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun buildLaunchIntent(context: Context, navTarget: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_NAV_TARGET, navTarget)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showNoticeNotification(context: Context, title: String, body: String) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return
        val notifId = ("notice_$title$body".hashCode().let { if (it == 0) 1001 else it })
        val pendingIntent = buildLaunchIntent(context, NAV_TARGET_NOTICE, notifId)
        val notification = NotificationCompat.Builder(context, NOTICES_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context)
                .notify(notifId, notification)
        }
    }

    fun showMessageNotification(
        context: Context,
        senderName: String,
        channelTitle: String,
        body: String
    ) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return
        val title = if (channelTitle.isNotBlank()) "$senderName • $channelTitle" else senderName
        val notifId = ("msg_${senderName}_${System.currentTimeMillis() / 1000}".hashCode())
        val pendingIntent = buildLaunchIntent(context, NAV_TARGET_CHAT, notifId)
        val notification = NotificationCompat.Builder(context, MESSAGES_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context)
                .notify(notifId, notification)
        }
    }
}
