package com.manish.webviewdemo.webbridge

import android.webkit.JavascriptInterface
import com.manish.webviewdemo.ui.web.WebViewModel

class WebAppInterface(private val viewModel: WebViewModel) {

    // 1. Web -> Native: Request a Notification
    @JavascriptInterface
    fun requestNotification(title: String, message: String, tag: String) {
        viewModel.onNotificationRequested(title, message, tag)
    }

    // 2. Web -> Native: Request a Background Job
    @JavascriptInterface
    fun scheduleCleanupWork(dataJson: String) {
        viewModel.onWorkRequested(dataJson)
    }

    // 3. Web -> Native: Navigation Tracking (Optional, for Deep Linking)
    @JavascriptInterface
    fun notifyPageChanged(url: String) {
        viewModel.onUrlChanged(url)
    }

    @JavascriptInterface
    fun showUploadCompleteNotification(fileName: String, bytesTransferred: Long) {
        viewModel.onUploadComplete(fileName, bytesTransferred)
    }
}