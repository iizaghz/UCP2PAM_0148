package com.example.ternakku.repositori

import android.content.Context
import com.example.ternakku.apiservice.ServiceApiTernak
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

interface ContainerApp {
    val repositoryDataHewan: RepositoryDataHewan
    val repositoryAuth: RepositoryAuth
    val sessionManager: SessionManager
}

class DefaultContainerApp(
    context: Context
) : ContainerApp {

    private val baseUrl =
        "http://10.0.2.2:3000/api/v1/"

    override val sessionManager =
        SessionManager(context)

    private val logging =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
            redactHeader("Authorization")
        }

    private val klien =
        OkHttpClient.Builder()

            .addInterceptor { chain ->

                val original = chain.request()

                val isLogin =
                    original.url.encodedPath
                        .endsWith("/auth/login")

                val token =
                    sessionManager.getToken()

                val request =
                    if (!isLogin && token != null) {
                        original.newBuilder()
                            .header(
                                "Authorization",
                                "Bearer $token"
                            )
                            .build()
                    } else {
                        original
                    }

                val response =
                    chain.proceed(request)

                if (
                    !isLogin &&
                    (response.code == 401 ||
                            response.code == 403)
                ) {
                    sessionManager.clearSession()
                }

                response
            }

            .addInterceptor(logging)
            .build()

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val retrofit: Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .client(klien)
            .build()

    private val retrofitService:
            ServiceApiTernak by lazy {

        retrofit.create(
            ServiceApiTernak::class.java
        )
    }

    override val repositoryDataHewan:
            RepositoryDataHewan by lazy {

        JaringanRepositoryDataHewan(
            retrofitService
        )
    }

    override val repositoryAuth:
            RepositoryAuth by lazy {

        JaringanRepositoryAuth(
            retrofitService,
            sessionManager
        )
    }
}