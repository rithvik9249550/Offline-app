package com.example.ui.theme

import androidx.compose.ui.graphics.Color

data class AuraPreset(
    val id: String,
    val name: String,
    val colors: List<Color>,
    val accentPrimary: Color,
    val accentSecondary: Color
)

val AuraPresets = listOf(
    AuraPreset(
        id = "aurora_neon",
        name = "Aurora Neon",
        colors = listOf(Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFF00E676)),
        accentPrimary = Color(0xFF00E5FF),
        accentSecondary = Color(0xFF7C4DFF)
    ),
    AuraPreset(
        id = "sunset_prism",
        name = "Sunset Prism",
        colors = listOf(Color(0xFFFF6B6B), Color(0xFFFFA726), Color(0xFFEC407A)),
        accentPrimary = Color(0xFFFF6B6B),
        accentSecondary = Color(0xFFFFA726)
    ),
    AuraPreset(
        id = "cyber_violet",
        name = "Cyber Blue",
        colors = listOf(Color(0xFF2979FF), Color(0xFFAA00FF), Color(0xFF00B8D4)),
        accentPrimary = Color(0xFF539BFF),
        accentSecondary = Color(0xFFBA68C8)
    ),
    AuraPreset(
        id = "solar_flare",
        name = "Solar Flare",
        colors = listOf(Color(0xFFFFC107), Color(0xFFFF5722), Color(0xFFFF4081)),
        accentPrimary = Color(0xFFFFCA28),
        accentSecondary = Color(0xFFFF7043)
    ),
    AuraPreset(
        id = "minimal_mono",
        name = "Minimal Mono",
        colors = listOf(Color(0xFF90A4AE), Color(0xFF546E7A), Color(0xFFCFD8DC)),
        accentPrimary = Color(0xFFB0BEC5),
        accentSecondary = Color(0xFF78909C)
    )
)

// Semantic ring & status colors
val RingWorkout = Color(0xFF00E5FF)
val RingCalories = Color(0xFFFF5E7E)
val RingProtein = Color(0xFF34E89E)
val RingActivity = Color(0xFFFFB74D)

val StatusGreen = Color(0xFF34E89E)
val StatusYellow = Color(0xFFFFC857)
val StatusRed = Color(0xFFFF5E7E)
val StatusBlue = Color(0xFF5BA8FF)
val StatusGrey = Color(0xFF6B778C)

val OledBase = Color(0xFF070A12)
val OledSurface = Color(0xFF0E1320)
val LightBase = Color(0xFFF2F5FB)
val LightSurface = Color(0xFFFFFFFF)

val CustomColorSwatches = listOf(
    0xFF00E5FFL, 0xFF2979FFL, 0xFF7C4DFFL, 0xFFAA00FFL,
    0xFFFF4081L, 0xFFFF6B6BL, 0xFFFFA726L, 0xFFFFD54FL,
    0xFF00E676L, 0xFF26A69AL, 0xFF78909CL, 0xFFECEFF1L
)
