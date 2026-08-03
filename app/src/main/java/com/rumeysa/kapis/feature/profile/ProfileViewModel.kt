package com.rumeysa.kapis.feature.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.rumeysa.kapis.domain.usecase.user.GetUserProfileUseCase
import com.rumeysa.kapis.domain.usecase.user.UpdateLocationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val updateLocationUseCase: UpdateLocationUseCase,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    var name by mutableStateOf("")
        private set

    var email by mutableStateOf("")
        private set

    var city by mutableStateOf("")
        private set

    var district by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(true)
        private set

    var message by mutableStateOf<String?>(null)
        private set

    var isSavingLocation by mutableStateOf(false)
        private set


    init {
        loadProfile()
    }

    private fun loadProfile() {
        val uid = firebaseAuth.currentUser?.uid ?: return
        viewModelScope.launch {
            isLoading = true
            val result = getUserProfileUseCase(uid)
            isLoading = false

            result.onSuccess { user ->
                name = user.name
                email = user.email
                city = user.city
                district = user.district
            }
        }
    }

    fun saveLocation(newCity: String, newDistrict: String) {
        val uid = firebaseAuth.currentUser?.uid ?: return
        viewModelScope.launch {
            isSavingLocation = true
            val result = updateLocationUseCase(uid, newCity, newDistrict)
            isSavingLocation = false

            result.onSuccess {
                city = newCity
                district = newDistrict
                message = "Konumunuz başarıyla değiştirilmiştir."
            }.onFailure {
                message = it.message ?: "Konum güncellenemedi."
            }
        }
    }

    fun sendPasswordReset() {
        val userEmail = firebaseAuth.currentUser?.email ?: return
        firebaseAuth.sendPasswordResetEmail(userEmail)
            .addOnSuccessListener {
                message = "Şifre sıfırlama e-postası gönderildi."
            }
            .addOnFailureListener {
                message = "Bir hata oluştu: ${it.message}"
            }
    }

    fun clearMessage() {
        message = null
    }

    fun signOut() {
        firebaseAuth.signOut()
    }
}