package com.rumeysa.kapis.data.model

data class EventParticipant(
    val userId: String = "",
    val name: String = "",
    val hasResponded: Boolean = false,
    val distanceText: String = ""
)