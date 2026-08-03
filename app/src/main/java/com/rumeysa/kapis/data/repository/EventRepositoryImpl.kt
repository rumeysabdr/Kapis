package com.rumeysa.kapis.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.rumeysa.kapis.data.model.PreferenceResponse
import com.rumeysa.kapis.data.model.AvailabilitySlot
import com.rumeysa.kapis.data.model.Event
import com.rumeysa.kapis.data.model.EventStatus
import com.rumeysa.kapis.data.model.VenueRecommendation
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

    override suspend fun createEvent(event: Event): Result<String> {
        android.util.Log.d("KAPIS_TEST", "REPO ADIM A: createEvent basladi")
        return try {
            val documentRef = firestore.collection("events").document()
            val eventWithId = event.copy(id = documentRef.id)
            android.util.Log.d("KAPIS_TEST", "REPO ADIM B: set() cagriliyor, eventId=${documentRef.id}")
            documentRef.set(eventWithId).await()
            android.util.Log.d("KAPIS_TEST", "REPO ADIM C: set() bitti")
            Result.success(documentRef.id)
        } catch (e: Exception) {
            android.util.Log.d("KAPIS_TEST", "REPO ADIM HATA: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun saveAvailabilitySlots(slots: List<AvailabilitySlot>): Result<Unit> {
        android.util.Log.d("KAPIS_TEST", "REPO ADIM D: saveAvailabilitySlots basladi, slotSayisi=${slots.size}")
        return try {
            val batch = firestore.batch()
            slots.forEach { slot ->
                val docRef = firestore.collection("availability_slots").document()
                val slotWithId = slot.copy(id = docRef.id)
                batch.set(docRef, slotWithId)
            }
            android.util.Log.d("KAPIS_TEST", "REPO ADIM E: batch.commit() cagriliyor")
            batch.commit().await()
            android.util.Log.d("KAPIS_TEST", "REPO ADIM F: batch.commit() bitti")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.d("KAPIS_TEST", "REPO ADIM HATA2: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun getEventById(eventId: String): Result<Event> {
        return try {
            val snapshot = firestore.collection("events").document(eventId).get().await()
            val event = snapshot.toObject(Event::class.java) ?: throw Exception("Etkinlik bulunamadı")
            Result.success(event)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addParticipant(eventId: String, userId: String): Result<Unit> {
        return try {
            val eventRef = firestore.collection("events").document(eventId)
            eventRef.update(
                "participantIds", com.google.firebase.firestore.FieldValue.arrayUnion(userId),
                "participantCount", com.google.firebase.firestore.FieldValue.increment(1)
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun savePreferenceResponse(response: PreferenceResponse): Result<Unit> {
        return try {
            val docRef = firestore.collection("preference_responses").document()
            val responseWithId = response.copy(id = docRef.id)
            docRef.set(responseWithId).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    override suspend fun getPreferenceResponses(eventId: String): Result<List<PreferenceResponse>> {
        return try {
            val snapshot = firestore.collection("preference_responses")
                .whereEqualTo("eventId", eventId)
                .get()
                .await()
            val responses = snapshot.toObjects(PreferenceResponse::class.java)
            Result.success(responses)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveVenueRecommendation(recommendation: VenueRecommendation): Result<Unit> {
        return try {
            val docRef = firestore.collection("venue_recommendations").document()
            val withId = recommendation.copy(id = docRef.id)
            docRef.set(withId).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateEventStatus(eventId: String, status: String): Result<Unit> {
        return try {
            firestore.collection("events").document(eventId)
                .update("status", status)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteEvent(eventId: String): Result<Unit> {
        return try {
            firestore.collection("events").document(eventId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun confirmVenue(eventId: String, venueName: String, reasoning: String): Result<Unit> {
        return try {
            firestore.collection("events").document(eventId)
                .update(
                    mapOf(
                        "confirmedVenueName" to venueName,
                        "confirmedVenueReasoning" to reasoning,
                        "status" to EventStatus.CONFIRMED.name
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }override suspend fun getAvailabilitySlots(eventId: String): Result<List<AvailabilitySlot>> {
        return try {
            val snapshot = firestore.collection("availability_slots")
                .whereEqualTo("eventId", eventId)
                .get()
                .await()
            val slots = snapshot.toObjects(AvailabilitySlot::class.java)
            Result.success(slots)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


}