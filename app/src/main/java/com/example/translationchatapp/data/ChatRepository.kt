package com.example.translationchatapp.data

import com.example.ailibrary.api.MessageContent
import com.example.translationchatapp.ChatMessage
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun chatHistory(): Flow<List<ChatMessage>>
    fun sendUserMessage(message: MessageContent)
    fun clearChat()

}