package com.example.ternakku.data.api

import com.example.ternakku.utils.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // PENTING: Jika pakai Emulator Android, gunakan 10.0.2.2 bukan localhost
    private const val BASE_URL = "http://127.0.0.1:3000/"

    fun getApiService(tokenManager: TokenManager): ApiService {
        // 1. Buat Logging Interceptor (Untuk melihat request/response di Logcat)
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // 2. Buat Client dengan Interceptor Token
        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor { chain ->
                val builder = chain.request().newBuilder()
                val token = tokenManager.getToken()

                if (token != null) {
                    builder.addHeader("Authorization", "Bearer $token")
                }

                // KUNCI UTAMA: Gunakan chain.proceed(builder.build()) tanpa parameter apapun
                chain.proceed(builder.build())
            }
            .build()

        // 3. Return Retrofit Service
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}