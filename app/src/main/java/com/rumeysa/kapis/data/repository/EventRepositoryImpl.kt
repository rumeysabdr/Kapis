package com.rumeysa.kapis.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.rumeysa.kapis.data.model.Event
import com.rumeysa.kapis.domain.repository.EventRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class EventRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : EventRepository {

    override suspend fun getMyEvents(userId: String): Result<List<Event>> {
        return try {
            val snapshot = firestore.collection("events")
                .whereArrayContains("participantIds", userId)
                .get()
                .await()

            val events = snapshot.toObjects(Event::class.java)
            Result.success(events)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}