package com.example.ailibrary.engine

import com.example.ailibrary.api.AiInput
import com.example.ailibrary.api.AiPromptSender
import com.example.ailibrary.api.AiResponse
import com.example.ailibrary.api.AiResponseListener
import com.example.ailibrary.api.ChatMessage
import com.example.ailibrary.api.MessageContent
import com.example.ailibrary.model.AiModel

class ConversationEngine(private val aiModel: AiModel, private val systemPrompt: String) :
    AiPromptSender, AiResponseListener {
    private val _history = mutableListOf<ChatMessage>()
    val history: List<ChatMessage>
        get() = _history.toList()


    private var responseListener: ((AiResponse) -> Unit)? = null


    override fun send(prompt: MessageContent) {
        _history.add(ChatMessage(role = ChatMessage.Role.User, content = prompt))
        aiModel.generate(AiInput(systemPrompt, history)).also {
            // TODO: Decide whether this should throw if listener is null
            //       instead of silently ignoring
            responseListener?.invoke(it)
            _history.add(ChatMessage(role = ChatMessage.Role.Assistant, content = it.message))
        }


    }

    override fun onResponse(callback: (AiResponse) -> Unit) {
        responseListener = callback
    }

}