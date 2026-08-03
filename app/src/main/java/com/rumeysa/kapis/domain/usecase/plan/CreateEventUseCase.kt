package com.rumeysa.kapis.domain.usecase.plan

import com.rumeysa.kapis.data.model.AvailabilitySlot
import com.rumeysa.kapis.data.model.Event
import com.rumeysa.kapis.data.model.EventStatus
import com.rumeysa.kapis.data.model.PreferenceResponse
import com.rumeysa.kapis.domain.repository.EventRepository
import javax.inject.Inject

class CreateEventUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(
        title: String,
        organizerId: String,
        organizerName: String,
        aiPreferenceMessage: String,
        participantLimit: Int,
        selectedDates: List<Pair<String, String>>
    ): Result<String> {

        if (title.isBlank()) {
            return Result.failure(Exception("Etkinlik adı boş olamaz."))
        }

        if (selectedDates.isEmpty()) {
            return Result.failure(Exception("En az bir müsaitlik seçmelisin."))
        }

        val event = Event(
            title = title,
            organizerId = organizerId,
            organizerName = organizerName,
            participantIds = listOf(organizerId),
            participantCount = 1,
            participantLimit = participantLimit,
            aiPreferenceMessage = aiPreferenceMessage,
            status = EventStatus.WAITING.name
        )

        val createResult = eventRepository.createEvent(event)

        val eventId = createResult.getOrElse { exception ->
            return Result.failure(exception)
        }

        eventRepository.savePreferenceResponse(
            PreferenceResponse(
                eventId = eventId,
                userId = organizerId,
                aiSummary = aiPreferenceMessage
            )
        )

        val slots = selectedDates.map { (date, timeSlot) ->
            AvailabilitySlot(
                eventId = eventId,
                userId = organizerId,
                date = date,
                timeSlot = timeSlot
            )
        }

        val slotsResult = eventRepository.saveAvailabilitySlots(slots)

        return slotsResult.fold(
            onSuccess = { Result.success(eventId) },
            onFailure = { exception -> Result.failure(exception) }
        )
    }
}