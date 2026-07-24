package com.rumeysa.kapis.domain.repository

import com.rumeysa.kapis.data.model.Event

interface EventRepository {
    suspend fun getMyEvents(
        userId: String)
    : Result<List<Event>>
}