package com.example.poketpal.ai.chatbot

data class ChatMessage(
    val id: String = "",
    val text: String = "",
    val isBot: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)
