package com.example.translationchatapp
enum class MessageSender {
    USER, LLM
}

data class ChatMessage(
    val content: String,
    val sender: MessageSender
) {
}

class Conversation() {
    var systemPrompt = ""
    var userLabel = "User"
    var LLMLabel = "Assistant"
    var history = mutableListOf<ChatMessage>()
}