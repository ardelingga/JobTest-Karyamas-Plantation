package com.gis.features.auth.domain.usecase

import com.gis.core.network.ApiResponse
import com.gis.features.auth.domain.model.User
import com.gis.features.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): ApiResponse<User> =
        repository.login(email.trim(), password)
}
