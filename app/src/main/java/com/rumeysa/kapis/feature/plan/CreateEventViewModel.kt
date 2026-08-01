package com.rumeysa.kapis.feature.plan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.rumeysa.kapis.core.components.AvailabilityKey
import com.rumeysa.kapis.domain.repository.ChatMessage
import com.rumeysa.kapis.domain.repository.GeminiRepository
import com.rumeysa.kapis.domain.usecase.plan.CreateEventUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class CreateEventViewModel @Inject constructor(
    private val createEventUseCase: CreateEventUseCase,
    private val geminiRepository: GeminiRepository,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var createdEventId by mutableStateOf<String?>(null)
        private set

    var testAiResponse by mutableStateOf<String?>(null)
        private set

    fun testGemini(message: String) {
        viewModelScope.launch {
            val result = geminiRepository.sendMessage(
                conversationHistory = listOf(ChatMessage(role = "user", text = message))
            )
            result.onSuccess { reply ->
                testAiResponse = reply
            }.onFailure { exception ->
                testAiResponse = "HATA: ${exception.message}"
            }
        }
    }

    fun createEvent(
        title: String,
        aiMessage: String,
        participantLimit: Int,
        isUnlimited: Boolean,
        selectedSlots: Set<AvailabilityKey>
    ) {
        android.util.Log.d("KAPIS_TEST", "ADIM 1: fonksiyon cagrildi")

        val user = firebaseAuth.currentUser
        if (user == null) {
            android.util.Log.d("KAPIS_TEST", "ADIM 2: user NULL")
            errorMessage = "Oturum bulunamadı, lütfen tekrar giriş yapın."
            return
        }
        android.util.Log.d("KAPIS_TEST", "ADIM 2: user OK")

        val organizerName = user.email?.substringBefore("@") ?: "Kullanıcı"

        android.util.Log.d("KAPIS_TEST", "ADIM 3: tarih formatlamaya basliyor")

        val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
        val selectedDates = selectedSlots.map { key ->
            key.date.format(dateFormatter) to key.timeSlot.name
        }

        android.util.Log.d("KAPIS_TEST", "ADIM 4: tarihler hazir, coroutine baslatiliyor")

        viewModelScope.launch {
            android.util.Log.d("KAPIS_TEST", "ADIM 5: coroutine icindeyiz")
            isLoading = true
            errorMessage = null

            val result = createEventUseCase(
                title = title,
                organizerId = user.uid,
                organizerName = organizerName,
                aiPreferenceMessage = aiMessage,
                participantLimit = if (isUnlimited) 0 else participantLimit,
                selectedDates = selectedDates
            )

            android.util.Log.d("KAPIS_TEST", "ADIM 6: useCase bitti, sonuc=$result")

            isLoading = false

            result.onSuccess { eventId ->
                android.util.Log.d("KAPIS_TEST", "ADIM 7: BASARILI eventId=$eventId")
                createdEventId = eventId
            }.onFailure { exception ->
                android.util.Log.d("KAPIS_TEST", "ADIM 7: HATA=${exception.message}")
                errorMessage = exception.message ?: "Etkinlik oluşturulamadı."
            }
        }
    }

    fun clearError() {
        errorMessage = null
    }
}