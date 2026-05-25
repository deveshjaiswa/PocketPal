package com.example.poketpal.data.repository

import com.example.poketpal.ai.chatbot.*
import com.example.poketpal.core.constants.ApiConstants
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiRepository @Inject constructor(
    private val geminiService: GeminiService
) {
    suspend fun getChatResponse(userMessage: String, history: List<ChatMessage>): String {
        val contents = mutableListOf<Content>()
        
        // Add a system prompt for child-friendliness and context
        contents.add(Content(parts = listOf(Part(text = "You are PoketBot, a friendly financial assistant for kids. Keep your answers short, fun, and easy to understand. Use emojis!"))))
        
        // Add history
        history.forEach { msg ->
            contents.add(Content(
                parts = listOf(Part(text = msg.text)),
                role = if (msg.isBot) "model" else "user"
            ))
        }
        
        // Add current message
        contents.add(Content(parts = listOf(Part(text = userMessage)), role = "user"))

        return try {
            val response = geminiService.generateContent(
                apiKey = ApiConstants.GEMINI_API_KEY,
                request = GeminiRequest(contents = contents)
            )
            response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "I'm not sure how to answer that right now! 🤖"
        } catch (e: Exception) {
            "Oops! I'm having trouble connecting. Try again later! 🔌"
        }
    }
}
