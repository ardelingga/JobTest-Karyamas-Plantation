package com.gis.features.auth.domain.usecase

import com.gis.core.network.ApiResponse
import com.gis.features.auth.domain.model.User
import com.gis.features.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(name: String, email: String, password: String): ApiResponse<User> =
        repository.register(name.trim(), email.trim(), password)
}
