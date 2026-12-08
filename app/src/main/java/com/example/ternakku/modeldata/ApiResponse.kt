package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T
)

@Serializable
data class MessageResponse(
    val success: Boolean = false,
    val message: String = ""
)

@Serializable
data class ErrorResponse(
    val message: String? = null,
    val errors: List<ValidationError> = emptyList()
)

@Serializable
data class ValidationError(
    val msg: String = ""
)