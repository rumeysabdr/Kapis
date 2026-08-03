package com.rumeysa.kapis.domain.usecase.plan

import com.rumeysa.kapis.domain.repository.EventRepository
import javax.inject.Inject

data class CommonSlot(
    val date: String,
    val timeSlot: String,
    val matchCount: Int,
    val totalParticipants: Int
)

data class SlotHeatData(
    val date: String,
    val timeSlot: String,
    val count: Int
)

data class CommonAvailabilityResult(
    val bestSlot: CommonSlot?,
    val heatmap: List<SlotHeatData>,
    val totalParticipants: Int
)

class CalculateCommonAvailabilityUseCase @Inject constructor(
    private val eventRepository: EventRepository
) {
    suspend operator fun invoke(eventId: String): Result<CommonAvailabilityResult> {

        val eventResult = eventRepository.getEventById(eventId)
        val event = eventResult.getOrElse { return Result.failure(it) }

        val slotsResult = eventRepository.getAvailabilitySlots(eventId)
        val slots = slotsResult.getOrElse { return Result.failure(it) }

        if (slots.isEmpty()) {
            return Result.success(CommonAvailabilityResult(null, emptyList(), event.participantIds.size))
        }

        val grouped = slots.groupBy { "${it.date}_${it.timeSlot}" }

        val heatmap = grouped.map { (_, groupSlots) ->
            SlotHeatData(
                date = groupSlots.first().date,
                timeSlot = groupSlots.first().timeSlot,
                count = groupSlots.size
            )
        }

        val bestEntry = grouped.maxByOrNull { it.value.size }
        val bestSlot = bestEntry?.let {
            val firstSlot = it.value.first()
            CommonSlot(
                date = firstSlot.date,
                timeSlot = firstSlot.timeSlot,
                matchCount = it.value.size,
                totalParticipants = event.participantIds.size
            )
        }

        return Result.success(CommonAvailabilityResult(bestSlot, heatmap, event.participantIds.size))
    }
}