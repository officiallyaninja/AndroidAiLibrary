package com.example.ailibrary.model

import com.example.ailibrary.api.AiInput
import com.example.ailibrary.api.AiResponse

interface AiModel {
    // TODO: make this async
    /**
     * Generates a user-ready response from structured conversation input.
     * Implementations are responsible for model-specific formatting and cleanup
     */
    fun generate(input: AiInput): AiResponse

}
