package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.*
import retrofit2.http.*

interface ServiceApiTernak {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    @GET("hewan")
    suspend fun getHewan(
        @Query("search") search: String? = null
    ): ApiResponse<List<DataHewan>>

    @GET("hewan/{id}")
    suspend fun getSatuHewan(
        @Path("id") id: Int
    ): ApiResponse<DataHewan>

    @POST("hewan")
    suspend fun postHewan(
        @Body dataHewan: HewanRequest
    ): ApiResponse<DataHewan>

    @PUT("hewan/{id}")
    suspend fun editSatuHewan(
        @Path("id") id: Int,
        @Body dataHewan: HewanRequest
    ): ApiResponse<DataHewan>

    @DELETE("hewan/{id}")
    suspend fun hapusSatuHewan(
        @Path("id") id: Int
    ): MessageResponse
}