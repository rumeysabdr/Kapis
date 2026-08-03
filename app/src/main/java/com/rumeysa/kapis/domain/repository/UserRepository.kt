package com.rumeysa.kapis.domain.repository

import com.rumeysa.kapis.data.model.User

interface UserRepository {
    suspend fun getUser(uid: String): Result<User>
    suspend fun getUsers(uids: List<String>): Result<List<User>>

    suspend fun updateUserLocation(uid: String, city: String, district: String): Result<Unit>
}
