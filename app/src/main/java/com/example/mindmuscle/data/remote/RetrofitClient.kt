package com.example.mindmuscle.data.remote

import com.example.mindmuscle.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Emulator: 10.0.2.2 maps to host machine localhost
    // Real device: set BuildConfig.AI_BASE_URL to your PC IP, e.g. http://192.168.1.10:8080/
    private val BASE_URL: String = BuildConfig.AI_BASE_URL

    val apiService: AiCoachApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(
                OkHttpClient.Builder()
                    .addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BODY
                        }
                    )
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build()
            )
            .build()
            .create(AiCoachApiService::class.java)
    }
}

