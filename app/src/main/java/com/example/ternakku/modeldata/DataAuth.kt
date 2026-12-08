package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val message: String,
    val token: String,
    val user: DataAccount
)

@Serializable
data class DataAccount(
    val id: String,
    val username: String
)