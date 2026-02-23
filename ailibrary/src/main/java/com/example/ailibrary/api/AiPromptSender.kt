package com.example.ailibrary.api

interface AiPromptSender {
    fun send(prompt: ChatMessage)
}