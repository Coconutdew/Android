package com.example.profile

import android.content.Context
import android.content.Intent

object NotificationHelper {

    fun sendReminderNotification(context: Context, userName: String, activityProvider: ProfileActivityProvider) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(NotificationReceiver.EXTRA_USER_NAME, userName)
        }
        context.sendBroadcast(intent)
    }
}