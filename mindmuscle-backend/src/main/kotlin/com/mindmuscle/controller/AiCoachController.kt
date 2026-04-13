package com.mindmuscle.controller

import com.mindmuscle.model.AiResponse
import com.mindmuscle.model.ChatRequest
import com.mindmuscle.model.GenerateRequest
import com.mindmuscle.service.CloudflareWorkersAiService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = ["*"])
class AiCoachController(
    private val aiService: CloudflareWorkersAiService
) {

    @PostMapping("/chat")
    fun chat(@Valid @RequestBody request: ChatRequest): ResponseEntity<AiResponse> {
        return try {
            val content = aiService.chat(request)
            ResponseEntity.ok(AiResponse(content = content, success = true))
        } catch (e: Exception) {
            ResponseEntity.ok(
                AiResponse(
                    content = "",
                    success = false,
                    error = e.message
                )
            )
        }
    }

    @PostMapping("/generate/workout")
    fun generateWorkout(@Valid @RequestBody request: GenerateRequest): ResponseEntity<AiResponse> {
        return try {
            val content = aiService.generate(request.copy(type = "workout"))
            ResponseEntity.ok(AiResponse(content = content, success = true))
        } catch (e: Exception) {
            ResponseEntity.ok(AiResponse(content = "", success = false, error = e.message))
        }
    }

    @PostMapping("/generate/nutrition")
    fun generateNutrition(@Valid @RequestBody request: GenerateRequest): ResponseEntity<AiResponse> {
        return try {
            val content = aiService.generate(request.copy(type = "nutrition"))
            ResponseEntity.ok(AiResponse(content = content, success = true))
        } catch (e: Exception) {
            ResponseEntity.ok(AiResponse(content = "", success = false, error = e.message))
        }
    }

    @GetMapping("/health")
    fun health() = ResponseEntity.ok(mapOf("status" to "ok"))
}

