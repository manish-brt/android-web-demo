package com.manish.webviewdemo.data

import com.manish.webviewdemo.data.dao.UrlHistoryDao
import com.manish.webviewdemo.model.UrlHistoryItem
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [UrlHistoryItem::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun urlHistoryDao(): UrlHistoryDao
}
