package com.example.mindmuscle.presentation.coach

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindmuscle.data.repository.AiCoachRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AiCoachViewModel @Inject constructor(
    private val aiCoachRepository: AiCoachRepository
) : ViewModel() {

    val messages = aiCoachRepository.getChatMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var inputText by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isGenerating by mutableStateOf(false)
        private set

    var generatedResult by mutableStateOf<String?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var selectedTab by mutableIntStateOf(0)
        private set

    fun onInputChange(text: String) {
        inputText = text
    }

    fun setTab(index: Int) {
        selectedTab = index
    }

    fun sendMessage() {
        if (inputText.isBlank() || isLoading) return
        val message = inputText.trim()
        inputText = ""
        isLoading = true
        errorMessage = null
        viewModelScope.launch {
            val result = aiCoachRepository.sendMessage(message)
            result.onFailure { errorMessage = it.message }
            isLoading = false
        }
    }

    fun generateWorkout() {
        if (isGenerating) return
        isGenerating = true
        generatedResult = null
        errorMessage = null
        viewModelScope.launch {
            val result = aiCoachRepository.generateWorkout()
            result.onSuccess { generatedResult = it }
            result.onFailure { errorMessage = it.message }
            isGenerating = false
        }
    }

    fun generateNutrition() {
        if (isGenerating) return
        isGenerating = true
        generatedResult = null
        errorMessage = null
        viewModelScope.launch {
            val result = aiCoachRepository.generateNutrition()
            result.onSuccess { generatedResult = it }
            result.onFailure { errorMessage = it.message }
            isGenerating = false
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            aiCoachRepository.clearHistory()
        }
    }

    fun clearError() {
        errorMessage = null
    }

    fun clearResult() {
        generatedResult = null
    }
}

