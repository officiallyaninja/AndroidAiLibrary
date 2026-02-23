package com.example.ailibrary.api

interface AiResponseListener {
    fun onResponse(callback: (AiResponse) -> Unit)

}