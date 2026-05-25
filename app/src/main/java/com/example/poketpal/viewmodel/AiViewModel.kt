package com.example.poketpal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketpal.ai.chatbot.ChatMessage
import com.example.poketpal.data.repository.AiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class AiUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(UUID.randomUUID().toString(), "Hi! I'm PoketBot. Ask me anything about your money! 💰", true)
    ),
    val isTyping: Boolean = false,
    val suggestedReplies: List<String> = listOf("How can I save?", "Show my goals", "Is this a good buy?")
)

@HiltViewModel
class AiViewModel @Inject constructor(
    private val aiRepository: AiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiUiState())
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        val userMessage = ChatMessage(UUID.randomUUID().toString(), text, false)
        _uiState.update { it.copy(
            messages = it.messages + userMessage,
            isTyping = true
        )}

        viewModelScope.launch {
            val responseText = aiRepository.getChatResponse(text, _uiState.value.messages.dropLast(1))
            val botMessage = ChatMessage(UUID.randomUUID().toString(), responseText, true)
            
            _uiState.update { it.copy(
                messages = it.messages + botMessage,
                isTyping = false
            )}
        }
    }
}
