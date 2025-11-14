package com.manish.webviewdemo.data.repo.impl

import com.manish.webviewdemo.data.dao.UrlHistoryDao
import com.manish.webviewdemo.data.repo.UrlHistoryRepo
import com.manish.webviewdemo.model.UrlHistoryItem
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UrlHistoryRepoImpl @Inject constructor(
    private val urlHistoryDao: UrlHistoryDao
) : UrlHistoryRepo {

    override fun allHistoryItems(): Flow<List<UrlHistoryItem>> {
        return urlHistoryDao.getAllHistoryItems()
    }

    override suspend fun addOrUpdateHistory(url: String) {
        val existingItem = urlHistoryDao.findByUrl(url)
        val newItem = if (existingItem != null) {
            // If it exists, update timestamp and increment count
            existingItem.copy(
                lastUsedTimestamp = System.currentTimeMillis(),
                useCount = existingItem.useCount + 1
            )
        } else {
            // If it's new, create a fresh item
            UrlHistoryItem(url = url)
        }
        // Use upsert to either insert or update the record in the database
        urlHistoryDao.upsert(newItem)
    }
}