package com.rumeysa.kapis.data.di

import com.rumeysa.kapis.domain.repository.AuthRepository
import com.rumeysa.kapis.data.repository.AuthRepositoryImpl
import com.rumeysa.kapis.data.repository.EventRepositoryImpl
import com.rumeysa.kapis.data.repository.GeminiRepositoryImpl
import com.rumeysa.kapis.data.repository.UserRepositoryImpl
import com.rumeysa.kapis.data.repository.VenueRepositoryImpl
import com.rumeysa.kapis.domain.repository.EventRepository
import com.rumeysa.kapis.domain.repository.GeminiRepository
import com.rumeysa.kapis.domain.repository.UserRepository
import com.rumeysa.kapis.domain.repository.VenueRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    abstract fun bindEventRepository(
        eventRepositoryImpl: EventRepositoryImpl
    ): EventRepository

    @Binds
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository

    @Binds
    abstract fun bindVenueRepository(
        venueRepositoryImpl: VenueRepositoryImpl
    ): VenueRepository

    @Binds
    abstract fun bindGeminiRepository(
        geminiRepositoryImpl: GeminiRepositoryImpl
    ): GeminiRepository

}