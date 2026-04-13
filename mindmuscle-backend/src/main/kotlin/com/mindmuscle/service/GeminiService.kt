package com.mindmuscle.service

import com.mindmuscle.model.ChatMessage
import com.mindmuscle.model.ChatRequest
import com.mindmuscle.model.GenerateRequest
import com.mindmuscle.model.UserContext
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import reactor.util.retry.Retry
import java.time.Duration

@Service
@ConditionalOnProperty(prefix = "gemini", name = ["api-key"])
class GeminiService(
    @Value("\${gemini.api-key:}") private val apiKey: String,
    @Value("\${gemini.api-url:}") private val apiUrl: String
) {
    private val client = WebClient.create()

    fun chat(request: ChatRequest): String {
        val systemPrompt = buildSystemPrompt(request.userContext)
        val contents = buildContents(systemPrompt, request.history, request.message)
        return callGemini(contents)
    }

    fun generate(request: GenerateRequest): String {
        val prompt = when (request.type) {
            "workout" -> buildWorkoutPrompt(request.userContext)
            "nutrition" -> buildNutritionPrompt(request.userContext)
            else -> throw IllegalArgumentException("Unknown type")
        }

        val contents = listOf(
            mapOf("role" to "user", "parts" to listOf(mapOf("text" to prompt)))
        )

        return callGemini(contents)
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

    private fun buildContents(
        systemPrompt: String,
        history: List<ChatMessage>,
        newMessage: String
    ): List<Map<String, Any>> {
        val contents = mutableListOf<Map<String, Any>>()
        contents.add(
            mapOf(
                "role" to "user",
                "parts" to listOf(mapOf("text" to systemPrompt))
            )
        )
        contents.add(
            mapOf(
                "role" to "model",
                "parts" to listOf(mapOf("text" to "Понял! Готов помочь."))
            )
        )

        history.forEach { msg ->
            contents.add(
                mapOf(
                    "role" to msg.role,
                    "parts" to listOf(mapOf("text" to msg.content))
                )
            )
        }

        contents.add(
            mapOf(
                "role" to "user",
                "parts" to listOf(mapOf("text" to newMessage))
            )
        )

        return contents
    }

    private fun callGemini(contents: List<Map<String, Any>>): String {
        if (apiKey.isBlank()) return "Ошибка: GEMINI_API_KEY не задан"

        val body = mapOf(
            "contents" to contents,
            "generationConfig" to mapOf(
                "temperature" to 0.7,
                "maxOutputTokens" to 768
            )
        )

        val response = try {
            client.post()
                .uri("$apiUrl?key=$apiKey")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map::class.java)
                .retryWhen(
                    Retry.backoff(3, Duration.ofSeconds(1))
                        .maxBackoff(Duration.ofSeconds(8))
                        .filter { t ->
                            t is WebClientResponseException && t.statusCode.value() == 429
                        }
                )
                .block()
        } catch (e: WebClientResponseException) {
            if (e.statusCode.value() == 429) {
                return "Лимит запросов к Gemini (429). Подождите минуту и попробуйте снова."
            }
            val details = e.responseBodyAsString
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?.let { " Детали: $it" }
                ?: ""
            return "Ошибка Gemini: HTTP ${e.statusCode.value()}.$details"
        }

        val candidates = response?.get("candidates") as? List<*>
        val first = candidates?.firstOrNull() as? Map<*, *>
        val content = first?.get("content") as? Map<*, *>
        val parts = content?.get("parts") as? List<*>
        val part = parts?.firstOrNull() as? Map<*, *>
        return part?.get("text") as? String ?: "Ошибка получения ответа"
    }
}

