package com.rumeysa.kapis.domain.usecase.home

import com.rumeysa.kapis.domain.repository.EventRepository
import javax.inject.Inject

class DeleteEventUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(eventId: String): Result<Unit> {
        return eventRepository.deleteEvent(eventId)
    }
}