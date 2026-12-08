package com.example.ternakku.uicontroller.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.ErrorResponse
import com.example.ternakku.repositori.RepositoryAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

fun pesanError(error: Exception): String {

    return when (error) {

        is HttpException -> {
            val response = runCatching {
                val body = error.response()
                    ?.errorBody()?.string()

                body?.let {
                    Json {
                        ignoreUnknownKeys = true
                    }.decodeFromString<ErrorResponse>(it)
                }
            }.getOrNull()

            response?.errors
                ?.firstOrNull()?.msg
                ?.takeIf { it.isNotBlank() }
                ?: response?.message
                ?: "Request gagal (${error.code()})"
        }

        is IOException ->
            "Tidak dapat terhubung ke server"

        else ->
            error.message ?: "Terjadi kesalahan"
    }
}

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

class LoginViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun updateEmail(email: String) {
        uiState = uiState.copy(
            email = email,
            error = null
        )
    }

    fun updatePassword(password: String) {
        uiState = uiState.copy(
            password = password,
            error = null
        )
    }

    fun login() {

        if (uiState.isLoading) return

        if (
            uiState.email.isBlank() ||
            uiState.password.isBlank()
        ) {
            uiState = uiState.copy(
                error = "Email dan password wajib diisi"
            )
            return
        }

        viewModelScope.launch {

            uiState = uiState.copy(
                isLoading = true,
                error = null
            )

            try {

                repositoryAuth.login(
                    uiState.email.trim(),
                    uiState.password
                )

                uiState = uiState.copy(
                    isLoading = false,
                    isSuccess = true,
                    password = ""
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                uiState = uiState.copy(
                    isLoading = false,
                    error = pesanError(e)
                )
            }
        }
    }
}