package com.manish.webviewdemo.webbridge

import android.Manifest
import android.net.Uri
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.PermissionRequest.RESOURCE_AUDIO_CAPTURE
import android.webkit.PermissionRequest.RESOURCE_VIDEO_CAPTURE
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.activity.result.ActivityResultLauncher

private const val CONSOLE_TAG = "WebViewConsole" // Define a tag for Logcat

class CustomWebChromeClient(
    private val launcher: ActivityResultLauncher<Array<String>>? = null,
    private val onFileChooserRequest: (ValueCallback<Array<Uri>>?, FileChooserParams?) -> Unit,
    private val onPermissionRequest: (PermissionRequest?) -> Unit,
) : WebChromeClient() {

    private var fileUploadCallback: ValueCallback<Array<Uri>>? = null

    private val RESOURCE_NOTIFICATIONS = "android.webkit.resource.NOTIFICATIONS"

    private var geolocationCallback: GeolocationPermissions.Callback? = null
    private var geolocationOrigin: String? = null

    override fun onGeolocationPermissionsShowPrompt(
        origin: String?,
        callback: GeolocationPermissions.Callback?
    ) {
        geolocationCallback = callback
        geolocationOrigin = origin

        // Trigger the native Android permission dialog
        launcher?.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION))
    }

    fun onGeolocationPermissionResult(granted: Boolean) {
        if (granted) {
            // If user granted permission, grant it to the web page
            geolocationCallback?.invoke(geolocationOrigin, true, false)
        } else {
            // If user denied permission, deny it for the web page
            geolocationCallback?.invoke(geolocationOrigin, false, false)
        }
        // Clear the stored callback and origin
        geolocationCallback = null
        geolocationOrigin = null
    }

    override fun onShowFileChooser(
        webView: WebView?,
        filePathCallback: ValueCallback<Array<Uri>>?,
        fileChooserParams: FileChooserParams?
    ): Boolean {
        // 1. Store the callback to send the file URI back later
//        fileUploadCallback = filePathCallback

        // 2. Create the Intent (e.g., allow images and PDFs)
//        val intent = fileChooserParams?.createIntent()
//        intent?.type = "*/*" // Or "image/*" etc.

        // 3. Launch the native file picker via the launcher
        // This launcher needs to be passed from the Composable/Activity
        // launchPicker.launch(intent)

        // In a Compose environment, you'd trigger an action in the ViewModel
        // that the Screen observes to launch the ActivityResultLauncher.

        onFileChooserRequest(filePathCallback, fileChooserParams)

        return true
    }

    override fun onPermissionRequest(request: PermissionRequest?) {
        val resources = request?.resources ?: emptyArray()
//        // Check if the request includes the Notification resource
        if (resources.any { it == RESOURCE_NOTIFICATIONS }) {
            request?.grant(resources)
            return
        }

        val permissionsToGrant = resources.filter {
            // Check for Camera and/or Microphone access
            it == RESOURCE_VIDEO_CAPTURE || it == RESOURCE_AUDIO_CAPTURE
            // Include other resources you support, like RESOURCE_NOTIFICATIONS, here
        }.toTypedArray()

        if (permissionsToGrant.isNotEmpty()) {
            // CRITICAL: Grant the requested permissions
            request?.grant(permissionsToGrant)
            return
        }

        onPermissionRequest(request)

//        super.onPermissionRequest(request)
    }

    override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
        if (consoleMessage != null) {
            val message = "${consoleMessage.message()} -- From line " +
                    "${consoleMessage.lineNumber()} of ${consoleMessage.sourceId()}"
            when (consoleMessage.messageLevel()) {
                ConsoleMessage.MessageLevel.ERROR -> Log.e(CONSOLE_TAG, message)
                ConsoleMessage.MessageLevel.WARNING -> Log.w(CONSOLE_TAG, message)
                else -> Log.i(CONSOLE_TAG, message)
            }
        }
        return true // Return true to indicate you've handled the message
    }

    // Method to be called by the ViewModel/Screen after a file is selected
//    fun onFileSelected(resultUris: Array<Uri>?) {
//        fileUploadCallback?.onReceiveValue(resultUris)
//        fileUploadCallback = null
//    }

}