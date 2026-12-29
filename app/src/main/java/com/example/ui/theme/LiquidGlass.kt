package com.example.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated multi-rainbow radial aura behind the Liquid Glass surfaces.
 * Uses smooth breathing motion scaled by the user's gradientSpeed and blurIntensity sliders.
 */
@Composable
fun AmbientAuraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val cfg = LocalLiquidGlass.current
    val tilt = LocalSpecularTilt.current

    val periodMs = (14000f / cfg.gradientSpeed.coerceIn(0.25f, 2.5f)).toInt().coerceAtLeast(3500)
    val infinite = rememberInfiniteTransition(label = "aura")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = periodMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aura_phase"
    )

    val baseBg = if (cfg.isDark) OledBase else LightBase
    val c0 = cfg.auraColors.getOrElse(0) { RingWorkout }
    val c1 = cfg.auraColors.getOrElse(1) { Color(0xFF7C4DFF) }
    val c2 = cfg.auraColors.getOrElse(2) { RingProtein }
    val softness = (cfg.blurIntensity / 24f).coerceIn(0.6f, 1.6f)
    val alphaScale = if (cfg.isDark) 0.34f else 0.24f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val parallaxX = if (cfg.gyroEnabled) tilt.x * w * 0.08f else 0f
            val parallaxY = if (cfg.gyroEnabled) tilt.y * h * 0.06f else 0f

            // Blob 1 (top-left aurora)
            val p1 = Offset(
                x = w * (0.18f + 0.14f * cos(phase)) + parallaxX,
                y = h * (0.16f + 0.08f * sin(phase * 1.1f)) + parallaxY
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c0.copy(alpha = alphaScale), c0.copy(alpha = alphaScale * 0.32f), Color.Transparent),
                    center = p1,
                    radius = w * 0.72f * softness
                ),
                center = p1,
                radius = w * 0.72f * softness
            )

            // Blob 2 (mid-right prism)
            val p2 = Offset(
                x = w * (0.84f + 0.12f * sin(phase + 1.4f)) - parallaxX * 0.8f,
                y = h * (0.42f + 0.11f * cos(phase * 0.9f)) + parallaxY * 0.6f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c1.copy(alpha = alphaScale * 0.95f), c1.copy(alpha = alphaScale * 0.28f), Color.Transparent),
                    center = p2,
                    radius = w * 0.78f * softness
                ),
                center = p2,
                radius = w * 0.78f * softness
            )

            // Blob 3 (bottom sweep)
            val p3 = Offset(
                x = w * (0.36f + 0.20f * cos(phase + 3.2f)) + parallaxX * 0.5f,
                y = h * (0.86f + 0.07f * sin(phase * 1.3f)) - parallaxY * 0.5f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c2.copy(alpha = alphaScale * 0.80f), c2.copy(alpha = alphaScale * 0.22f), Color.Transparent),
                    center = p3,
                    radius = w * 0.70f * softness
                ),
                center = p3,
                radius = w * 0.70f * softness
            )

            // Subtle dark vignette for OLED depth contrast
            if (cfg.isDark) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.18f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.36f)
                        )
                    )
                )
            }
        }
        content()
    }
}

