package com.rumeysa.kapis.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.rumeysa.kapis.core.datastore.OnboardingPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val onboardingPreferences: OnboardingPreferences,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    fun decideNextDestination(
        onGoToOnboarding: () -> Unit,
        onGoToLogin: () -> Unit,
        onGoToHome: () -> Unit
    ) {
        viewModelScope.launch {
            val onboardingCompleted = onboardingPreferences.isOnboardingCompleted.first()

            when {
                !onboardingCompleted -> onGoToOnboarding()
                firebaseAuth.currentUser != null -> onGoToHome()
                else -> onGoToLogin()
            }
        }
    }
}