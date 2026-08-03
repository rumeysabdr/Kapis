package com.rumeysa.kapis.domain.repository

import com.rumeysa.kapis.data.model.Venue

interface VenueRepository {
    suspend fun getTrendingVenues(): Result<List<Venue>>
}