/**
 * Apple Liquid Glass (iOS 26) card with gyroscope-reactive specular reflection sheen
 * and crisp hairline iridescent border. Includes gentle idle shimmer when no hardware gyro exists.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    opacityBoost: Float = 0f,
    tintColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val cfg = LocalLiquidGlass.current
    val tilt = LocalSpecularTilt.current
    val shape: Shape = RoundedCornerShape(cornerRadius)

    val useShimmer = cfg.gyroEnabled && !tilt.hasHardwareGyro
    val shimmerTransition = rememberInfiniteTransition(label = "glass_shimmer")
    val shimmerT by shimmerTransition.animateFloat(
        initialValue = -0.8f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_t"
    )

    val specX = if (cfg.gyroEnabled) {
        if (tilt.hasHardwareGyro) tilt.x else shimmerT * 0.45f
    } else 0f
    val specY = if (cfg.gyroEnabled) {
        if (tilt.hasHardwareGyro) tilt.y else -shimmerT * 0.25f
    } else 0f

    val baseOpacity = (cfg.glassOpacity + opacityBoost).coerceIn(0.05f, 0.42f)
    val fillColors = if (cfg.isDark) {
        val baseTint = tintColor ?: Color.White
        listOf(
            baseTint.copy(alpha = baseOpacity * 1.38f),
            Color(0xFF141B2D).copy(alpha = (0.58f + baseOpacity * 0.8f).coerceAtMost(0.88f)),
            baseTint.copy(alpha = baseOpacity * 0.65f)
        )
    } else {
        val baseTint = tintColor ?: Color.White
        listOf(
            Color.White.copy(alpha = (0.72f + baseOpacity * 0.7f).coerceAtMost(0.95f)),
            baseTint.copy(alpha = (0.56f + baseOpacity * 0.6f).coerceAtMost(0.90f))
        )
    }

    val borderBrush = if (cfg.isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.36f),
                cfg.accentPrimary.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.08f),
                cfg.accentSecondary.copy(alpha = 0.20f)
            ),
            start = Offset(x = (0.5f + specX) * 400f, y = (0.0f + specY) * 200f),
            end = Offset(x = (0.5f - specX) * 400f, y = (1.0f - specY) * 500f)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.92f),
                cfg.accentPrimary.copy(alpha = 0.24f),
                Color(0xFF111827).copy(alpha = 0.09f)
            ),
            start = Offset(x = (0.5f + specX) * 350f, y = 0f),
            end = Offset(x = (0.5f - specX) * 350f, y = 450f)
        )
    }

    val sheenAlpha = if (cfg.isDark) 0.11f else 0.24f

    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Box(
        modifier = modifier
            .shadow(
                elevation = if (cfg.isDark) 8.dp else 10.dp,
                shape = shape,
                ambientColor = if (cfg.isDark) Color.Black.copy(alpha = 0.45f) else cfg.accentPrimary.copy(alpha = 0.12f),
                spotColor = if (cfg.isDark) Color.Black.copy(alpha = 0.50f) else Color.Black.copy(alpha = 0.12f)
            )
            .clip(shape)
            .background(Brush.linearGradient(fillColors))
            .drawWithContent {
                drawContent()
                // Moving specular sheen reflection driven by gyro tilt (or idle shimmer)
                val cx = size.width * (0.5f + specX * 0.45f)
                val cy = size.height * (0.15f + specY * 0.35f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = sheenAlpha),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = maxOf(size.width, size.height) * 0.72f
                    )
                )
            }
            .border(width = 0.85.dp, brush = borderBrush, shape = shape)
            .then(clickMod)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Primary iridescent glass pill button with 48.dp minimum touch target.
 */
@Composable
fun GlassAccentButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val cfg = LocalLiquidGlass.current
    val shape = RoundedCornerShape(24.dp)
    val gradient = if (enabled) {
        Brush.linearGradient(listOf(cfg.accentPrimary, cfg.accentSecondary))
    } else {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
            )
        )
    }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = shape,
                ambientColor = cfg.accentPrimary.copy(alpha = 0.35f),
                spotColor = cfg.accentSecondary.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(gradient)
            .border(
                width = 0.8.dp,
                color = Color.White.copy(alpha = if (enabled) 0.40f else 0.12f),
                shape = shape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, content = content)
    }
}

/**
 * Small frosted status pill badge (non-clickable or clickable with 48dp touch handled by caller).
 */
@Composable
fun GlassBadge(
    modifier: Modifier = Modifier,
    tint: Color = LocalLiquidGlass.current.accentPrimary,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .clip(shape)
            .background(tint.copy(alpha = 0.16f))
            .border(0.75.dp, tint.copy(alpha = 0.45f), shape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}
