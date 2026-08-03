package com.rumeysa.kapis.domain.usecase.auth

import com.rumeysa.kapis.domain.repository.AuthRepository
import javax.inject.Inject

class SignUpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        name: String,
        city: String,
        district: String
    ): Result<Unit> {

        if (name.isBlank()) {
            return Result.failure(Exception("Ad Soyad boş olamaz."))
        }

        if (password.length < 6) {
            return Result.failure(Exception("Şifre en az 6 karakter olmalı."))
        }

        if (city.isBlank() || district.isBlank()) {
            return Result.failure(Exception("İl ve ilçe seçilmelidir."))
        }

        val result = authRepository.signUp(email, password, name, city, district)

        return result.fold(
            onSuccess = { Result.success(Unit) },
            onFailure = { exception -> Result.failure(Exception(mapFirebaseError(exception.message))) }
        )
    }

    private fun mapFirebaseError(rawError: String?): String {
        val error = rawError ?: ""
        return when {
            error.contains("email address is already in use", ignoreCase = true) -> "Bu e-posta zaten kayıtlı."
            error.contains("badly formatted", ignoreCase = true) -> "Geçerli bir e-posta adresi girin."
            error.contains("network error", ignoreCase = true) -> "İnternet bağlantınızı kontrol edin."
            error.contains("weak password", ignoreCase = true) -> "Şifre en az 6 karakter olmalı."
            else -> "Kayıt başarısız: $error"
        }
    }
}