package com.rumeysa.kapis.domain.usecase.auth

import com.rumeysa.kapis.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<Unit> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(Exception("E-posta ve şifre boş olamaz."))
        }

        val result = authRepository.signIn(email, password)

        return result.fold(
            onSuccess = { Result.success(Unit) },
            onFailure = { exception -> Result.failure(Exception(mapFirebaseError(exception.message))) }
        )
    }

    private fun mapFirebaseError(rawError: String?): String {
        val error = rawError ?: ""
        return when {
            error.contains("no user record", ignoreCase = true) -> "Bu e-posta ile kayıtlı bir kullanıcı bulunamadı."
            error.contains("password is invalid", ignoreCase = true) -> "Şifre hatalı. Lütfen tekrar deneyin."
            error.contains("badly formatted", ignoreCase = true) -> "Geçerli bir e-posta adresi girin."
            error.contains("network error", ignoreCase = true) -> "İnternet bağlantınızı kontrol edin."
            error.contains("too many requests", ignoreCase = true) -> "Çok fazla deneme yapıldı. Lütfen biraz sonra tekrar deneyin."
            else -> "Giriş yapılamadı: $error"
        }
    }
}