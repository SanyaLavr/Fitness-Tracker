package com.mindmuscle.service

import com.mindmuscle.model.ChatMessage
import com.mindmuscle.model.ChatRequest
import com.mindmuscle.model.GenerateRequest
import com.mindmuscle.model.UserContext
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException

@Service
@ConditionalOnProperty(prefix = "cloudflare", name = ["account-id", "api-token"])
class CloudflareWorkersAiService(
    @Value("\${cloudflare.account-id}") private val accountId: String,
    @Value("\${cloudflare.api-token}") private val apiToken: String,
    @Value("\${cloudflare.model}") private val model: String
) {
    private val client = WebClient.create("https://api.cloudflare.com")

    fun chat(request: ChatRequest): String {
        val systemPrompt = buildSystemPrompt(request.userContext)
        val messages = buildMessages(systemPrompt, request.history, request.message)
        return callWorkersAi(messages)
    }

    fun generate(request: GenerateRequest): String {
        val prompt = when (request.type) {
            "workout" -> buildWorkoutPrompt(request.userContext)
            "nutrition" -> buildNutritionPrompt(request.userContext)
            else -> throw IllegalArgumentException("Unknown type")
        }
        val messages = listOf(
            mapOf("role" to "system", "content" to "Ты MindMuscle Coach. Отвечай только по-русски."),
            mapOf("role" to "user", "content" to prompt)
        )
        return callWorkersAi(messages)
    }

    private fun buildSystemPrompt(ctx: UserContext?): String {
        val base = """
            Ты персональный фитнес-тренер и диетолог по имени MindMuscle Coach.
            Отвечай ТОЛЬКО на русском языке.
            Давай конкретные, практичные советы по тренировкам и питанию.
            Будь мотивирующим и поддерживающим.
            Не отвечай на вопросы не связанные с фитнесом, здоровьем и питанием.
            Если вопрос медицинский (травмы, боль, симптомы) — рекомендуй обратиться к врачу.
        """.trimIndent()

        if (ctx == null) return base

        val profile = """
            Данные пользователя:
            - Имя: ${ctx.name ?: "не указано"}
            - Возраст: ${ctx.age ?: "не указан"}
            - Вес: ${ctx.weightKg ?: "не указан"} кг
            - Рост: ${ctx.heightCm ?: "не указан"} см
            - Пол: ${ctx.gender ?: "не указан"}
            - Цель: ${ctx.goal ?: "не указана"}
            Учитывай эти данные в своих советах.
        """.trimIndent()

        return "$base\n\n$profile"
    }

    private fun buildWorkoutPrompt(ctx: UserContext): String = """
        Составь план тренировки на неделю для пользователя:
        - Пол: ${ctx.gender}, Возраст: ${ctx.age}, Вес: ${ctx.weightKg} кг
        - Рост: ${ctx.heightCm} см, Цель: ${ctx.goal}

        Формат ответа:
        День 1 — [название]:
        • Упражнение — подходы × повторения

        Включи 4-5 тренировочных дней, 2 дня отдыха.
        Отвечай только на русском языке.
    """.trimIndent()

    private fun buildNutritionPrompt(ctx: UserContext): String = """
        Составь план питания на день для пользователя:
        - Пол: ${ctx.gender}, Возраст: ${ctx.age}, Вес: ${ctx.weightKg} кг
        - Рост: ${ctx.heightCm} см, Цель: ${ctx.goal}

        Формат ответа:
        Завтрак: [блюдо] — Б: Xг, У: Xг, Ж: Xг, Xккал
        Обед: ...
        Ужин: ...
        Перекус: ...
        Итого: Белки Xг, Углеводы Xг, Жиры Xг, Xккал

        Отвечай только на русском языке.
    """.trimIndent()

    private fun buildMessages(
        systemPrompt: String,
        history: List<ChatMessage>,
        newMessage: String
    ): List<Map<String, String>> {
        val messages = mutableListOf<Map<String, String>>()
        messages.add(mapOf("role" to "system", "content" to systemPrompt))
        history.forEach { msg ->
            val role = when (msg.role) {
                "user" -> "user"
                "model" -> "assistant"
                "assistant" -> "assistant"
                else -> "user"
            }
            messages.add(mapOf("role" to role, "content" to msg.content))
        }
        messages.add(mapOf("role" to "user", "content" to newMessage))
        return messages
    }

    private fun callWorkersAi(messages: List<Map<String, String>>): String {
        if (accountId.isBlank()) return "Ошибка: CF_ACCOUNT_ID не задан"
        if (apiToken.isBlank()) return "Ошибка: CF_API_TOKEN не задан"
        if (model.isBlank()) return "Ошибка: CF_AI_MODEL не задан"

        val body = mapOf(
            "messages" to messages,
            // many Workers AI chat models accept these
            "temperature" to 0.7,
            "max_tokens" to 768
        )

        val path = "/client/v4/accounts/$accountId/ai/run/$model"

        val response = try {
            client.post()
                .uri(path)
                .header(HttpHeaders.AUTHORIZATION, "Bearer $apiToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map::class.java)
                .block()
        } catch (e: WebClientResponseException) {
            val details = e.responseBodyAsString?.trim().orEmpty()
            return "Ошибка Cloudflare AI: HTTP ${e.statusCode.value()}${if (details.isNotBlank()) ". Детали: $details" else ""}"
        }

        // Expected Workers AI shape:
        // { "success": true, "result": { "response": "..." }, ... }
        val result = response?.get("result") as? Map<*, *>
        val text = result?.get("response") as? String
        return text ?: "Ошибка получения ответа"
    }
}

