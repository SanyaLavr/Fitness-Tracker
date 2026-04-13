package com.example.mindmuscle.data.repository

import com.example.mindmuscle.data.local.SessionManager
import com.example.mindmuscle.data.local.dao.ChatDao
import com.example.mindmuscle.data.local.dao.UserDao
import com.example.mindmuscle.data.local.entities.ChatMessageEntity
import com.example.mindmuscle.data.remote.ChatMessageDto
import com.example.mindmuscle.data.remote.ChatRequestDto
import com.example.mindmuscle.data.remote.GenerateRequestDto
import com.example.mindmuscle.data.remote.RetrofitClient
import com.example.mindmuscle.data.remote.UserContextDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import retrofit2.HttpException
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiCoachRepository @Inject constructor(
    private val chatDao: ChatDao,
    private val sessionManager: SessionManager,
    private val userDao: UserDao
) {
    private val api = RetrofitClient.apiService

    fun getChatMessages(): Flow<List<ChatMessageEntity>> {
        val userId = sessionManager.getCurrentUserId() ?: return emptyFlow()
        return chatDao.getMessagesForUser(userId)
    }

    suspend fun sendMessage(userMessage: String): Result<String> {
        val userId = sessionManager.getCurrentUserId()
            ?: return Result.failure(Exception("Не авторизован"))

        val now = System.currentTimeMillis()
        val sessionId = "default"

        chatDao.insertMessage(
            ChatMessageEntity(
                messageId = UUID.randomUUID().toString(),
                userId = userId,
                role = "user",
                content = userMessage,
                timestamp = now,
                sessionId = sessionId
            )
        )

        val recentDesc = chatDao.getRecentMessages(userId) // DESC
        val recentChrono = recentDesc.asReversed() // ASC
        val history = recentChrono
            .takeLast(10)
            .map { ChatMessageDto(role = it.role, content = it.content) }

        val profile = userDao.getUserById(userId)
        val context = profile?.let {
            UserContextDto(
                name = it.name,
                age = it.age,
                weightKg = it.weightKg,
                heightCm = it.heightCm,
                goal = it.goal,
                gender = it.gender
            )
        }

        return try {
            val response = api.chat(
                ChatRequestDto(
                    userId = userId,
                    message = userMessage,
                    history = history,
                    userContext = context
                )
            )
            if (response.success) {
                chatDao.insertMessage(
                    ChatMessageEntity(
                        messageId = UUID.randomUUID().toString(),
                        userId = userId,
                        role = "model",
                        content = response.content,
                        timestamp = System.currentTimeMillis(),
                        sessionId = sessionId
                    )
                )
                Result.success(response.content)
            } else {
                Result.failure(Exception(response.error ?: "Ошибка сервера"))
            }
        } catch (e: HttpException) {
            Result.failure(Exception("Ошибка сервера: HTTP ${e.code()}"))
        } catch (e: IOException) {
            Result.failure(Exception("Нет соединения с сервером"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Ошибка запроса"))
        }
    }

    suspend fun generateWorkout(): Result<String> {
        val userId = sessionManager.getCurrentUserId()
            ?: return Result.failure(Exception("Не авторизован"))
        val profile = userDao.getUserById(userId)
            ?: return Result.failure(Exception("Заполните профиль"))
        val context = UserContextDto(
            name = profile.name,
            age = profile.age,
            weightKg = profile.weightKg,
            heightCm = profile.heightCm,
            goal = profile.goal,
            gender = profile.gender
        )
        return try {
            val response = api.generateWorkout(
                GenerateRequestDto(userId = userId, type = "workout", userContext = context)
            )
            if (response.success) Result.success(response.content)
            else Result.failure(Exception(response.error ?: "Ошибка"))
        } catch (e: HttpException) {
            Result.failure(Exception("Ошибка сервера: HTTP ${e.code()}"))
        } catch (e: IOException) {
            Result.failure(Exception("Нет соединения с сервером"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Ошибка запроса"))
        }
    }

    suspend fun generateNutrition(): Result<String> {
        val userId = sessionManager.getCurrentUserId()
            ?: return Result.failure(Exception("Не авторизован"))
        val profile = userDao.getUserById(userId)
            ?: return Result.failure(Exception("Заполните профиль"))
        val context = UserContextDto(
            name = profile.name,
            age = profile.age,
            weightKg = profile.weightKg,
            heightCm = profile.heightCm,
            goal = profile.goal,
            gender = profile.gender
        )
        return try {
            val response = api.generateNutrition(
                GenerateRequestDto(userId = userId, type = "nutrition", userContext = context)
            )
            if (response.success) Result.success(response.content)
            else Result.failure(Exception(response.error ?: "Ошибка"))
        } catch (e: HttpException) {
            Result.failure(Exception("Ошибка сервера: HTTP ${e.code()}"))
        } catch (e: IOException) {
            Result.failure(Exception("Нет соединения с сервером"))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Ошибка запроса"))
        }
    }

    suspend fun clearHistory() {
        val userId = sessionManager.getCurrentUserId() ?: return
        chatDao.clearHistory(userId)
    }
}

