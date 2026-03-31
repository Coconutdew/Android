    package com.example.work1.utils

    import android.content.Context
    import android.content.Intent
    import com.example.work1.receiver.ReminderReceiver

    object NotificationHelper {

        fun sendReminderNotification(context: Context, userName: String) {
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                putExtra(ReminderReceiver.EXTRA_USER_NAME, userName)
            }
            context.sendBroadcast(intent)
        }
    }