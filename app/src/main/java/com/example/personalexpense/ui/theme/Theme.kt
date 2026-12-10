package com.example.personalexpense.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DeepTeal = Color(0xFF0F766E)
val TealAccent = Color(0xFF14B8A6)
val SoftBg = Color(0xFFF4F7F6)
val CardWhite = Color(0xFFFFFFFF)
val IncomeGreen = Color(0xFF16A34A)
val ExpenseRed = Color(0xFFDC2626)
val BorrowAmber = Color(0xFFD97706)
val RepayBlue = Color(0xFF2563EB)

private val AppColorScheme = lightColorScheme(
    primary = DeepTeal,
    secondary = TealAccent,
    background = SoftBg,
    surface = CardWhite,
    onPrimary = Color.White,
    onBackground = Color(0xFF111827),
    onSurface = Color(0xFF111827)
)

@Composable
fun PersonalExpenseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        content = content
    )
}
