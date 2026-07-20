package com.rumeysa.kapis.feature.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rumeysa.kapis.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            val result = authRepository.signIn(email, password)

            isLoading = false

            result.onSuccess {
                onSuccess()
            }.onFailure { exception ->

                val rawError = exception.message ?: ""

                errorMessage = when {
                    rawError.contains("Invalid login credentials") -> "Kullanıcı adı veya şifre hatalı. Lütfen tekrar deneyin."
                    rawError.contains("Email not confirmed") -> "Lütfen e-posta adresinizi onaylayın."
                    rawError.contains("network") || rawError.contains("host") -> "İnternet bağlantınızı kontrol edin."
                    else -> "Giriş yapılamadı. Bilinmeyen bir hata oluştu."
                }

            }
        }
    }

    fun clearError() {
        errorMessage = null
    }

    fun signUp(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            val result = authRepository.signUp(email, password)

            isLoading = false

            result.onSuccess {
                onSuccess()
            }.onFailure { exception ->
                errorMessage = "Kayıt başarısız: ${exception.message}"
            }
        }
    }
}