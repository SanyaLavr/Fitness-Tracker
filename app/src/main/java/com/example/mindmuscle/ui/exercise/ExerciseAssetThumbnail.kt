package com.example.mindmuscle.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.example.mindmuscle.ui.theme.AccentCyan

private const val ASSET_PREFIX = "file:///android_asset/exercises/"

/** Файл: `assets/exercises/{id}.{extension}` (по умолчанию `webp`). */
fun exerciseImageAssetUri(exerciseId: Int, extension: String = "webp"): String =
    "$ASSET_PREFIX$exerciseId.$extension"

fun muscleGroupInitial(group: String): String = when (group) {
    "Chest" -> "C"
    "Back" -> "B"
    "Shoulders" -> "S"
    "Arms" -> "A"
    "Legs" -> "L"
    "Abs" -> "A"
    else -> group.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
}

@Composable
fun ExerciseAssetThumbnail(
    exerciseId: Int,
    muscleGroup: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    rounded: Boolean = true,
    imageExtension: String = "webp"
) {
    val shape = if (rounded) CircleShape else RoundedCornerShape(8.dp)
    val context = LocalContext.current
    val uri = exerciseImageAssetUri(exerciseId, imageExtension)
    SubcomposeAsyncImage(
        model = ImageRequest.Builder(context)
            .data(uri)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        modifier = modifier
            .size(size)
            .clip(shape),
        contentScale = ContentScale.Crop
    ) {
        when (painter.state) {
            is AsyncImagePainter.State.Success -> SubcomposeAsyncImageContent()
            else -> {
                val fontPx = (size.value * 0.35f).toInt().coerceIn(11, 20)
                Box(
                    modifier = Modifier
                        .size(size)
                        .clip(shape)
                        .background(AccentCyan.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        muscleGroupInitial(muscleGroup),
                        color = AccentCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = fontPx.sp
                    )
                }
            }
        }
    }
}
