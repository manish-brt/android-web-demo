package com.manish.webviewdemo.ui.web

import android.app.Application
import android.net.Uri
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import androidx.lifecycle.AndroidViewModel
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.manish.webviewdemo.data.worker.CleanupWorker
import com.manish.webviewdemo.notification.MyNotificationManager
import com.manish.webviewdemo.notification.NotificationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class WebViewModel @Inject constructor(
    private val application: Application
) : AndroidViewModel(application) {

    private val _currentUrl = MutableStateFlow("")
    val currentUrl: StateFlow<String> = _currentUrl.asStateFlow()

    private val _jsCommand = MutableSharedFlow<String>()
    val jsCommand: SharedFlow<String> = _jsCommand.asSharedFlow()

    private var filePathCallback: ValueCallback<Array<Uri>>? = null

    private val _filePickerIntent = MutableStateFlow<Pair<String, Boolean>?>(null)
    val filePickerIntent: StateFlow<Pair<String, Boolean>?> = _filePickerIntent.asStateFlow()

    private val _webPermissionRequest = MutableStateFlow<PermissionRequest?>(null)
    val webPermissionRequest: StateFlow<PermissionRequest?> = _webPermissionRequest.asStateFlow()

    fun onUrlChanged(url: String) {
        _currentUrl.value = url
        // Logic for navigation/deep linking can go here
    }

    // --- Native Integration Handlers ---

    fun onNotificationRequested(title: String, message: String, tag: String) {
        // Trigger the native notification creation logic
        MyNotificationManager.showSimpleNotification(
            application.applicationContext,
            title,
            message,
            tag
        )
    }

    fun onWorkRequested(dataJson: String) {
        // Enqueue a WorkManager job
        val workManager = WorkManager.getInstance(application.applicationContext)
        val workRequest = OneTimeWorkRequestBuilder<CleanupWorker>()
            // Pass the data received from the web
            .setInputData(workDataOf("WEB_DATA" to dataJson))
            .build()
        workManager.enqueue(workRequest)
    }

    // Called by the Worker/Service when new data is ready
    suspend fun pushDataToWeb(data: String) {
        // Escaped JSON/string containing the result
        val jsFunctionCall = "updateNativeData('${data}')"
        _jsCommand.emit(jsFunctionCall)
    }


    //File Picker Fn
    fun onFileChooserRequest(
        callback: ValueCallback<Array<Uri>>?,
        params: WebChromeClient.FileChooserParams?
    ) {
        // 1. Store the callback
        filePathCallback = callback

        // 2. Extract needed info and trigger the UI state
        val intentType = params?.acceptTypes?.firstOrNull{it.isNotBlank()} ?: "*/*"
        val allowMultiple = params?.mode == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE
        _filePickerIntent.value = Pair(intentType, allowMultiple)
    }

    /**
     * Called by the Compose Screen after a file has been selected (Success).
     */
    fun onFilePickerResult(uris: List<Uri>?) {
        // Deliver the results back to the WebView via the stored callback
        filePathCallback?.onReceiveValue(uris?.toTypedArray() ?: emptyArray())

        // Reset the state and callback
        filePathCallback = null
        _filePickerIntent.value = null
    }

    /**
     * Called if the user cancels the picker or the launch fails (Failure).
     */
    fun onPickerCanceled() {
        // Must send null back to the web page to prevent the webview from hanging
        filePathCallback?.onReceiveValue(null)
        filePathCallback = null
        _filePickerIntent.value = null
    }

    fun onUploadComplete(fileName: String, bytesTransferred: Long) {
        // 1. Format the data
        val sizeString = android.text.format.Formatter.formatFileSize(
            getApplication(), // Requires AndroidViewModel or passing Context
            bytesTransferred
        )

        val title = "Upload Complete"
        val message = "File '$fileName' uploaded successfully! Size: $sizeString"

        // 2. Trigger the Native Notification
        NotificationHelper.showNotificationForUpload(getApplication(), title, message)
    }

    fun onWebPermissionRequest(request: PermissionRequest) {
        _webPermissionRequest.value = request
    }

    fun clearWebPermissionRequest() {
        // Deny the request if it's still pending, then clear it.
        _webPermissionRequest.value?.deny()
        _webPermissionRequest.value = null
    }

    fun grantWebPermission() {
        // Grant the pending request, then clear it.
        _webPermissionRequest.value?.grant(_webPermissionRequest.value!!.resources)
        _webPermissionRequest.value = null
    }
}