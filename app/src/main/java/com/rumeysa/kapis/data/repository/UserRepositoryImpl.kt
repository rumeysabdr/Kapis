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
}