package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AiChatMessage
import com.example.data.UiState
import com.example.ui.components.HoloCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TerminalSectionHeader
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftWhite
import com.example.viewmodel.AiStreamState

@Composable
fun AiAssistantScreen(
    messagesState: UiState<List<AiChatMessage>>,
    streamState: AiStreamState,
    onSendMessage: (String) -> Unit,
    onDismissError: () -> Unit,
    onClearHistory: () -> Unit,
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = listOf(
        "What services does AK Media Tech offer?",
        "Tell me about Spoken English classes",
        "What AI robotics projects do you have?",
        "How can I contact Khammam desk?",
        "Help me request a quotation",
    )

    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val isGenerating = streamState is AiStreamState.Thinking || streamState is AiStreamState.Streaming

    LaunchedEffect(messages.size, streamState) {
        val total = messages.size + if (isGenerating) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        TerminalSectionHeader(
            code = "AI",
            title = "AK AI Assistant",
            subtitle = "Verified info & guided enquiry help",
            accent = NeonPurple,
            trailing = {
                if (messages.isNotEmpty()) {
                    IconButton(
                        onClick = onClearHistory,
                        modifier = Modifier.testTag("ai_clear_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear conversation",
                            tint = MutedSlate
                        )
                    }
                }
            }
        )

        Spacer(Modifier.height(8.dp))

        // Quick prompt chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(quickPrompts) { prompt ->
                AssistChip(
                    onClick = { onSendMessage(prompt) },
                    label = { Text(prompt, maxLines = 1) },
                    enabled = !isGenerating
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 6.dp)
        ) {
            if (messages.isEmpty() && streamState is AiStreamState.Idle) {
                item {
                    HoloCard(accent = NeonPurple) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = NeonPurple, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(8.dp))
                            StatusBadge(label = "ONLINE", color = NeonCyan)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Ask me anything about AK Media Tech services, labs, courses, student projects, or how to submit an enquiry. I strictly use verified business information and will never invent prices or policies.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == "USER"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (isUser) CyanContainer else ElevatedNavy,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isUser) 16.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 16.dp
                        ),
                        modifier = Modifier.widthIn(max = 320.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isUser) "YOU" else "AK AI ASSISTANT",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUser) NeonCyan else NeonPurple
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftWhite
                            )
                        }
                    }
                }
            }

            when (streamState) {
                is AiStreamState.Thinking -> {
                    item(key = "thinking_bubble") {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = NeonPurple, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Thinking...", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                        }
                    }
                }
                is AiStreamState.Streaming -> {
                    item(key = "streaming_bubble") {
                        Surface(
                            color = ElevatedNavy,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.widthIn(max = 320.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("AK AI ASSISTANT • STREAMING", style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                                Spacer(Modifier.height(4.dp))
                                Text(streamState.partialText, style = MaterialTheme.typography.bodyMedium, color = SoftWhite)
                            }
                        }
                    }
                }
                is AiStreamState.Error -> {
                    item(key = "error_banner") {
                        HoloCard(accent = ErrorCrimson) {
                            Text("AI Request Failed", style = MaterialTheme.typography.titleSmall, color = ErrorCrimson)
                            Spacer(Modifier.height(4.dp))
                            Text(streamState.message, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                            TextButton(onClick = onDismissError) {
                                Text("Dismiss", color = NeonCyan)
                            }
                        }
                    }
                }
                AiStreamState.Idle -> Unit
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Ask about services, courses, labs...") },
                maxLines = 3,
                enabled = !isGenerating,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input")
            )
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = {
                    val text = input.trim()
                    if (text.isNotEmpty()) {
                        onSendMessage(text)
                        input = ""
                    }
                },
                enabled = !isGenerating && input.isNotBlank(),
                modifier = Modifier.testTag("ai_chat_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send message",
                    tint = if (input.isNotBlank() && !isGenerating) NeonCyan else MutedSlate
                )
            }
        }
    }
}
