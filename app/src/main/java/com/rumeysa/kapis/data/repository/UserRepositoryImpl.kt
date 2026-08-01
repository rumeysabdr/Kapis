package com.rumeysa.kapis.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.rumeysa.kapis.data.model.User
import com.rumeysa.kapis.domain.repository.UserRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : UserRepository {

    override suspend fun getUser(uid: String): Result<User> {
        return try {
            val snapshot = firestore.collection("users").document(uid).get().await()
            val user = snapshot.toObject(User::class.java) ?: throw Exception("Kullanıcı bulunamadı")
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUsers(uids: List<String>): Result<List<User>> {
        return try {
            if (uids.isEmpty()) return Result.success(emptyList())
            val snapshot = firestore.collection("users")
                .whereIn("uid", uids)
                .get()
                .await()
            val users = snapshot.toObjects(User::class.java)
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateUserLocation(uid: String, city: String, district: String): Result<Unit> {
        return try {
            firestore.collection("users").document(uid)
                .update(mapOf("city" to city, "district" to district))
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}