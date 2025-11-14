package com.manish.webviewdemo.notification

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.manish.webviewdemo.R
import java.nio.channels.Channel

object MyNotificationManager {
    fun showSimpleNotification(context: Context, title: String, message: String, tag: String) {

        val CHANNEL_ID = "121"

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_name)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        with(NotificationManagerCompat.from(context)) {
            notify(tag.hashCode(), builder.build()) // Unique ID per tag
        }
    }
}