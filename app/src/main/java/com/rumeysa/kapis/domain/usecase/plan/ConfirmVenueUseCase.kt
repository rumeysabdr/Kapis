package com.rumeysa.kapis.domain.usecase.plan

import com.rumeysa.kapis.domain.repository.EventRepository
import javax.inject.Inject

class ConfirmVenueUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(eventId: String, venueName: String, reasoning: String): Result<Unit> {
        return eventRepository.confirmVenue(eventId, venueName, reasoning)
    }
}