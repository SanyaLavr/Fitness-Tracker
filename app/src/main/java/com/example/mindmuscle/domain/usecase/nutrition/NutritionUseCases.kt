package com.example.mindmuscle.domain.usecase.nutrition

import com.example.mindmuscle.domain.model.DailyMacroTarget
import com.example.mindmuscle.domain.model.DailyNutrition
import com.example.mindmuscle.domain.model.FoodEntry
import com.example.mindmuscle.domain.model.UserProfile
import com.example.mindmuscle.domain.repository.NutritionRepository
import javax.inject.Inject

class SaveMacroTargetUseCase @Inject constructor(
    private val nutritionRepository: NutritionRepository
) {
    suspend operator fun invoke(target: DailyMacroTarget) = nutritionRepository.saveMacroTarget(target)
}

class SaveFoodEntryUseCase @Inject constructor(
    private val nutritionRepository: NutritionRepository
) {
    suspend operator fun invoke(entry: FoodEntry) = nutritionRepository.saveFoodEntry(entry)
}

class DeleteFoodEntryUseCase @Inject constructor(
    private val nutritionRepository: NutritionRepository
) {
    suspend operator fun invoke(id: String) = nutritionRepository.deleteEntry(id)
}

class GetDailyNutritionUseCase @Inject constructor(
    private val nutritionRepository: NutritionRepository
) {
    suspend operator fun invoke(dateMillis: Long, profile: UserProfile?): DailyNutrition =
        nutritionRepository.getDailyNutrition(dateMillis, profile)
}

class GetNutritionHistoryDatesUseCase @Inject constructor(
    private val nutritionRepository: NutritionRepository
) {
    suspend operator fun invoke(): List<Long> = nutritionRepository.getHistoryDates()
}

class GetMacroTargetUseCase @Inject constructor(
    private val nutritionRepository: NutritionRepository
) {
    suspend operator fun invoke(profile: UserProfile?): DailyMacroTarget =
        nutritionRepository.getMacroTarget(profile)
}
