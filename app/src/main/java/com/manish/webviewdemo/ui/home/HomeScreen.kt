package com.manish.webviewdemo.ui.home

import android.content.Context
import android.widget.Toast
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.google.accompanist.flowlayout.FlowRow
import com.manish.webviewdemo.R
import com.manish.webviewdemo.model.UrlHistoryItem

@Composable
fun HomeScreen(
    onNavigateToWeb: (url: String) -> Unit,
    viewModel: HomeViewModel
) {
    // Observe the UI state from the ViewModel
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    val defaultTestLinks = remember {
        listOf(
            "File Picker" to "https://blueimp.github.io/jQuery-File-Upload/",
            "File Picker/Download" to "https://gofile.io",
//            "Service Worker PWA (GAME)" to "https://proxx.app/",
            "Push Demo" to "https://simple-push-demo.vercel.app/",
            "Camera" to "https://webcamtests.com/",
            "Camera 2" to "https://webrtc.github.io/samples/src/content/getusermedia/gum/",
            "QR Scan" to "https://nimiq.github.io/qr-scanner/demo/"
            )
    }

    val TWA_HOST = "simple-push-demo.vercel.app" // The host to open in a TWA

    val context = LocalContext.current

    fun launchTwa(twaUrl: String) {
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

    // A function to trigger navigation if the URL is valid
    val submitUrl = {
        focusManager.clearFocus() // Hide keyboard
        if (uiState.isUrlValid) {
            viewModel.onUrlSubmitted()
            if (uiState.urlInput.contains(TWA_HOST)) {
                launchTwa(twaUrl = uiState.urlInput)
            } else {
                onNavigateToWeb(uiState.urlInput)
            }
        }
    }

    Scaffold { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 16.dp), // Only pad top and sides
                    horizontalAlignment = Alignment.CenterHorizontally
                )
                {
                    Text(
                        text = "Web Browser",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // URL Input Field
                    OutlinedTextField(
                        value = uiState.urlInput,
                        onValueChange = viewModel::onUrlInputChange,
                        label = { Text("Enter a URL") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = !uiState.isUrlValid, // Show error state if URL is invalid
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Go // Show a "Go" button on the keyboard
                        ),
                        keyboardActions = KeyboardActions(
                            onGo = { submitUrl() } // Submit on keyboard action
                        ),
                        trailingIcon = {
                            // Show the icon only if the text field is not empty
                            if (uiState.urlInput.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onClearUrlInput() }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear text"
                                    )
                                }
                            }
                        }
                    )

                    // Show a helper/error message below the text field
                    if (!uiState.isUrlValid && uiState.urlInput.isNotEmpty()) {
                        Text(
                            text = "Please enter a valid URL (e.g., https://www.google.com)",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Navigation Button
                    Button(
                        onClick = submitUrl,
                        enabled = uiState.isUrlValid, // Disable button if URL is invalid
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Go to Website")
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 24.dp)
                ) {
                    Text(
                        text = "Quick Test Links",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        // Set the spacing between items horizontally and vertically
                        mainAxisSpacing = 8.dp,
                        crossAxisSpacing = 8.dp
                    ) {
                        defaultTestLinks.forEach { (name, url) ->
                            OutlinedButton(
                                onClick = {
                                    // Set the text field and submit immediately
                                    viewModel.onUrlInputChange(url)
                                    // Manually call submit logic
                                    focusManager.clearFocus()
                                    viewModel.onUrlSubmitted()

                                    if (url.contains(TWA_HOST)) {
                                        launchTwa(twaUrl = url)
                                    } else {
                                        onNavigateToWeb(url)
                                    }
                                }
                            ) {
                                // FIX: Ensure text does not wrap
                                Text(
                                    text = name,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.urlHistory.isNotEmpty()) {
                item {
                    Column {
                        Text(
                            text = "Recent URLs",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider()
                    }
                }

                // Use items for the list part, with a key for performance
                items(uiState.urlHistory, key = { it.url }) { item ->
                    UrlHistoryRow(
                        item = item,
                        onClick = {
                            viewModel.onUrlInputChange(item.url)
                            focusManager.clearFocus()
                            viewModel.onUrlSubmitted()
                            onNavigateToWeb(item.url)
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun UrlHistoryRow(item: UrlHistoryItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.url,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Used: ${item.useCount} times | Last: ${item.lastUsedDate}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}