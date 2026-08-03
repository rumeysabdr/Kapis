package com.rumeysa.kapis.core.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rumeysa.kapis.domain.repository.ChatMessage
import com.rumeysa.kapis.domain.repository.GeminiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val geminiRepository: GeminiRepository
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var summary by mutableStateOf<String?>(null)
        private set

    fun submitPreference(text: String) {
        if (text.isBlank() || summary != null) return

        viewModelScope.launch {
            isLoading = true

            val result = geminiRepository.sendMessage(
                listOf(ChatMessage(role = "user", text = text))
            )

            isLoading = false

            result.onSuccess { reply ->
                summary = reply
            }.onFailure {
                summary = text
            }
        }
    }
}