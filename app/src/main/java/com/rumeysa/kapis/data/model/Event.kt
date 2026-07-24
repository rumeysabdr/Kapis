package com.rumeysa.kapis.data.model

import com.google.firebase.Timestamp

data class Event(
    val id: String = "",
    val title: String = "",
    val organizerId: String = "",
    val organizerName: String = "",
    val participantIds: List<String> = emptyList(),
    val participantCount: Int = 0,
    val eventDateTime: Timestamp = Timestamp.now(),
    val createdAt: Timestamp = Timestamp.now()
)