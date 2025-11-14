package com.manish.webviewdemo.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.manish.webviewdemo.R

object NotificationHelper {
    private const val CHANNEL_ID = "upload_status_channel"
    private const val NOTIFICATION_ID = 1001

    fun showNotificationForUpload(context: Context, title: String, message: String) {

        createNotificationChannelForUpload(context)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_name) // Use your own icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        with(NotificationManagerCompat.from(context)) {
            // Notify with a fixed ID, or use a unique ID for multiple notifications
            notify(NOTIFICATION_ID, builder.build())
        }
    }

    private fun createNotificationChannelForUpload(context: Context) {
        // Create the NotificationChannel, but only on API 26+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Upload Status"
            val descriptionText = "Notifications for file upload completion."
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }

            // Register the channel with the system
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}