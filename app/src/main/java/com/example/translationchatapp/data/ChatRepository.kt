package com.example.translationchatapp.data

import com.example.ailibrary.api.ChatMessage
import com.example.ailibrary.api.MessageContent
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun chatHistory(): Flow<List<ChatMessage>>
    fun sendUserMessage(message: MessageContent)
    fun clearChat()

}