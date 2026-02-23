package com.example.translationchatapp

// TODO?: Make this an interface?
enum class MessageSender {
    User, Llm
}

data class ChatMessage(
    val content: String,
    val sender: MessageSender
) {
}

class Conversation(systemPrompt: String, senderToLabel: (MessageSender) -> String) {
    var history = mutableListOf<ChatMessage>()

    fun addChatMessage(content: String, sender: MessageSender) {
        history.add(ChatMessage(content, sender))
    }

    fun addUserMessage(content: String) {
        addChatMessage(content, MessageSender.User)
    }

    fun addLLMMessage(content: String) {
        addChatMessage(content, MessageSender.Llm)
    }
}

interface PromptRenderer {
    /**
     * render conversation into a prompt
     * @param conversation The conversation to render into a prompt
     */
    fun render(conversation: Conversation): String
}

class GemmaPromptRenderer(
    var systemPrompt: String,
    var senderToLabel: (MessageSender) -> String
) : PromptRenderer {
    companion object {
        const val START_OF_TURN = "<start_of_turn>"
        const val END_OF_TURN = "<end_of_turn>"
    }

    override fun render(conversation: Conversation): String {
        val sb = StringBuilder()
        sb.apply {
            appendLine(systemPrompt)
            conversation.history.forEach { (content, sender) ->
                append(START_OF_TURN)
                appendLine(senderToLabel(sender))
                append(content)
                appendLine(END_OF_TURN)
            }
        }

        return sb.toString()
    }


}