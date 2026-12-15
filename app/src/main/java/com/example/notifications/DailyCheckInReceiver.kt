package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class DailyCheckInReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        NotificationHelper.showDailyCheckInNotification(context)
    }
}
