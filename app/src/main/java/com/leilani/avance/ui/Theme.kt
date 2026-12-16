package com.leilani.avance.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF0E0F0E)
val CardBg = Color(0xFF181A18)
val CardBorder = Color(0xFF262926)
val Track = Color(0xFF2A2D2A)
val Lime = Color(0xFF9BE22D)
val RedC = Color(0xFFFF4B3E)
val Muted = Color(0xFF8A8A8A)
val Yellow = Color(0xFFFFC53D)
val Blue = Color(0xFF4AB3FF)
val Pink = Color(0xFFFF7AB6)
val TextC = Color(0xFFEEEEEE)

@Composable
fun AvanceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Lime,
            onPrimary = Color.Black,
            secondary = Blue,
            background = Bg,
            surface = CardBg,
            onBackground = TextC,
            onSurface = TextC,
            surfaceVariant = Track,
            onSurfaceVariant = Muted,
            error = RedC,
            outline = CardBorder,
        ),
        content = content,
    )
}
