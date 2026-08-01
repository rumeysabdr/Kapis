package com.rumeysa.kapis.data.repository

import com.rumeysa.kapis.BuildConfig
import com.rumeysa.kapis.data.remote.GeminiApiService
import com.rumeysa.kapis.data.remote.GeminiContent
import com.rumeysa.kapis.data.remote.GeminiPart
import com.rumeysa.kapis.data.remote.GeminiRequest
import com.rumeysa.kapis.domain.repository.ChatMessage
import com.rumeysa.kapis.domain.repository.GeminiRepository
import javax.inject.Inject

class GeminiRepositoryImpl @Inject constructor(
    private val geminiApiService: GeminiApiService
) : GeminiRepository {

    override suspend fun sendMessage(conversationHistory: List<ChatMessage>): Result<String> {
        return try {
            val contents = conversationHistory.map { message ->
                GeminiContent(
                    role = message.role,
                    parts = listOf(GeminiPart(text = message.text))
                )
            }


            val request = GeminiRequest(contents = contents)

            val response = geminiApiService.generateContent(
                apiKey = BuildConfig.GEMINI_API_KEY,
                request = request
            )

            val replyText = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text

            if (replyText != null) {
                Result.success(replyText)
            } else {
                Result.failure(Exception("Gemini'den cevap alınamadı."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}