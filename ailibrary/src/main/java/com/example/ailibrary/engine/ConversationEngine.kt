package com.example.ailibrary.engine

import com.example.ailibrary.api.AiInput
import com.example.ailibrary.api.AiPromptSender
import com.example.ailibrary.api.AiResponse
import com.example.ailibrary.api.AiResponseListener
import com.example.ailibrary.model.AiModel

class ConversationEngine(private val aiModel: AiModel) : AiPromptSender, AiResponseListener {
    override fun send(prompt: AiInput) {
        TODO("Not yet implemented")
    }

    override fun onResponse(callback: (AiResponse) -> Unit) {
        TODO("Not yet implemented")
    }

}