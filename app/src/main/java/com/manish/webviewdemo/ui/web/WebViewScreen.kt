package com.manish.webviewdemo.ui.web

import android.Manifest
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.SyncStateContract.Helpers.update
import android.util.Base64
import android.view.View
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.ServiceWorkerClient
import android.webkit.ServiceWorkerController
import android.webkit.URLUtil
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.manish.webviewdemo.R
import com.manish.webviewdemo.constant.JSScript
import com.manish.webviewdemo.extension.cleanFileName
import com.manish.webviewdemo.webbridge.CustomWebChromeClient
import com.manish.webviewdemo.webbridge.WebAppInterface
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

object WebBridge {
    const val INTERFACE_NAME = "Android"
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun WebViewScreen(url: String, viewModel: WebViewModel) {

    val TARGET_URL_BASE = "https://blueimp.github.io/jQuery-File-Upload/"

    // Pre-parse the target URI's host and path for robust comparison
    val TARGET_HOST_AND_PATH = remember {
        android.net.Uri.parse(TARGET_URL_BASE).run { "$host$path" }
    }

    val webPermissionRequest by viewModel.webPermissionRequest.collectAsState()

    var webView by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    val currentUrl by viewModel.currentUrl.collectAsState()

    val pickerState by viewModel.filePickerIntent.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var chromeClient: CustomWebChromeClient? by remember { mutableStateOf(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        if (permissions[Manifest.permission.POST_NOTIFICATIONS] == true) {
            // User said YES. Now grant the permission to the web page.
            viewModel.grantWebPermission()
        } else {
            // User said NO. Deny the permission for the web page.
            viewModel.clearWebPermissionRequest()
        }

        if (permissions[Manifest.permission.READ_MEDIA_IMAGES] == false &&
            permissions[Manifest.permission.READ_EXTERNAL_STORAGE] == false
        ) {
            // If storage permission was denied while a picker was open, cancel it
            if (pickerState != null) {
                viewModel.onPickerCanceled()
            }
        }



        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        chromeClient?.onGeolocationPermissionResult(fineLocationGranted)

    }

    chromeClient = remember {
        CustomWebChromeClient(
            launcher = permissionLauncher, // Pass the launcher to the client
            onFileChooserRequest = { callback, params ->
                viewModel.onFileChooserRequest(callback, params)
            },
            onPermissionRequest = { pr ->
                if (pr?.resources?.contains(PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID) == true ||
                    pr?.resources?.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE) == true ||
                    pr?.resources?.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE) == true ||
                    pr?.resources?.contains(PermissionRequest.RESOURCE_MIDI_SYSEX) == true
                ) {
                    pr.grant(pr.resources)
                } else {
                    pr?.let { viewModel.onWebPermissionRequest(it) }
                }
            }
        )
    }

    val permissionsToRequest = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.POST_NOTIFICATIONS,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.CAMERA,
                Manifest.permission.READ_MEDIA_VIDEO
            )
        } else {
            // Android 12 and below
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.POST_NOTIFICATIONS,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.CAMERA,
            )
        }
    }


    // 2. The Native File Picker Launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
        onResult = { uris ->
            // Handle the result (list of URIs) and pass it to the ViewModel
            viewModel.onFilePickerResult(uris)
        }
    )

    LaunchedEffect(Unit) {
        permissionLauncher.launch(permissionsToRequest)
    }

    // 3. Trigger the File Picker based on ViewModel state
    LaunchedEffect(pickerState) {
        pickerState?.let { (type, multiple) ->
            // The logic to prepare the intent and launch the picker
            permissionLauncher.launch(permissionsToRequest)
            try {
//                if (permissionState.status.isGranted) {
//                    filePickerLauncher.launch(arrayOf(type))
//                } else {
//                    if (!permissionState.status.shouldShowRationale) {
//                        permissionState.launchPermissionRequest()
//                    } else {
//                        permissionState.launchPermissionRequest()
//                    }
//                }
//                 The OpenMultipleDocuments contract requires an array of MIME types
                filePickerLauncher.launch(arrayOf(type))
            } catch (e: Exception) {
                viewModel.onPickerCanceled()
            }
        }
    }

    LaunchedEffect(webPermissionRequest) {
        if (webPermissionRequest != null) {
            // When the ViewModel gets a request, launch the native permission dialog.
            permissionLauncher.launch(permissionsToRequest)
        }
    }

