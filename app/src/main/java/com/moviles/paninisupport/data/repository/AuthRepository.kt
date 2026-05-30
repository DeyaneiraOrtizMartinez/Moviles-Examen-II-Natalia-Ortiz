package com.moviles.paninisupport.data.repository

import com.moviles.paninisupport.core.UserMessages

class AuthRepository {
    fun login(email: String, password: String): ApiResult<String> {
        return if (email.isBlank() || password.isBlank()) {
            ApiResult.Error(UserMessages.LOGIN_ERROR)
        } else {
            ApiResult.Success(UserMessages.MOCK_SESSION)
        }
    }
}
