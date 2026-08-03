package com.rumeysa.kapis.feature.plan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rumeysa.kapis.data.model.ParticipantWithDistance
import com.rumeysa.kapis.data.model.VenueRecommendation
import com.rumeysa.kapis.domain.repository.EventRepository
import com.rumeysa.kapis.domain.usecase.plan.CalculateCommonAvailabilityUseCase
import com.rumeysa.kapis.domain.usecase.plan.ConfirmVenueUseCase
import com.rumeysa.kapis.domain.usecase.plan.GenerateRecommendationUseCase
import com.rumeysa.kapis.domain.usecase.plan.GetParticipantsDistanceUseCase
import com.rumeysa.kapis.domain.usecase.plan.SlotHeatData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AnswersViewModel @Inject constructor(
    private val generateRecommendationUseCase: GenerateRecommendationUseCase,
    private val confirmVenueUseCase: ConfirmVenueUseCase,
    private val getParticipantsDistanceUseCase: GetParticipantsDistanceUseCase,
    private val calculateCommonAvailabilityUseCase: CalculateCommonAvailabilityUseCase,
    private val eventRepository: EventRepository
) : ViewModel() {

    var isLoading by mutableStateOf(true)
        private set

    var recommendations by mutableStateOf<List<VenueRecommendation>>(emptyList())
        private set

    var selectedVenueId by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isConfirmed by mutableStateOf(false)
        private set

    var confirmedVenueName by mutableStateOf("")
        private set

    var confirmedVenueReasoning by mutableStateOf("")
        private set

    var isConfirming by mutableStateOf(false)
        private set

    var participantsWithDistance by mutableStateOf<List<ParticipantWithDistance>>(emptyList())
        private set

    var isLoadingDistances by mutableStateOf(false)
        private set

    var commonAvailabilityText by mutableStateOf<String?>(null)
        private set

    var commonDate by mutableStateOf("")
        private set

    var commonTimeLabel by mutableStateOf("")
        private set

    var availabilityHeatmap by mutableStateOf<List<SlotHeatData>>(emptyList())
        private set

    var totalParticipantsForHeatmap by mutableStateOf(0)
        private set

    fun loadOrGenerate(eventId: String) {
        viewModelScope.launch {
            isLoading = true
            loadCommonAvailability(eventId)

            val eventResult = eventRepository.getEventById(eventId)

            eventResult.onSuccess { event ->
                if (event.status == "CONFIRMED") {
                    isConfirmed = true
                    confirmedVenueName = event.confirmedVenueName
                    confirmedVenueReasoning = event.confirmedVenueReasoning
                    isLoading = false
                    loadDistances(eventId, event.confirmedVenueName)
                } else {
                    generateRecommendation(eventId)
                }
            }
        }
    }

    private fun loadCommonAvailability(eventId: String) {
        viewModelScope.launch {
            val result = calculateCommonAvailabilityUseCase(eventId)
            result.onSuccess { availResult ->
                availabilityHeatmap = availResult.heatmap
                totalParticipantsForHeatmap = availResult.totalParticipants

                val commonSlot = availResult.bestSlot
                if (commonSlot != null) {
                    val timeSlotText = when (commonSlot.timeSlot) {
                        "MORNING" -> "Sabah"
                        "AFTERNOON" -> "Öğle"
                        "EVENING" -> "Akşam"
                        else -> ""
                    }
                    commonDate = commonSlot.date
                    commonTimeLabel = timeSlotText
                    commonAvailabilityText = "${commonSlot.date} - $timeSlotText (${commonSlot.matchCount}/${commonSlot.totalParticipants} kişi uygun)"
                }
            }
        }
    }


    private fun generateRecommendation(eventId: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            val result = generateRecommendationUseCase(eventId)

            isLoading = false

            result.onSuccess { recs ->
                recommendations = recs
            }.onFailure { exception ->
                errorMessage = exception.message ?: "Öneri oluşturulamadı."
            }
        }
    }

    fun selectVenue(venueId: String) {
        selectedVenueId = venueId
    }

    fun confirmSelectedVenue(eventId: String) {
        val selected = recommendations.find { it.id == selectedVenueId } ?: return

        viewModelScope.launch {
            isConfirming = true
            val result = confirmVenueUseCase(eventId, selected.venueName, selected.reasoning)
            isConfirming = false

            result.onSuccess {
                isConfirmed = true
                confirmedVenueName = selected.venueName
                confirmedVenueReasoning = selected.reasoning
                loadDistances(eventId, selected.venueName)
            }
        }
    }

    private fun loadDistances(eventId: String, venueName: String) {
        viewModelScope.launch {
            isLoadingDistances = true
            kotlinx.coroutines.delay(2000)  // 2 saniye bekle, Gemini'ye nefes aldır
            val result = getParticipantsDistanceUseCase(eventId, venueName)
            isLoadingDistances = false

            result.onSuccess { list ->
                participantsWithDistance = list
            }
        }
    }
}