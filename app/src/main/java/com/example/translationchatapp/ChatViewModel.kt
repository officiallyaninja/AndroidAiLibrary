package com.example.translationchatapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ailibrary.api.ChatMessage
import com.example.ailibrary.api.MessageContent
import com.example.translationchatapp.data.ChatRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ChatViewModel(application: Application, private val repository: ChatRepository) :
    AndroidViewModel(application) {
    val uiChatMessages = repository.chatHistory().map {
        history -> history.map { (content, role) ->
            val text = when (content) {
                is MessageContent.Text -> content.value
            }
        val sender = when (role) {
            ChatMessage.Role.User -> UiChatMessage.Sender.User
            ChatMessage.Role.Assistant -> UiChatMessage.Sender.Assistant
        }
        UiChatMessage(text, sender)
    }
    }

    fun sendMessage(text: String) {
        repository.sendUserMessage(MessageContent.Text(text))
    }


}

data class UiChatMessage(
    // should content be a single 'Content' or 'List<Content>'?
    val text: String,
    val sender: Sender
) {
    enum class Sender {
        User, Assistant
    }

}
