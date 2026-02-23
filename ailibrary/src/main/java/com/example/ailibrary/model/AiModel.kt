package com.example.ailibrary.model

import com.example.ailibrary.api.AiInput
import com.example.ailibrary.api.AiResponse

interface AiModel {
    // TODO: make this async
    fun generate(input: AiInput): AiResponse

}
