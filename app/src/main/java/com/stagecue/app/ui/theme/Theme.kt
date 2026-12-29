package com.stagecue.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val StageBg = Color(0xFF0F1115)
val StageSurface = Color(0xFF181B22)
val StageSurfaceElevated = Color(0xFF222630)
val StageBorder = Color(0xFF2E3442)
val StageAmber = Color(0xFFF59E0B)
val StageAmberSoft = Color(0x33F59E0B)
val StageTextPrimary = Color(0xFFF3F4F6)
val StageTextSecondary = Color(0xFF9CA3AF)
val StageGreen = Color(0xFF10B981)
val StageRed = Color(0xFFEF4444)

private val StageColorScheme = darkColorScheme(
    primary = StageAmber,
    onPrimary = Color(0xFF111318),
    secondary = StageGreen,
    onSecondary = Color(0xFF0B1410),
    background = StageBg,
    onBackground = StageTextPrimary,
    surface = StageSurface,
    onSurface = StageTextPrimary,
    surfaceVariant = StageSurfaceElevated,
    onSurfaceVariant = StageTextSecondary,
    outline = StageBorder,
    error = StageRed
)

@Composable
fun StageCueTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StageColorScheme,
        content = content
    )
}
