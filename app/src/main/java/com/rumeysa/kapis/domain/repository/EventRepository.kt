package com.rumeysa.kapis.domain.repository

import com.rumeysa.kapis.data.model.AvailabilitySlot
import com.rumeysa.kapis.data.model.Event
import com.rumeysa.kapis.data.model.PreferenceResponse
import com.rumeysa.kapis.data.model.VenueRecommendation

interface EventRepository {
    suspend fun getMyEvents(userId: String): Result<List<Event>>
    suspend fun createEvent(event: Event): Result<String>
    suspend fun saveAvailabilitySlots(slots: List<AvailabilitySlot>): Result<Unit>
    suspend fun getEventById(eventId: String): Result<Event>
    suspend fun addParticipant(eventId: String, userId: String): Result<Unit>
    suspend fun savePreferenceResponse(response: PreferenceResponse): Result<Unit>
    suspend fun getPreferenceResponses(eventId: String): Result<List<PreferenceResponse>>
    suspend fun saveVenueRecommendation(recommendation: VenueRecommendation): Result<Unit>
    suspend fun updateEventStatus(eventId: String, status: String): Result<Unit>
    suspend fun deleteEvent(eventId: String): Result<Unit>
    suspend fun confirmVenue(eventId: String, venueName: String, reasoning: String): Result<Unit>
    suspend fun getAvailabilitySlots(eventId: String): Result<List<AvailabilitySlot>>
}