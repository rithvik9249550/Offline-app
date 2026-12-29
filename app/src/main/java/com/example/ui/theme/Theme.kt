package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.core.SpecularTilt
import com.example.data.local.UserSettings

@Immutable
data class LiquidGlassConfig(
    val isDark: Boolean = true,
    val auraColors: List<Color> = listOf(Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFF00E676)),
    val accentPrimary: Color = Color(0xFF00E5FF),
    val accentSecondary: Color = Color(0xFF7C4DFF),
    val gradientSpeed: Float = 1.0f,
    val blurIntensity: Float = 24f,
    val glassOpacity: Float = 0.11f,
    val gyroEnabled: Boolean = true
)

val LocalLiquidGlass = staticCompositionLocalOf { LiquidGlassConfig() }
val LocalSpecularTilt = staticCompositionLocalOf { SpecularTilt() }

fun resolveLiquidGlassConfig(settings: UserSettings): LiquidGlassConfig {
    val preset = AuraPresets.firstOrNull { it.id == settings.presetId }
    val colors = if (settings.presetId == "custom" || preset == null) {
        settings.customColors.map { Color(it) }
    } else {
        preset.colors
    }
    return LiquidGlassConfig(
        isDark = settings.isDarkMode,
        auraColors = colors,
        accentPrimary = colors.getOrElse(0) { RingWorkout },
        accentSecondary = colors.getOrElse(1) { Color(0xFF7C4DFF) },
        gradientSpeed = settings.gradientSpeed.coerceIn(0.2f, 2.5f),
        blurIntensity = settings.blurIntensity.coerceIn(8f, 40f),
        glassOpacity = settings.glassOpacity.coerceIn(0.05f, 0.26f),
        gyroEnabled = settings.gyroEnabled
    )
}

@Composable
fun BetterEverydayTheme(
    settings: UserSettings,
    specularTilt: SpecularTilt = SpecularTilt(),
    content: @Composable () -> Unit
) {
    val glassConfig = resolveLiquidGlassConfig(settings)
    val colorScheme = if (glassConfig.isDark) {
        darkColorScheme(
            primary = glassConfig.accentPrimary,
            secondary = glassConfig.accentSecondary,
            tertiary = RingProtein,
            background = OledBase,
            surface = OledSurface,
            surfaceVariant = Color(0xFF1A2234),
            onPrimary = Color(0xFF061018),
            onSecondary = Color.White,
            onBackground = Color(0xFFF3F6FC),
            onSurface = Color(0xFFF3F6FC),
            onSurfaceVariant = Color(0xFF9AA6BD),
            outline = Color.White.copy(alpha = 0.18f),
            outlineVariant = Color.White.copy(alpha = 0.10f)
        )
    } else {
        lightColorScheme(
            primary = glassConfig.accentPrimary,
            secondary = glassConfig.accentSecondary,
            tertiary = Color(0xFF00A86B),
            background = LightBase,
            surface = LightSurface,
            surfaceVariant = Color(0xFFE7ECF6),
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = Color(0xFF111827),
            onSurface = Color(0xFF111827),
            onSurfaceVariant = Color(0xFF52607A),
            outline = Color(0xFF111827).copy(alpha = 0.14f),
            outlineVariant = Color(0xFF111827).copy(alpha = 0.08f)
        )
    }

    CompositionLocalProvider(
        LocalLiquidGlass provides glassConfig,
        LocalSpecularTilt provides specularTilt
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
