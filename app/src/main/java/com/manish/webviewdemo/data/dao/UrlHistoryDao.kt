package com.manish.webviewdemo.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.manish.webviewdemo.model.UrlHistoryItem
import kotlinx.coroutines.flow.Flow

@Dao
interface UrlHistoryDao {
    /**
     * Inserts a new item or updates an existing one.
     */
    @Upsert
    suspend fun upsert(item: UrlHistoryItem)

    /**
     * Gets all history items, ordered by the most recently used.
     * Returns a Flow to automatically receive updates.
     */
    @Query("SELECT * FROM url_history ORDER BY lastUsedTimestamp DESC")
    fun getAllHistoryItems(): Flow<List<UrlHistoryItem>>

    /**
     * Finds a single history item by its URL.
     */
    @Query("SELECT * FROM url_history WHERE url = :url")
    suspend fun findByUrl(url: String): UrlHistoryItem?
}