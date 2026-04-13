package com.example.mindmuscle.presentation.report

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindmuscle.data.local.SessionManager
import com.example.mindmuscle.data.local.dao.WeightLogDao
import com.example.mindmuscle.domain.model.ProgressPhoto
import com.example.mindmuscle.domain.repository.AuthRepository
import com.example.mindmuscle.domain.repository.HabitRepository
import com.example.mindmuscle.domain.repository.NutritionRepository
import com.example.mindmuscle.domain.repository.ProgressPhotoRepository
import com.example.mindmuscle.domain.repository.WorkoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val habitRepository: HabitRepository,
    private val workoutRepository: WorkoutRepository,
    private val nutritionRepository: NutritionRepository,
    private val progressPhotoRepository: ProgressPhotoRepository,
    private val weightLogDao: WeightLogDao,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _period = MutableStateFlow(ReportPeriod.MONTH)
    val period: StateFlow<ReportPeriod> = _period.asStateFlow()

    private val _gridGallery = MutableStateFlow(true)
    val gridGallery: StateFlow<Boolean> = _gridGallery.asStateFlow()

    private val _snackMessage = MutableStateFlow<String?>(null)
    val snackMessage: StateFlow<String?> = _snackMessage.asStateFlow()

    private var pendingCapture: File? = null

    val photos: StateFlow<List<ProgressPhoto>> = progressPhotoRepository.photosFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val reportState: StateFlow<ReportUiState> = combine(
        sessionManager.currentUserIdFlow,
        _period
    ) { uid, p -> uid to p }
        .flatMapLatest { (uid, period) ->
            if (uid == null) {
                flowOf(
                    ReportStatsCalculator.build(
                        period,
                        emptyList(),
                        emptyList(),
                        emptyList(),
                        emptyList(),
                        null
                    )
                )
            } else {
                combine(
                    habitRepository.habitsFlow(),
                    workoutRepository.workoutsFlow(),
                    nutritionRepository.allEntriesFlow(),
                    weightLogDao.observeForUser(uid).map { rows ->
                        rows.map { it.dayStartMillis to it.weightKg }
                    },
                    authRepository.profileFlow()
                ) { habits, workouts, foods, weights, profile ->
                    ReportStatsCalculator.build(
                        period,
                        habits,
                        workouts,
                        foods,
                        weights,
                        profile?.weightKg
                    )
                }
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            ReportStatsCalculator.build(
                ReportPeriod.MONTH,
                emptyList(),
                emptyList(),
                emptyList(),
                emptyList(),
                null
            )
        )

    fun setPeriod(p: ReportPeriod) {
        _period.value = p
    }

    fun toggleGalleryLayout() {
        _gridGallery.value = !_gridGallery.value
    }

    fun consumeSnack() {
        _snackMessage.value = null
    }

    fun prepareCameraCapture(): Uri? {
        val (file, uri) = progressPhotoRepository.createCaptureTarget()
        pendingCapture = file
        return uri
    }

    fun onCameraResult(success: Boolean) {
        viewModelScope.launch {
            if (!success) {
                pendingCapture?.delete()
                pendingCapture = null
                return@launch
            }
            val f = pendingCapture ?: return@launch
            pendingCapture = null
            val ok = progressPhotoRepository.registerCapturedFile(f.absolutePath)
            if (!ok) {
                f.delete()
                _snackMessage.value = SNACK_PHOTO_FAIL
            }
        }
    }

    fun importGallery(uri: Uri) {
        viewModelScope.launch {
            val ok = progressPhotoRepository.importFromGallery(uri)
            if (!ok) _snackMessage.value = SNACK_PHOTO_FAIL
        }
    }

    fun deletePhoto(id: String) {
        viewModelScope.launch {
            progressPhotoRepository.delete(id)
        }
    }

    companion object {
        const val SNACK_PHOTO_FAIL = "PHOTO_FAIL"
    }
}
