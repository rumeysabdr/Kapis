package com.rumeysa.kapis.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.rumeysa.kapis.data.model.Venue
import com.rumeysa.kapis.domain.repository.VenueRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class VenueRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : VenueRepository {

    override suspend fun getTrendingVenues(): Result<List<Venue>> {
        return try {
            val snapshot = firestore.collection("venues").get().await()
            val venues = snapshot.toObjects(Venue::class.java)
            Result.success(venues)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}