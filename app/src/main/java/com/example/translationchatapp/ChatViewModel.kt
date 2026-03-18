package com.example.translationchatapp

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ailibrary.api.ChatMessage
import com.example.ailibrary.api.MessageContent
import com.example.translationchatapp.data.ChatRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ChatViewModel(private val repository: ChatRepository) :
    ViewModel() {
    val uiChatMessages = repository.chatHistory().map { history ->
        history.map { (content, role) ->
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
        Log.d("Chatapp","send message in viewmodel")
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
