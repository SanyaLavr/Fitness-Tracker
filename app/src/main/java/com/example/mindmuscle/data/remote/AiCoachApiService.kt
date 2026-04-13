package com.example.mindmuscle.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

interface AiCoachApiService {
    @POST("api/ai/chat")
    suspend fun chat(@Body request: ChatRequestDto): AiResponseDto

    @POST("api/ai/generate/workout")
    suspend fun generateWorkout(@Body request: GenerateRequestDto): AiResponseDto

    @POST("api/ai/generate/nutrition")
    suspend fun generateNutrition(@Body request: GenerateRequestDto): AiResponseDto
}

