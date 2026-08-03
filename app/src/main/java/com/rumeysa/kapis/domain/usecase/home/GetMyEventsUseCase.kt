package com.rumeysa.kapis.domain.usecase.home

import com.rumeysa.kapis.data.model.Event
import com.rumeysa.kapis.domain.repository.EventRepository
import javax.inject.Inject

class GetMyEventsUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(userId: String): Result<List<Event>> {
        if (userId.isBlank()) {
            return Result.failure(Exception("Kullanıcı bulunamadı."))
        }
        return eventRepository.getMyEvents(userId)
    }
}