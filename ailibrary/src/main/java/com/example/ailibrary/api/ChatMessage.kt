package com.example.ailibrary.api

data class ChatMessage(
    // should content be a single 'Content' or 'List<Content>'?
    val content: MessageContent,
    val role: Role
) {
    enum class Role {
        User, Assistant
    }
    
}
