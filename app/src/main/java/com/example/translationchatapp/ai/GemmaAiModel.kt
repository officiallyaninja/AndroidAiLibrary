package com.example.translationchatapp.ai

import com.example.ailibrary.api.AiInput
import com.example.ailibrary.api.AiResponse
import com.example.ailibrary.api.ChatMessage
import com.example.ailibrary.api.MessageContent
import com.example.ailibrary.model.AiModel
import com.google.mediapipe.tasks.genai.llminference.LlmInference

class GemmaAiModel(
    private val llm: LlmInference
) : AiModel {

    private companion object {
        const val START_OF_TURN = "<start_of_turn>"
        const val END_OF_TURN = "<end_of_turn>"
    }


    override fun generate(input: AiInput): AiResponse {
        val prompt = buildPrompt(input)
        val rawResponse = llm.generateResponse(prompt)
        return AiResponse(MessageContent.Text(rawResponse))
    }

    private fun buildPrompt(input: AiInput): String {
        val (systemPrompt, history) = input
        return buildString {
            appendLine(systemPrompt)
            history.forEach { (content, sender) ->
                append(START_OF_TURN)
                appendLine(senderToLabel(sender))
                append(
                    when (content) {
                        is MessageContent.Text -> content.value
                    }
                )
                appendLine(END_OF_TURN)
            }
        }
    }

    private fun senderToLabel(sender: ChatMessage.Role): String = when (sender) {
        ChatMessage.Role.User -> "user"
        ChatMessage.Role.Assistant -> "model"
    }
}