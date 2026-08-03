package com.rumeysa.kapis.domain.repository

interface AuthRepository {

    suspend fun signIn(
        email : String,
        password : String
    ): Result<Unit>
    suspend fun signUp(
        email : String,
        password: String,
        name: String,
        city: String,
        district: String,
    ): Result<Unit>
}