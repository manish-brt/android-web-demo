package com.manish.webviewdemo.ui.home

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manish.webviewdemo.data.repo.UrlHistoryRepo
import com.manish.webviewdemo.model.UrlHistoryItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val urlInput: String = "https://www.google.com", // A default valid URL for convenience
    val isUrlValid: Boolean = true,
    val urlHistory: List<UrlHistoryItem> = emptyList() // New state for history
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val historyRepo: UrlHistoryRepo
) : ViewModel() {

    private val _urlInput = MutableStateFlow("https://www.google.com")

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = combine(
        _urlInput,
        historyRepo.allHistoryItems()
    ) { url, history ->
        HomeUiState(
            urlInput = url,
            isUrlValid = isValidUrl(url),
            urlHistory = history
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun onUrlInputChange(newUrl: String) {
        _urlInput.value = newUrl
    }

    fun onClearUrlInput() {
        _urlInput.value = ""
    }

    fun onUrlSubmitted() {
        if (!isValidUrl(uiState.value.urlInput)) return

        val submittedUrl = _urlInput.value
        if (!isValidUrl(submittedUrl)) return

        viewModelScope.launch {
            historyRepo.addOrUpdateHistory(submittedUrl)
        }
    }

    private fun isValidUrl(url: String): Boolean {
        return Patterns.WEB_URL.matcher(url).matches()
    }
}