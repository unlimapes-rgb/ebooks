package com.nutrivision.ai.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrivision.ai.domain.model.ChatMessage
import com.nutrivision.ai.domain.repository.ChatRepository
import com.nutrivision.ai.domain.util.AppResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val sending: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repo: ChatRepository
) : ViewModel() {

    val messages: StateFlow<List<ChatMessage>> = repo.observeMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _state = MutableStateFlow(ChatUiState())
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || _state.value.sending) return
        _state.value = ChatUiState(sending = true)
        viewModelScope.launch {
            when (val result = repo.sendMessage(trimmed)) {
                is AppResult.Success -> _state.value = ChatUiState()
                is AppResult.Error -> _state.value = ChatUiState(error = result.message)
                AppResult.Loading -> Unit
            }
        }
    }

    fun clearError() { _state.value = _state.value.copy(error = null) }
}
