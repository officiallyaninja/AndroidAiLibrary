package com.example.ailibrary.api

data class ChatMessage(
    // should content be a single 'Content' or 'List<Content>'?
    val content: Content,
    val role: Role
) {
    enum class Role {
        User, Assistant
    }
    
    sealed class Content {
        data class Text(val value: String): Content()
        // Extensible to New kinds of data like images/video/audio etc
    }
}
