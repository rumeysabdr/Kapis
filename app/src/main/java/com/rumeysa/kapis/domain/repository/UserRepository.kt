package com.rumeysa.kapis.domain.repository

import com.rumeysa.kapis.data.model.User

interface UserRepository {
    suspend fun getUser(
        uid: String
    ): Result<User>
}