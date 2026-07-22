package com.rumeysa.kapis.feature.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rumeysa.kapis.data.repository.AuthRepository
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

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
                    rawError.contains("no user record", ignoreCase = true) -> "Bu e-posta ile kayıtlı bir kullanıcı bulunamadı."
                    rawError.contains("password is invalid", ignoreCase = true) -> "Şifre hatalı. Lütfen tekrar deneyin."
                    rawError.contains("badly formatted", ignoreCase = true) -> "Geçerli bir e-posta adresi girin."
                    rawError.contains("email address is already in use", ignoreCase = true) -> "Bu e-posta zaten kayıtlı."
                    rawError.contains("network error", ignoreCase = true) -> "İnternet bağlantınızı kontrol edin."
                    rawError.contains("too many requests", ignoreCase = true) -> "Çok fazla deneme yapıldı. Lütfen biraz sonra tekrar deneyin."
                    rawError.contains("weak password", ignoreCase = true) -> "Şifre en az 6 karakter olmalı."
                    else -> "Giriş yapılamadı: $rawError"
                }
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
        if (password.length < 6) {
            errorMessage = "Şifre en az 6 karakter olmalı."
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            val result = authRepository.signUp(email, password, name, city, district)

            isLoading = false

            result.onSuccess {
                onSuccess()
            }.onFailure { exception ->
                errorMessage = "Kayıt başarısız: ${exception.message}"
            }
        }

    }
}