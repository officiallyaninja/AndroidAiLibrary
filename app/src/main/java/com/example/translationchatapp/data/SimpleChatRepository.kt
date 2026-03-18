package com.example.translationchatapp.data

import android.util.Log
import com.example.ailibrary.api.ChatMessage
import com.example.ailibrary.api.MessageContent
import com.example.ailibrary.engine.ConversationEngine
import com.example.ailibrary.model.AiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SimpleChatRepository(val model: AiModel, val systemPrompt: String) : ChatRepository {
    private var conversation = ConversationEngine(
        aiModel = model,
        systemPrompt = systemPrompt
    )
    init {
        attachListener()
    }

    private val _chatHistory = MutableStateFlow<List<ChatMessage>>(emptyList())

    private fun attachListener() {
        conversation.onResponse { response ->
            _chatHistory.update {
                it + ChatMessage(
                    role = ChatMessage.Role.Assistant,
                    content = response.message
                )
            }
        }
    }

    override fun chatHistory(): Flow<List<ChatMessage>> {
        return _chatHistory.asStateFlow()
    }

    override fun sendUserMessage(message: MessageContent) {
        Log.d("Chatapp","Send user message in simple chat repository")
        // Question: is this okay or is there a way to do this
        // without needing to write synchronization code
        val userMsg = ChatMessage(role = ChatMessage.Role.User, content = message)
        _chatHistory.update { it + userMsg }
        conversation.send(message)

    }

    override fun clearChat() {
        conversation = ConversationEngine(model, systemPrompt)
        attachListener()
    }

}