//    LaunchedEffect(permissionState.status) {
//        if (!permissionState.status.isGranted && pickerState != null) {
//            // If permission was denied while a file picker request was active,
//            // we must cancel it to unblock the WebView.
//            viewModel.onPickerCanceled()
//        }
//    }

    // --- TWA LOGIC MOVED INSIDE WebViewScreen ---
    val TWA_HOST = "twa-demo.vercel.app" // The host to open in a TWA

    fun launchTwa(context: Context, twaUrl: String) {
        val customTabsIntent = CustomTabsIntent.Builder()
            .setDefaultColorSchemeParams(
                CustomTabColorSchemeParams.Builder()
                    .setToolbarColor(ContextCompat.getColor(context, R.color.purple_200))
                    .build()
            )
            .build()
        try {
            customTabsIntent.launchUrl(context, twaUrl.toUri())
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open link.", Toast.LENGTH_SHORT).show()
        }
    }
    // --- END OF TWA LOGIC ---

    val mWebViewClient = remember {  object : WebViewClient() {

        override fun shouldOverrideUrlLoading(
            view: WebView?, request: WebResourceRequest?
        ): Boolean {
            val requestUrl = request?.url ?: return false
            val context = view?.context ?: return false
            // Rule 1: Check if the URL should be opened in a TWA
            if (requestUrl.host == TWA_HOST) {
                launchTwa(context, requestUrl.toString())
                return true // Tell the WebView we've handled it.
            }

            // Rule 2: (Example) Check if the URL is a phone number, email, etc.
            if (requestUrl.scheme != "http" && requestUrl.scheme != "https") {
                try {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            requestUrl
                        )
                    )
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "No app can handle this link.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                return true // Tell the WebView we've handled it.
            }

            // For all other "http" or "https" links, let the WebView handle it.
            return false
        }

        override fun onPageStarted(
            view: WebView?, url: String?, favicon: Bitmap?
        ) {
            super.onPageStarted(view, url, favicon)
            canGoBack = view?.canGoBack() ?: false
            url?.let { viewModel.onUrlChanged(it) }
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            super.onPageFinished(view, url)
            canGoBack = view?.canGoBack() ?: false

            val currentHostAndPath =
                url?.let { android.net.Uri.parse(it) }?.run { "$host$path" }

            if (currentHostAndPath == TARGET_HOST_AND_PATH) {
                // Inject the JS only when the correct page has loaded
                view?.evaluateJavascript(
                    JSScript.UPLOAD_COMPLETE_JS, null
                )
            }
        }
    }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = currentUrl.toUri().host ?: "Demo App") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                navigationIcon = {
                    // Back button integration
                    if (canGoBack) {
                        IconButton(onClick = { webView?.goBack() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Go back"
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier) {
            if (progress < 1f) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                factory = { context ->
                    WebView(context).apply {

                        setLayerType(View.LAYER_TYPE_HARDWARE, null)

                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                        settings.databaseEnabled = true
                        settings.databasePath =
                            context.getDir("databases", Context.MODE_PRIVATE).path
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = true
                        settings.allowContentAccess = true

                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

                        val standardUserAgent = WebSettings.getDefaultUserAgent(context)
                        settings.userAgentString = standardUserAgent.replace("; wv", "")

                        // 4. Configure Service Worker Controller (Optional but good practice)
                        // This gives you fine-grained control if needed later.
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            ServiceWorkerController.getInstance().setServiceWorkerClient(
                                object : ServiceWorkerClient() {
                                    override fun shouldInterceptRequest(
                                        request: WebResourceRequest
                                    ): WebResourceResponse? {
                                        // This is where you could cache resources yourself,
                                        // but for now, we let the Service Worker handle it.
                                        return super.shouldInterceptRequest(request)
                                    }
                                }
                            )
                        }

                        // Add the JavaScript Interface with a constant name
                        addJavascriptInterface(WebAppInterface(viewModel), WebBridge.INTERFACE_NAME)

                        // Track loading progress
                        webChromeClient = chromeClient
                        setDownloadListener { downloadUrl, userAgent, contentDisposition, mimeType, _ ->
                            permissionLauncher.launch(permissionsToRequest)

                            val fileName = URLUtil.guessFileName(
                                downloadUrl, contentDisposition, mimeType
                            ).cleanFileName()

                            // Function to show snackbar and handle open intent
                            fun showDownloadComplete(file: File) {
                                // 1. Trigger MediaScanner to make file visible in Gallery
                                MediaScannerConnection.scanFile(
                                    context,
                                    arrayOf(file.toString()),
                                    arrayOf(mimeType),
                                    null
                                )

                                // 2. Show Snackbar with "Open" action
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Downloaded: $fileName",
                                        actionLabel = "Open",
                                        withDismissAction = true
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        // 3. Create a secure content URI using FileProvider
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.provider",
                                            file
                                        )

                                        // 4. Create an Intent to view the file
                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(uri, mimeType)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(intent)
                                    }
                                }
                            }

                            // Check if the URL is a data URI (Base64 encoded)
                            if (URLUtil.isDataUrl(downloadUrl)) {
                                try {
                                    // Split the data URI to get the Base64 part
                                    val base64Data =
                                        downloadUrl.substring(downloadUrl.indexOf(",") + 1)
                                    val decodedBytes =
                                        Base64.decode(base64Data, Base64.DEFAULT)

                                    // Get the public Downloads directory
                                    val downloadsDir =
                                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                                    val file = File(downloadsDir, fileName)
                                    FileOutputStream(file).use { outputStream ->
                                        outputStream.write(
                                            decodedBytes
                                        )
                                    }

                                    showDownloadComplete(file)

                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Failed to download file: ${e.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    e.printStackTrace()
                                }

                            } else {
                                try {

                                    // --- Handle regular HTTP/HTTPS URL with DownloadManager ---
                                    val request =
                                        DownloadManager.Request(android.net.Uri.parse(downloadUrl))
                                            .apply {

                                                val cookies = CookieManager.getInstance()
                                                    .getCookie(downloadUrl)
                                                if (cookies != null) {
                                                    addRequestHeader("Cookie", cookies)
                                                }

                                                setMimeType(mimeType)
                                                addRequestHeader("User-Agent", userAgent)
                                                setDescription("Downloading file...")
                                                setTitle(fileName)
                                                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                                setDestinationInExternalPublicDir(
                                                    Environment.DIRECTORY_DOWNLOADS,
                                                    fileName
                                                )
                                            }

                                    val downloadManager =
                                        context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                    downloadManager.enqueue(request)

                                    Toast.makeText(
                                        context,
                                        "Starting download for $fileName...",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                        }

                        // Track URL changes and back stack
                        webViewClient = mWebViewClient

                        loadUrl(url)
                        webView = this // Assign the created WebView to our state holder
                    }
                },
                update = {
                    // This block is called when the composable is recomposed.
                    // You can use it to update the WebView, e.g., if the URL changes.
                    it.loadUrl(url)
                }
            )
        }
    }
}
