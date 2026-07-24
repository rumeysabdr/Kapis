package com.rumeysa.kapis.domain.usecase.user

import com.rumeysa.kapis.data.model.User
import com.rumeysa.kapis.domain.repository.UserRepository
import javax.inject.Inject

class GetUserProfileUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(uid: String): Result<User> {
        if (uid.isBlank()) {
            return Result.failure(Exception("Kullanıcı bulunamadı."))
        }
        return userRepository.getUser(uid)
    }
}