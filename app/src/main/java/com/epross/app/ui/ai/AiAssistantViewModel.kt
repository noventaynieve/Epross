package com.epross.app.ui.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.epross.app.data.LanguageModelSessionStub
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: MessageSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class MessageSender {
    USER, ASSISTANT
}

data class AiAssistantUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            sender = MessageSender.ASSISTANT,
            text = "¡Hola! Soy tu Asistente Agronómico de Epross 🌾🤖\n\n¿En qué puedo ayudarte hoy? Puedes preguntarme sobre control de plagas, dosificación de fertilizantes NPK, planes de riego o diagnóstico de cultivos."
        )
    ),
    val inputText: String = "",
    val isLoading: Boolean = false
)

class AiAssistantViewModel(
    private val lmSession: LanguageModelSessionStub = LanguageModelSessionStub()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiAssistantUiState())
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    fun updateInputText(newText: String) {
        _uiState.value = _uiState.value.copy(inputText = newText)
    }

    fun sendMessage(prompt: String? = null) {
        val query = prompt ?: _uiState.value.inputText
        if (query.isBlank() || _uiState.value.isLoading) return

        Log.d("AiAssistantViewModel", "Enviando mensaje de usuario: '$query'")

        val userMessage = ChatMessage(sender = MessageSender.USER, text = query.trim())
        val currentMessages = _uiState.value.messages + userMessage

        _uiState.value = _uiState.value.copy(
            messages = currentMessages,
            inputText = "",
            isLoading = true
        )

        val assistantMessageId = UUID.randomUUID().toString()
        val placeholderMessage = ChatMessage(
            id = assistantMessageId,
            sender = MessageSender.ASSISTANT,
            text = "..."
        )
        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + placeholderMessage
        )

        viewModelScope.launch {
            lmSession.generateResponse(query).collect { partialResponse ->
                _uiState.value = _uiState.value.copy(
                    messages = _uiState.value.messages.map { msg ->
                        if (msg.id == assistantMessageId) {
                            msg.copy(text = partialResponse)
                        } else {
                            msg
                        }
                    }
                )
            }
            Log.d("AiAssistantViewModel", "Respuesta final de la IA completada.")
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }
}
