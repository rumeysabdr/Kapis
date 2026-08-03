package com.rumeysa.kapis.domain.usecase.home

import com.rumeysa.kapis.data.model.Venue
import com.rumeysa.kapis.domain.repository.VenueRepository
import javax.inject.Inject

class GetTrendingVenuesUseCase @Inject constructor(
    private val venueRepository: VenueRepository
) {
    suspend operator fun invoke(): Result<List<Venue>> {
        return venueRepository.getTrendingVenues()
    }
}