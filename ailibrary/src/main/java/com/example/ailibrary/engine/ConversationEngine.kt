package com.example.ailibrary.engine

import com.example.ailibrary.api.AiInput
import com.example.ailibrary.api.AiPromptSender
import com.example.ailibrary.api.AiResponse
import com.example.ailibrary.api.AiResponseListener
import com.example.ailibrary.model.AiModel

class ConversationEngine(private val aiModel: AiModel) : AiPromptSender, AiResponseListener {

    private var responseListener: ((AiResponse) -> Unit)? = null

    override fun send(prompt: AiInput) {
        val response = aiModel.generate(prompt)
        responseListener?.invoke(response)
    }

    override fun onResponse(callback: (AiResponse) -> Unit) {
        responseListener = callback
    }

}