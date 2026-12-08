package com.example.ternakku.data.api

import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanListResponse
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // Endpoint Auth
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    // Endpoint CRUD Hewan
    @GET("api/v1/hewan")
    suspend fun getAllHewan(): Response<HewanListResponse>

    @POST("api/v1/hewan")
    suspend fun createHewan(@Body hewan: Hewan): Response<Hewan>

    @PUT("api/v1/hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body hewan: Hewan): Response<Hewan>

    @DELETE("api/v1/hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<Unit>

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<LoginResponse>
}