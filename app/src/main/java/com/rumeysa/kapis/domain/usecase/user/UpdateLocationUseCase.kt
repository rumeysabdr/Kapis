package com.rumeysa.kapis.domain.usecase.user

import com.rumeysa.kapis.domain.repository.UserRepository
import javax.inject.Inject

class UpdateLocationUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(uid: String, city: String, district: String): Result<Unit> {
        if (city.isBlank() || district.isBlank()) {
            return Result.failure(Exception("İl ve ilçe seçilmelidir."))
        }
        return userRepository.updateUserLocation(uid, city, district)
    }
}