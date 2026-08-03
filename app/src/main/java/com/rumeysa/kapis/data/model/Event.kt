package com.rumeysa.kapis.data.model

import com.google.firebase.Timestamp

enum class EventStatus {
    WAITING,
    PROCESSING,
    PROPOSED,
    CONFIRMED
}

data class Event(
    val id: String = "",
    val title: String = "",
    val organizerId: String = "",
    val organizerName: String = "",
    val participantIds: List<String> = emptyList(),
    val participantCount: Int = 0,
    val participantLimit: Int = 0,
    val aiPreferenceMessage: String = "",
    val status: String = EventStatus.WAITING.name,
    val confirmedVenueName: String = "",
    val confirmedVenueReasoning: String = "",
    val confirmedDate: String = "",
    val createdAt: com.google.firebase.Timestamp = com.google.firebase.Timestamp.now()
)