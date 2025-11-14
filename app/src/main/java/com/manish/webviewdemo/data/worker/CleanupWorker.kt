package com.manish.webviewdemo.data.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.delay

class CleanupWorker(appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val webData = inputData.getString("WEB_DATA")

        // Perform background work (e.g., sync data, clear cache, ping a server)
        delay(5000) // Simulate a long task

        Log.d("Worker", "Cleanup Complete for data: $webData")

        // Optionally, send a local notification when done
        // NotificationManager.showSimpleNotification(...)

        return Result.success()
    }
}