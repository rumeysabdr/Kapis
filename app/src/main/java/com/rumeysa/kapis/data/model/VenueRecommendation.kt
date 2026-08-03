package com.rumeysa.kapis.data.model

data class VenueRecommendation(
    val id: String = "",
    val eventId: String = "",
    val venueName: String = "",
    val reasoning: String = "",
    val compatibilityPercent: Int = 0,
    val category: String = "",
    val isSelected: Boolean = false
)

data class ParticipantWithDistance(
    val userId: String = "",
    val name: String = "",
    val distanceText: String = "",
    val mapsUrl: String = ""
)