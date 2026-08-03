package com.rumeysa.kapis.domain.usecase.plan

import com.rumeysa.kapis.data.model.Event
import com.rumeysa.kapis.data.model.EventParticipant
import com.rumeysa.kapis.domain.repository.EventRepository
import com.rumeysa.kapis.domain.repository.UserRepository
import javax.inject.Inject

data class EventDetail(
    val event: Event,
    val participants: List<EventParticipant>
)

class GetEventDetailUseCase @Inject constructor(
    private val eventRepository: EventRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(eventId: String): Result<EventDetail> {
        val eventResult = eventRepository.getEventById(eventId)
        val event = eventResult.getOrElse { return Result.failure(it) }

        val usersResult = userRepository.getUsers(event.participantIds)
        val users = usersResult.getOrElse { return Result.failure(it) }

        val participants = event.participantIds.map { participantId ->
            val user = users.find { it.uid == participantId }
            EventParticipant(
                userId = participantId,
                name = user?.name ?: "Bilinmeyen",
                hasResponded = true  // MVP: şimdilik organizatör her zaman "hazır", davetli akışı kurulunca gerçek kontrol eklenecek
            )
        }

        return Result.success(EventDetail(event = event, participants = participants))
    }
}