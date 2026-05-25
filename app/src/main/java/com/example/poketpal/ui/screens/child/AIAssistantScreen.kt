package com.example.poketpal.ui.screens.child

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.poketpal.ui.theme.IndigoPrimary
import com.example.poketpal.ui.theme.SlateCard

data class ChatMessage(val text: String, val isBot: Boolean)

@Composable
fun AIAssistantScreen() {
    var messageText by remember { mutableStateOf("") }
    val chatMessages = remember { mutableStateListOf(
        ChatMessage("Hi! I'm PoketBot. How can I help you save today?", true),
        ChatMessage("Can I afford the new headphones if I save ₹20 daily?", false),
        ChatMessage("Yes! At that rate, you'll reach your ₹1000 goal in 50 days! 🚀", true)
    )}

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "PoketBot AI",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(chatMessages) { message ->
                ChatBubble(message)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                placeholder = { Text("Ask about saving...") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (messageText.isNotBlank()) {
                        chatMessages.add(ChatMessage(messageText, false))
                        messageText = ""
                        // Simulate bot response
                        chatMessages.add(ChatMessage("Checking your wallet... Give me a second!", true))
                    }
                },
                colors = IconButtonDefaults.iconButtonColors(containerColor = IndigoPrimary)
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (message.isBot) Alignment.CenterStart else Alignment.CenterEnd
    ) {
        Surface(
            color = if (message.isBot) SlateCard else IndigoPrimary,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (message.isBot) 0.dp else 16.dp,
                bottomEnd = if (message.isBot) 16.dp else 0.dp
            )
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(12.dp),
                color = Color.White,
                fontSize = 14.sp
            )
        }
    }
}
