package com.example.ailibrary

interface AiResponseListener {
    fun onResponse(callback: (AiResponse) -> Unit)

}