package com.manish.webviewdemo.model

import androidx.compose.ui.text.intl.Locale
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date

@Entity(tableName = "url_history")
data class UrlHistoryItem(
    @PrimaryKey
    val url: String,
    val lastUsedTimestamp: Long = System.currentTimeMillis(),
    val useCount: Int = 1
) {
    val lastUsedDate: String
        get() {
            val date = Date(lastUsedTimestamp)
            val format = SimpleDateFormat("MMM dd, yyyy HH:mm")
            return format.format(date)
        }
}