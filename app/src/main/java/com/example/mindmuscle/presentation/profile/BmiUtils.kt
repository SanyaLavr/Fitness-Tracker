package com.example.mindmuscle.presentation.profile

import androidx.compose.ui.graphics.Color
import com.example.mindmuscle.domain.util.BmiCategory
import com.example.mindmuscle.ui.theme.AccentGreen

val BmiBlue = Color(0xFF64B5F6)
val BmiOrange = Color(0xFFFFB74D)
val BmiRed = Color(0xFFEF5350)

fun bmiCategoryColor(cat: BmiCategory): Color = when (cat) {
    BmiCategory.UNDERWEIGHT -> BmiBlue
    BmiCategory.NORMAL -> AccentGreen
    BmiCategory.OVERWEIGHT -> BmiOrange
    BmiCategory.OBESE -> BmiRed
}
