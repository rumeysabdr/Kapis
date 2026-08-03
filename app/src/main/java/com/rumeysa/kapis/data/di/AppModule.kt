package com.rumeysa.kapis.data.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import android.content.Context
import com.rumeysa.kapis.data.remote.GeminiApiService
import com.rumeysa.kapis.data.remote.RetrofitClient
import dagger.hilt.android.qualifiers.ApplicationContext


//provide modulü için bu yani somut olarak bi şey döndüren fonksiyonlar içinn
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context {
        return context
    }

    @Provides
    @Singleton
    fun provideGeminiApiService(): GeminiApiService {
        return RetrofitClient.geminiApiService
    }
}

