package com.example.translationchatapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.translationchatapp.data.ChatRepository


class ChatViewModel(application: Application, private val repository: ChatRepository) :
    AndroidViewModel(application) {
}