package com.rumeysa.kapis.domain.repository

data class ChatMessage(val role: String, val text: String)

interface GeminiRepository {
    suspend fun sendMessage(conversationHistory: List<ChatMessage>): Result<String>
}