package com.example.ailibrary.api
sealed class MessageContent {
    data class Text(val value: String): MessageContent()
    // Extensible to New kinds of data like images/video/audio etc
}
