package com.rumeysa.kapis.data.remote

import retrofit2.http.Body

import retrofit2.http.Header
import retrofit2.http.POST

interface GeminiApiService {

    @POST("https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent")
    suspend fun generateContent(
        @Header("x-goog-api-key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: SystemInstruction? = null
)

data class GeminiContent(
    val role: String,
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

data class GeminiCandidate(
    val content: GeminiContent?
)

data class SystemInstruction(
    val parts: List<GeminiPart>
)

