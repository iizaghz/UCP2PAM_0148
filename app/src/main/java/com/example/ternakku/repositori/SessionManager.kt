package com.example.ternakku.repositori

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionManager(context: Context) {

    private val preferences =
        context.getSharedPreferences(
            "ternakku_session",
            Context.MODE_PRIVATE
        )

    private val _isLoggedIn = MutableStateFlow(
        getToken() != null
    )

    val isLoggedIn = _isLoggedIn.asStateFlow()

    fun saveSession(
        token: String,
        username: String
    ) {
        preferences.edit()
            .putString("token", token)
            .putString("username", username)
            .apply()

        _isLoggedIn.value = true
    }

    fun getToken(): String? {
        return preferences.getString("token", null)
    }

    fun getUsername(): String {
        return preferences.getString(
            "username",
            ""
        ) ?: ""
    }

    fun clearSession() {
        preferences.edit().clear().apply()
        _isLoggedIn.value = false
    }
}