package com.example.mindmuscle.presentation.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindmuscle.domain.model.DailyNutrition
import com.example.mindmuscle.domain.model.FoodEntry
import com.example.mindmuscle.domain.repository.AuthRepository
import com.example.mindmuscle.domain.repository.NutritionRepository
import com.example.mindmuscle.domain.usecase.nutrition.DeleteFoodEntryUseCase
import com.example.mindmuscle.domain.usecase.nutrition.GetMacroTargetUseCase
import com.example.mindmuscle.domain.usecase.nutrition.GetNutritionHistoryDatesUseCase
import com.example.mindmuscle.domain.usecase.nutrition.SaveFoodEntryUseCase
import com.example.mindmuscle.domain.usecase.nutrition.SaveMacroTargetUseCase
import com.example.mindmuscle.domain.util.MacroCalculator
import com.example.mindmuscle.domain.util.NutritionDateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NutritionViewModel @Inject constructor(
    val authRepository: AuthRepository,
    private val nutritionRepository: NutritionRepository,
    private val deleteFoodEntry: DeleteFoodEntryUseCase,
    private val saveFoodEntry: SaveFoodEntryUseCase,
    private val saveMacroTarget: SaveMacroTargetUseCase,
    private val getNutritionHistoryDates: GetNutritionHistoryDatesUseCase,
    private val getMacroTarget: GetMacroTargetUseCase
) : ViewModel() {

    private val _selectedDay = MutableStateFlow(NutritionDateUtils.todayStartMillis())
    val selectedDay: StateFlow<Long> = _selectedDay.asStateFlow()
    private val refreshTick = MutableStateFlow(0)

    private val _historyDates = MutableStateFlow<List<Long>>(emptyList())

    val dailyNutrition: StateFlow<DailyNutrition> = _selectedDay
        .flatMapLatest { day ->
            combine(
                nutritionRepository.entriesFlowForDate(day),
                authRepository.profileFlow(),
                refreshTick
            ) { entries, profile, _ ->
                entries to profile
            }.flatMapLatest { (entries, profile) ->
                flow {
                    val d = NutritionDateUtils.stripToDayStart(day)
                    val target = getMacroTarget(profile)
                    emit(DailyNutrition(date = d, entries = entries, target = target))
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DailyNutrition(
                date = NutritionDateUtils.todayStartMillis(),
                entries = emptyList(),
                target = MacroCalculator.calculate(null)
            )
        )

    init {
        viewModelScope.launch {
            _historyDates.value = getNutritionHistoryDates()
        }
    }

    fun selectDay(dayMillis: Long) {
        _selectedDay.value = dayMillis
    }

    fun refresh() {
        refreshTick.value++
        viewModelScope.launch {
            _historyDates.value = getNutritionHistoryDates()
        }
    }

    fun historyDates(): List<Long> = _historyDates.value

    fun deleteEntry(id: String) {
        viewModelScope.launch {
            deleteFoodEntry(id)
            refresh()
        }
    }

    fun saveFood(entry: FoodEntry) {
        viewModelScope.launch {
            saveFoodEntry(entry)
            refresh()
        }
    }

    fun recalculateMacroTargetsFromProfile() {
        viewModelScope.launch {
            saveMacroTarget(MacroCalculator.calculate(authRepository.getProfile()))
            refresh()
        }
    }
}
