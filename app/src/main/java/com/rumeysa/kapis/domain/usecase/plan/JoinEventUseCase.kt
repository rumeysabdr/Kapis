package com.rumeysa.kapis.domain.usecase.plan

import com.rumeysa.kapis.core.components.AvailabilityKey
import com.rumeysa.kapis.data.model.AvailabilitySlot
import com.rumeysa.kapis.data.model.PreferenceResponse
import com.rumeysa.kapis.domain.repository.EventRepository
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class JoinEventUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(
        eventId: String,
        userId: String,
        aiPreference: String,
        selectedSlots: Set<AvailabilityKey>
    ): Result<Unit> {

        if (selectedSlots.isEmpty()) {
            return Result.failure(Exception("En az bir müsaitlik seçmelisin."))
        }

        val participantResult = eventRepository.addParticipant(eventId, userId)
        participantResult.getOrElse { return Result.failure(it) }

        val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
        val slots = selectedSlots.map { key ->
            AvailabilitySlot(
                eventId = eventId,
                userId = userId,
                date = key.date.format(dateFormatter),
                timeSlot = key.timeSlot.name
            )
        }
        val slotsResult = eventRepository.saveAvailabilitySlots(slots)
        slotsResult.getOrElse { return Result.failure(it) }

        val preferenceResult = eventRepository.savePreferenceResponse(
            PreferenceResponse(eventId = eventId, userId = userId, aiSummary = aiPreference)
        )
        preferenceResult.getOrElse { return Result.failure(it) }

        return Result.success(Unit)
    }
}