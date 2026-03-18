package com.example.translationchatapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.translationchatapp.ui.theme.TranslationChatAppTheme

const val llmColor = 0xFF1976D2
const val userColor = 0xFFE0E0E0

enum class MessageBubbleStyle(
    val bubbleColor: Color, val textColor: Color, val arrangement: Arrangement.Horizontal
) {
    User(
        bubbleColor = Color(userColor), textColor = Color.Black, arrangement = Arrangement.End

    ),
    Llm(
        bubbleColor = Color(llmColor), textColor = Color.White, arrangement = Arrangement.Start
    )
}

class MainActivity : ComponentActivity() {
    private val viewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
//            val messages = TODO()
            TranslationChatAppTheme {
                Scaffold(bottomBar = {
                    ChatInput {
                        viewModel.sendMessage(it)
                    }
                }) { innerPadding ->
                    val messages by viewModel.uiChatMessages.collectAsState(initial = emptyList())
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        items(messages) {
                            ChatMessageBubble(it)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatMessageBubble(uiChatMessage: UiChatMessage) {

    val senderStyle = when (uiChatMessage.sender) {

        UiChatMessage.Sender.User -> MessageBubbleStyle.User
        UiChatMessage.Sender.Assistant -> MessageBubbleStyle.Llm
    }

    Row(
        modifier = Modifier.fillMaxWidth(), horizontalArrangement = senderStyle.arrangement

    ) {
        Surface(
            color = senderStyle.bubbleColor,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                // TODO: account for other kinds of messages
                //       or get a better function signature
                text = uiChatMessage.text,
                color = senderStyle.textColor,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
fun ChatInput(
    onSend: (String) -> Unit,
) {
    var text by remember { mutableStateOf("") }
    // TODO: change dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        TextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text("Type Something...") })
        // TODO: change DP
        Spacer(modifier = Modifier.width(8.dp))
        Button(onClick = {
            if (text.isNotBlank()) {
                onSend(text)
                text = ""
            }
        }) { Text("Send") }
    }
}