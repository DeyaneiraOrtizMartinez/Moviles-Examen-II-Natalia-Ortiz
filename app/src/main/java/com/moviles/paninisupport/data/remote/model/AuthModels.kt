package com.moviles.paninisupport.data.remote.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val userName: String,
    val role: String
)
