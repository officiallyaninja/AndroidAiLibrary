package com.example.translationchatapp

import android.app.Application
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.translationchatapp.ui.theme.TranslationChatAppTheme
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInference.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val llmColor = 0xFF1976D2
const val userColor = 0xFFE0E0E0

enum class MessageBubbleStyle(
    val bubbleColor: Color,
    val textColor: Color,
    val arrangement: Arrangement.Horizontal
) {
    User(
        bubbleColor = Color(userColor),
        textColor = Color.Black,
        arrangement = Arrangement.End

    ),
    Llm(
        bubbleColor = Color(llmColor),
        textColor = Color.White,
        arrangement = Arrangement.Start
    )
}

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val llm: LlmInference
    var isLoading by mutableStateOf(false)
        private set

    private val _conversation = MutableStateFlow(
        Conversation(
            systemPrompt = "You are Gemma, an AI assistant used to translate text into English. If you see any text that is not in english, you will ",
            senderToLabel = {
                when (it) {
                    MessageSender.User -> "User"
                    MessageSender.Llm -> "Model"
                }
            }
        ))
    val conversation = _conversation.asStateFlow()

    init {
        val options = LlmInferenceOptions.builder()
            .setModelPath("/data/local/tmp/llm/gemma3-1b-it-int4.task")
            .setMaxTopK(64)
            .build()

        llm = createFromOptions(application, options)
    }

    fun sendMessage(prompt: String) {
        _conversation.update {
            it.addChatMessage(prompt, MessageSender.User)
            it.addChatMessage("", MessageSender.Llm)
            it
        }
        println("conversation history is ${conversation.value.history}")
        isLoading = true;
        /*llm.generateResponseAsync(prompt) { fragment, done ->
            viewModelScope.launch {
                _conversation.update {
                    val last = it.history.last()
                    // TODO: verify this message is Llm message / make it a helper function
                    it.history[it.history.lastIndex] = last.copy(content = last.content + fragment)
                    isLoading = !done
                    it
                }
            }
        }*/
    }
}

class MainActivity : ComponentActivity() {
    private val viewModel: ChatViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val conversation by viewModel.conversation.collectAsState()
            val messages = conversation.history.toList()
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
fun ChatMessageBubble(chatMessage: ChatMessage) {

    val senderStyle = when (chatMessage.sender) {
        MessageSender.User -> MessageBubbleStyle.User
        MessageSender.Llm -> MessageBubbleStyle.Llm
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
                text = chatMessage.content,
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