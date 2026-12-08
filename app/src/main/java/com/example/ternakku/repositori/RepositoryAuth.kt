package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.LoginResponse

interface RepositoryAuth {

    suspend fun login(
        email: String,
        password: String
    ): LoginResponse

    fun logout()
}

class JaringanRepositoryAuth(
    private val serviceApiTernak: ServiceApiTernak,
    private val sessionManager: SessionManager
) : RepositoryAuth {

    override suspend fun login(
        email: String,
        password: String
    ): LoginResponse {

        val response = serviceApiTernak.login(
            LoginRequest(
                email = email,
                password = password
            )
        )

        sessionManager.saveSession(
            response.token,
            response.user.username
        )

        return response
    }

    override fun logout() {
        sessionManager.clearSession()
    }
}