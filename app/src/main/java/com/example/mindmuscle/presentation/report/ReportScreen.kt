package com.example.mindmuscle.presentation.report

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.mindmuscle.R
import com.example.mindmuscle.components.LogoutConfirmationDialog
import com.example.mindmuscle.components.MainTabTopBar
import com.example.mindmuscle.domain.model.ProgressPhoto
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.BgCard
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.TextPrimary
import com.example.mindmuscle.ui.theme.TextSecondary
import java.io.File
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ReportScreen(onLogout: () -> Unit) {
    val viewModel: ReportViewModel = hiltViewModel()
    val report by viewModel.reportState.collectAsState()
    val period by viewModel.period.collectAsState()
    val photos by viewModel.photos.collectAsState()
    val gridGallery by viewModel.gridGallery.collectAsState()
    val snackMessage by viewModel.snackMessage.collectAsState()

    var showLogoutDialog by remember { mutableStateOf(false) }
    var showPhotoSheet by remember { mutableStateOf(false) }
    var photoToDelete by remember { mutableStateOf<ProgressPhoto?>(null) }

    val context = LocalContext.current
    val snackHostState = remember { SnackbarHostState() }

    val pickGallery = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.importGallery(it) }
        showPhotoSheet = false
    }

    val takePicture = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { ok ->
        viewModel.onCameraResult(ok)
        showPhotoSheet = false
    }

    val requestCameraPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = viewModel.prepareCameraCapture()
            if (uri != null) takePicture.launch(uri)
        }
        showPhotoSheet = false
    }

    LaunchedEffect(snackMessage) {
        val msg = snackMessage ?: return@LaunchedEffect
        val text = when (msg) {
            ReportViewModel.SNACK_PHOTO_FAIL -> context.getString(R.string.report_photo_import_error)
            else -> msg
        }
        snackHostState.showSnackbar(text)
        viewModel.consumeSnack()
    }

    var selectedExerciseId by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(report.exerciseProgressOptions) {
        val opts = report.exerciseProgressOptions
        if (opts.isEmpty()) {
            selectedExerciseId = null
        } else if (selectedExerciseId == null || opts.none { it.exerciseId == selectedExerciseId }) {
            selectedExerciseId = opts.first().exerciseId
        }
    }
    val resolvedExerciseId =
        selectedExerciseId ?: report.exerciseProgressOptions.firstOrNull()?.exerciseId
    val selectedExerciseSeries =
        report.exerciseProgressOptions.find { it.exerciseId == resolvedExerciseId }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BgPrimary,
        contentWindowInsets = WindowInsets(0),
        topBar = { MainTabTopBar(onLogoutClick = { showLogoutDialog = true }) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showPhotoSheet = true },
                containerColor = AccentCyan,
                contentColor = BgPrimary
            ) {
                Icon(
                    Icons.Default.AddAPhoto,
                    contentDescription = stringResource(R.string.report_fab_add_photo)
                )
            }
        },
        snackbarHost = { SnackbarHost(snackHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                PeriodFilterRow(
                    selected = period,
                    onSelect = { viewModel.setPeriod(it) }
                )
            }

            item {
                SectionCard(title = stringResource(R.string.report_section_habits)) {
                    Text(
                        stringResource(R.string.report_habit_completion),
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "${report.habitPercent}%",
                        color = TextPrimary,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Text(
                        stringResource(R.string.report_habit_chart),
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelLarge
                    )
                    ReportBarChart(
                        points = report.habitSeries,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    ChartAxisLabels(
                        points = report.habitSeries,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            item {
                SectionCard(title = stringResource(R.string.report_section_nutrition)) {
                    Text(
                        stringResource(R.string.report_calories_chart),
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelLarge
                    )
                    ReportBarChart(
                        points = report.calorieSeries,
                        modifier = Modifier.padding(top = 8.dp),
                        barColor = AccentCyan.copy(alpha = 0.75f)
                    )
                    ChartAxisLabels(
                        points = report.calorieSeries,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        stringResource(R.string.report_macro_balance),
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelLarge
                    )
                    MacroBalanceBar(
                        proteinG = report.proteinTotalG,
                        carbsG = report.carbsTotalG,
                        fatsG = report.fatsTotalG,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        stringResource(
                            R.string.report_macro_legend,
                            report.proteinTotalG,
                            report.carbsTotalG,
                            report.fatsTotalG
                        ),
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.report_weight_dynamics),
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelLarge
                    )
                    val profileKg = report.profileWeightKg
                    when {
                        report.weightSeries.size >= 2 -> {
                            ReportLineChart(
                                points = report.weightSeries,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            ChartAxisLabels(
                                points = report.weightSeries,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        report.weightSeries.size == 1 -> {
                            Text(
                                "${report.weightSeries.first().value} кг (${report.weightSeries.first().label})",
                                color = TextPrimary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        profileKg != null && profileKg > 0f -> {
                            Text(
                                stringResource(
                                    R.string.report_weight_current,
                                    profileKg
                                ),
                                color = TextPrimary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        else -> {
                            Text(
                                stringResource(R.string.report_weight_empty),
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }

            item {
                SectionCard(title = stringResource(R.string.report_section_workouts)) {
                    Text(
                        stringResource(R.string.report_workout_count, report.workoutCount),
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        stringResource(R.string.report_workout_minutes, report.workoutMinutesTotal),
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.report_workout_exercise_chart),
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelLarge
                    )
                    when {
                        report.exerciseProgressOptions.isEmpty() -> {
                            Text(
                                stringResource(R.string.report_no_exercise_chart),
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        selectedExerciseSeries != null -> {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(
                                    report.exerciseProgressOptions,
                                    key = { it.exerciseId }
                                ) { opt ->
                                    FilterChip(
                                        selected = opt.exerciseId == resolvedExerciseId,
                                        onClick = { selectedExerciseId = opt.exerciseId },
                                        label = {
                                            Text(
                                                opt.exerciseName,
                                                maxLines = 1,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AccentCyan.copy(alpha = 0.35f),
                                            selectedLabelColor = TextPrimary,
                                            containerColor = BgCard,
                                            labelColor = TextSecondary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = opt.exerciseId == selectedExerciseId,
                                            borderColor = AccentCyan.copy(alpha = 0.4f)
                                        )
                                    )
                                }
                            }
                            val captionRes = when {
                                selectedExerciseSeries.isWeightBased && period == ReportPeriod.YEAR ->
                                    R.string.report_exercise_chart_caption_weight_year
                                selectedExerciseSeries.isWeightBased ->
                                    R.string.report_exercise_chart_caption_weight_day
                                period == ReportPeriod.YEAR ->
                                    R.string.report_exercise_chart_caption_reps_year
                                else ->
                                    R.string.report_exercise_chart_caption_reps_day
                            }
                            Text(
                                stringResource(captionRes),
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            ReportExerciseProgressChart(
                                points = selectedExerciseSeries.series,
                                isWeightBased = selectedExerciseSeries.isWeightBased,
                                yAxisUnitLabel = stringResource(
                                    if (selectedExerciseSeries.isWeightBased) {
                                        R.string.report_chart_y_axis_kg
                                    } else {
                                        R.string.report_chart_y_axis_reps
                                    }
                                ),
                                modifier = Modifier.padding(top = 8.dp),
                                lineColor = AccentCyan.copy(alpha = 0.85f)
                            )
                            ChartAxisLabels(
                                points = selectedExerciseSeries.series,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        stringResource(R.string.report_exercise_progress),
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelLarge
                    )
                    if (report.exerciseHighlights.isEmpty()) {
                        Text(
                            stringResource(R.string.report_no_exercises),
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    } else {
                        Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            report.exerciseHighlights.forEach { ex ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(ex.name, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                                    Text(ex.detail, color = AccentCyan, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = stringResource(R.string.report_section_photos)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.toggleGalleryLayout() }) {
                            Icon(
                                imageVector = if (gridGallery) Icons.Default.ViewList else Icons.Default.ViewModule,
                                contentDescription = if (gridGallery) {
                                    stringResource(R.string.report_gallery_list)
                                } else {
                                    stringResource(R.string.report_gallery_grid)
                                },
                                tint = TextSecondary
                            )
                        }
                    }
                    if (photos.isEmpty()) {
                        Text(
                            stringResource(R.string.report_photos_empty),
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else if (gridGallery) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            photos.chunked(3).forEach { rowPhotos ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowPhotos.forEach { photo ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            PhotoThumb(
                                                photo = photo,
                                                onLongClick = { photoToDelete = photo }
                                            )
                                        }
                                    }
                                    repeat(3 - rowPhotos.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            photos.forEach { photo ->
                                PhotoRow(photo = photo, onDelete = { photoToDelete = photo })
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPhotoSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPhotoSheet = false },
            sheetState = sheetState,
            containerColor = BgCard
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    stringResource(R.string.report_add_photo_title),
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                TextButton(
                    onClick = {
                        pickGallery.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.report_add_photo_gallery), color = AccentCyan)
                }
                TextButton(
                    onClick = {
                        val ok = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (ok) {
                            val uri = viewModel.prepareCameraCapture()
                            if (uri != null) takePicture.launch(uri)
                            showPhotoSheet = false
                        } else {
                            requestCameraPermission.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.report_add_photo_camera), color = AccentCyan)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    photoToDelete?.let { p ->
        AlertDialog(
            onDismissRequest = { photoToDelete = null },
            containerColor = BgCard,
            title = { Text(stringResource(R.string.report_photo_delete_title), color = TextPrimary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deletePhoto(p.id)
                        photoToDelete = null
                    }
                ) {
                    Text(stringResource(R.string.report_photo_delete_confirm), color = AccentCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { photoToDelete = null }) {
                    Text(stringResource(R.string.habits_cancel), color = TextSecondary)
                }
            }
        )
    }

    LogoutConfirmationDialog(
        visible = showLogoutDialog,
        onDismiss = { showLogoutDialog = false },
        onConfirmLogout = onLogout
    )
}

@Composable
private fun PeriodFilterRow(
    selected: ReportPeriod,
    onSelect: (ReportPeriod) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PeriodChip(
            label = stringResource(R.string.report_period_week),
            chosen = selected == ReportPeriod.WEEK,
            onClick = { onSelect(ReportPeriod.WEEK) },
            modifier = Modifier.weight(1f)
        )
        PeriodChip(
            label = stringResource(R.string.report_period_month),
            chosen = selected == ReportPeriod.MONTH,
            onClick = { onSelect(ReportPeriod.MONTH) },
            modifier = Modifier.weight(1f)
        )
        PeriodChip(
            label = stringResource(R.string.report_period_year),
            chosen = selected == ReportPeriod.YEAR,
            onClick = { onSelect(ReportPeriod.YEAR) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PeriodChip(
    label: String,
    chosen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = chosen,
        onClick = onClick,
        label = { Text(label, maxLines = 1) },
        modifier = modifier,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = AccentCyan.copy(alpha = 0.25f),
            selectedLabelColor = AccentCyan,
            containerColor = BgCard,
            labelColor = TextSecondary
        )
    )
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BgCard)
            .padding(16.dp)
    ) {
        Text(
            title,
            color = TextPrimary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        content()
    }
}

@Composable
private fun PhotoThumb(photo: ProgressPhoto, onLongClick: () -> Unit) {
    val zone = ZoneId.systemDefault()
    val label = remember(photo.dayStartMillis) {
        val d = Instant.ofEpochMilli(photo.dayStartMillis).atZone(zone).toLocalDate()
        SimpleDateFormat("d MMM", Locale.getDefault()).format(
            java.util.Date.from(d.atStartOfDay(zone).toInstant())
        )
    }
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BgPrimary)
            .combinedClickable(onClick = {}, onLongClick = onLongClick)
    ) {
        AsyncImage(
            model = File(photo.filePath),
            contentDescription = label,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )
        Text(
            label,
            color = TextSecondary,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(4.dp)
        )
    }
}

@Composable
private fun PhotoRow(photo: ProgressPhoto, onDelete: () -> Unit) {
    val zone = ZoneId.systemDefault()
    val label = remember(photo.dayStartMillis) {
        val d = Instant.ofEpochMilli(photo.dayStartMillis).atZone(zone).toLocalDate()
        SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).format(
            java.util.Date.from(d.atStartOfDay(zone).toInstant())
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(BgPrimary)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = File(photo.filePath),
            contentDescription = null,
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(label, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = null, tint = TextSecondary)
        }
    }
}
