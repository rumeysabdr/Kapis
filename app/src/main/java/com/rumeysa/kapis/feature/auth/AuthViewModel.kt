package com.rumeysa.kapis.feature.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.rumeysa.kapis.domain.usecase.auth.LoginUseCase
import com.rumeysa.kapis.domain.usecase.auth.SignUpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            val result = loginUseCase(email, password)

            isLoading = false

            result.onSuccess {
                onSuccess()
            }.onFailure { exception ->
                errorMessage = exception.message ?: "Giriş yapılamadı."
            }
        }
    }

    fun clearError() {
        errorMessage = null
    }

    fun signUp(
        email: String,
        password: String,
        name: String,
        city: String,
        district: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            val result = signUpUseCase(email, password, name, city, district)

            isLoading = false

            result.onSuccess {
                onSuccess()
            }.onFailure { exception ->
                errorMessage = exception.message ?: "Kayıt başarısız."
            }
        }
    }

    fun sendPasswordReset(email: String, onResult: (String) -> Unit) {
        if (email.isBlank()) {
            onResult("Lütfen e-posta adresinizi girin.")
            return
        }
        firebaseAuth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                onResult("Şifre sıfırlama e-postası gönderildi.")
            }
            .addOnFailureListener {
                onResult("Bir hata oluştu: ${it.message}")
            }
    }
}