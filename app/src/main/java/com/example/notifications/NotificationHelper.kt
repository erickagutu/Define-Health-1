package com.example.notifications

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

object NotificationHelper {
    const val CHANNEL_DAILY_CHECKIN = "daily_checkin_channel"
    const val CHANNEL_HEALTH_TIPS = "health_tips_channel"
    const val CHANNEL_ADMIN_BROADCAST = "admin_broadcast_channel"

    const val EXTRA_NAV_DESTINATION = "extra_nav_destination"
    const val DEST_CHECKIN = "checkin"
    const val DEST_STORE = "store"
    const val DEST_HOME = "home"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val checkInChannel = NotificationChannel(
                CHANNEL_DAILY_CHECKIN,
                "Daily Wellness Check-Ins",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily reminders asking how you feel physically and mentally"
            }

            val tipsChannel = NotificationChannel(
                CHANNEL_HEALTH_TIPS,
                "Health Tips & Recommendations",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Personalized health tips and curated wellness product suggestions"
            }

            val broadcastChannel = NotificationChannel(
                CHANNEL_ADMIN_BROADCAST,
                "Admin Wellness Broadcasts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Important announcements and broadcasts from Define Health admins"
            }

            manager.createNotificationChannels(listOf(checkInChannel, tipsChannel, broadcastChannel))
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showDailyCheckInNotification(context: Context) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_DESTINATION, DEST_CHECKIN)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY_CHECKIN)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(context.getString(R.string.daily_checkin_notif_title))
            .setContentText(context.getString(R.string.daily_checkin_notif_body))
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(context.getString(R.string.daily_checkin_notif_body))
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(1001, notification)
    }

    fun showHealthTipNotification(context: Context, title: String, body: String, openStore: Boolean = false) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_DESTINATION, if (openStore) DEST_STORE else DEST_HOME)
        }
        val notifId = (System.currentTimeMillis() % 100000).toInt() + 2000
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_HEALTH_TIPS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
    }

    fun showAdminBroadcastNotification(context: Context, title: String, message: String) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_DESTINATION, DEST_HOME)
        }
        val notifId = (System.currentTimeMillis() % 100000).toInt() + 3000
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ADMIN_BROADCAST)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Define Health Broadcast: $title")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
    }
}
