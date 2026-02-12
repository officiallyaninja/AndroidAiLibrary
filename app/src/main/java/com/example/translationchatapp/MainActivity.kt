package com.example.translationchatapp

import android.app.Application
import android.os.Bundle
import android.view.RoundedCorner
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.translationchatapp.ui.theme.TranslationChatAppTheme
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInference.*
import kotlinx.coroutines.launch

const val LLMColor = 0xFF1976D2
const val userColor = 0xFFE0E0E0

enum class MessageSender {
    USER, LLM
}

class ChatMessage(
    text: String,
    val sender: MessageSender
) {
    var text by mutableStateOf(text)
}

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val llm: LlmInference
    var isLoading by mutableStateOf(false)
        private set

    val chatHistory = mutableStateListOf<ChatMessage>()

    init {
        val options = LlmInferenceOptions.builder()
            .setModelPath("/data/local/tmp/llm/gemma3-1b-it-int4.task")
            .setMaxTopK(64)
            .build()

        llm = createFromOptions(application, options)
    }

    fun sendMessage(prompt: String) {
        chatHistory.add(ChatMessage(prompt, MessageSender.USER))
        chatHistory.add(ChatMessage("", MessageSender.LLM))
        isLoading = true;
        llm.generateResponseAsync(prompt) { fragment, done ->
            viewModelScope.launch {
                // TODO: verify this message is LLM message / make it a helper function
                chatHistory.last().text += fragment
                isLoading = !done
            }
        }
    }

}

class MainActivity : ComponentActivity() {
    private val viewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TranslationChatAppTheme {
                Scaffold(bottomBar = {
                    ChatInput {
                        viewModel.sendMessage(it)
                    }
                }) { innerPadding ->
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        items(viewModel.chatHistory) {
                            ChatMessageBubble(it)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatMessageBubble(chatMessage: ChatMessage) {
    val (bubbleColor, textColor) = when (chatMessage.sender) {
        MessageSender.USER -> Pair(Color(userColor), Color.Black)
        MessageSender.LLM -> Pair(Color(LLMColor), Color.White)
    }
    Row(
        modifier = Modifier.fillMaxWidth(), horizontalArrangement = when (chatMessage.sender) {
            MessageSender.USER -> Arrangement.End
            MessageSender.LLM -> Arrangement.Start
        }
    ) {
        Surface(
            color = bubbleColor,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = chatMessage.text,
                color = textColor,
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

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TranslationChatAppTheme {
        Greeting("Android")
    }
}