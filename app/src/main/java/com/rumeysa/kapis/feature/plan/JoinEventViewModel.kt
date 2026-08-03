package com.rumeysa.kapis.feature.plan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.rumeysa.kapis.core.components.AvailabilityKey
import com.rumeysa.kapis.domain.repository.EventRepository
import com.rumeysa.kapis.domain.usecase.plan.JoinEventUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JoinEventViewModel @Inject constructor(
    private val joinEventUseCase: JoinEventUseCase,
    private val eventRepository: EventRepository,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var joinedSuccessfully by mutableStateOf(false)
        private set

    var eventTitle by mutableStateOf("")
        private set

    var organizerName by mutableStateOf("")
        private set

    fun loadEventInfo(eventId: String) {
        viewModelScope.launch {
            val result = eventRepository.getEventById(eventId)
            result.onSuccess { event ->
                eventTitle = event.title
                organizerName = event.organizerName
            }
        }
    }

    fun joinEvent(eventId: String, aiPreference: String, selectedSlots: Set<AvailabilityKey>) {
        val userId = firebaseAuth.currentUser?.uid
        if (userId == null) {
            errorMessage = "Oturum bulunamadı, lütfen tekrar giriş yapın."
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            val result = joinEventUseCase(eventId, userId, aiPreference, selectedSlots)

            isLoading = false

            result.onSuccess {
                joinedSuccessfully = true
            }.onFailure { exception ->
                errorMessage = exception.message ?: "Katılım başarısız."
            }
        }
    }

    fun clearError() {
        errorMessage = null
    }
}