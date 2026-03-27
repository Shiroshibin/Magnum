package com.tattoo.studio.domain.usecase

import com.tattoo.studio.data.repository.AuthRepository
import com.tattoo.studio.data.remote.AppError
import javax.inject.Inject

class VerifyCodeUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, code: String, type: String): Result<Boolean> {
        if (email.isBlank()) {
            return Result.failure(AppError.Validation(userMessage = "Email не может быть пустым"))
        }
        if (code.length != 6) {
            return Result.failure(AppError.Validation(userMessage = "Код должен содержать 6 цифр"))
        }

        return authRepository.verifyCode(email, code, type)
    }
}
