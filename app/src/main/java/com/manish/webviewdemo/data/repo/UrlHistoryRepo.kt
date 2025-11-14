package com.manish.webviewdemo.data.repo

import com.manish.webviewdemo.model.UrlHistoryItem
import kotlinx.coroutines.flow.Flow

interface UrlHistoryRepo {

    fun allHistoryItems(): Flow<List<UrlHistoryItem>>
    suspend fun addOrUpdateHistory(url: String)

}