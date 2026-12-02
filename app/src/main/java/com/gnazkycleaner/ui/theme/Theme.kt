package com.gnazkycleaner.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp

val DarkColorScheme = darkColorScheme(
    background = Color(0xFF000000),
    surface = Color(0xFF121326),
    surfaceVariant = Color(0xFF1A1B30),
    primary = Color(0xFF00D4FF),
    onPrimary = Color(0xFF000000),
    secondary = Color(0xFF00FF88),
    onSecondary = Color(0xFF000000),
    error = Color(0xFFFF4444),
    onError = Color(0xFFFFFFFF),
    outline = Color(0xFF00D4FF).copy(alpha = 0.3f),
    surfaceContainerHighest = Color(0xFF1A1B30),
    inverseSurface = Color(0xFF1A1B30),
    inverseOnSurface = Color(0xFFFFFFFF),
    inversePrimary = Color(0xFF006BFF)
)

val LightColorScheme = lightColorScheme(
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFF5F5FA),
    surfaceVariant = Color(0xFFE8E8F0),
    primary = Color(0xFF006BFF),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF00B04A),
    onSecondary = Color(0xFFFFFFFF),
    error = Color(0xFFFF4444),
    onError = Color(0xFFFFFFFF),
    outline = Color(0xFF006BFF).copy(alpha = 0.3f)
)

val ElectricBlue = Color(0xFF00D4FF)
val NeonGreen = Color(0xFF00FF88)
val DeepBlack = Color(0xFF000000)
val DarkNavy = Color(0xFF0A0B1E)
val SurfaceCard = Color(0xFF121326)
val SurfaceElevated = Color(0xFF1A1B30)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFB8B8D8)
val TextMuted = Color(0xFF6B6B8A)
val DangerRed = Color(0xFFFF4444)
val WarningAmber = Color(0xFFFFB800)

@Composable
fun GnazkyTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(
            displayLarge = TextStyle(fontSize = 40.sp, fontWeight = FontWeight.Bold),
            headlineMedium = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold),
            titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Medium),
            bodyLarge = TextStyle(fontSize = 16.sp),
            bodyMedium = TextStyle(fontSize = 14.sp),
            labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium)
        ),
        content = content
    )
}
