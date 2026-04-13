package com.example.mindmuscle.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.google.accompanist.systemuicontroller.rememberSystemUiController

private val MindMuscleDarkColors = darkColorScheme(
    primary = AccentCyan,
    background = BgPrimary,
    surface = BgCard,
    onPrimary = BgPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    secondary = AccentGreen,
    outline = BorderColor
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindMuscleTheme(
    content: @Composable () -> Unit
) {
    val systemUiController = rememberSystemUiController()

    SideEffect {
        systemUiController.setStatusBarColor(
            color = Color.Transparent,
            darkIcons = false
        )
        systemUiController.setNavigationBarColor(
            color = BgPrimary,
            darkIcons = false,
            navigationBarContrastEnforced = false
        )
    }

    CompositionLocalProvider(
        LocalRippleConfiguration provides RippleConfiguration(
            color = AccentCyan
        )
    ) {
        MaterialTheme(
            colorScheme = MindMuscleDarkColors,
            typography = Typography,
            content = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BgPrimary)
                ) {
                    content()
                }
            }
        )
    }
}
