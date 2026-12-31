package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppearanceMode(val label: String, val subtitle: String) {
    VOID_BLACK("Crystal Void", "Deep obsidian & electric blue edges"),
    MIDNIGHT_GLASS("Midnight Navy", "Layered sapphire crystal depth"),
    FROST_LIGHT("Frost Crystal", "High-clarity daylight ice glass"),
}

enum class AccentPreset(
    val label: String,
    val primary: Color,
    val bright: Color,
    val deep: Color,
) {
    ELECTRIC_BLUE("Crystal Blue", ElectricBlue, ElectricBlueBright, ElectricBlueDeep),
    ICE_CYAN("Ice Cyan", IceCyan, IceCyanBright, IceCyanDeep),
    NEBULA_INDIGO("Prism Indigo", NebulaIndigo, NebulaIndigoBright, NebulaIndigoDeep),
    SILVER_FROST("Silver Quartz", SilverFrost, SilverFrostBright, SilverFrostDeep),
}

@Immutable
data class LiquidGlassTokens(
    val isDark: Boolean,
    val mode: AppearanceMode,
    val accent: AccentPreset,
    val backdrop: Color,
    val glassFill: Color,
    val glassFillStrong: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val specularSheen: Color,
    val refractionCyan: Color,
    val accentGlow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val divider: Color,
    val userBubbleFill: Color,
    val userBubbleBorder: Color,
    val glassIntensity: Float,
    val ambientGlowEnabled: Boolean,
    val reduceMotion: Boolean,
)

val LocalLiquidGlass = staticCompositionLocalOf {
    LiquidGlassTokens(
        isDark = true,
        mode = AppearanceMode.VOID_BLACK,
        accent = AccentPreset.ELECTRIC_BLUE,
        backdrop = ObsidianVoid,
        glassFill = GlassFillDark,
        glassFillStrong = GlassFillElevated,
        glassBorderTop = GlassBorderDark,
        glassBorderBottom = GlassBorderSoft,
        specularSheen = GlassHighlight,
        refractionCyan = CrystalCyan,
        accentGlow = ElectricBlue.copy(alpha = 0.28f),
        textPrimary = TextPrimaryDark,
        textSecondary = TextSecondaryDark,
        textTertiary = TextTertiaryDark,
        divider = Color(0x1E5AE8FF),
        userBubbleFill = ElectricBlue.copy(alpha = 0.18f),
        userBubbleBorder = ElectricBlueBright.copy(alpha = 0.56f),
        glassIntensity = 0.85f,
        ambientGlowEnabled = true,
        reduceMotion = false,
    )
}

val CubeXShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun CubeXTheme(
    appearanceMode: AppearanceMode = AppearanceMode.VOID_BLACK,
    accentPreset: AccentPreset = AccentPreset.ELECTRIC_BLUE,
    glassIntensity: Float = 0.85f,
    ambientGlowEnabled: Boolean = true,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val clampedIntensity = glassIntensity.coerceIn(0.3f, 1.0f)
    val isDark = appearanceMode != AppearanceMode.FROST_LIGHT

    val tokens = if (isDark) {
        val baseBackdrop = if (appearanceMode == AppearanceMode.MIDNIGHT_GLASS) {
            MidnightBackdrop
        } else {
            ObsidianVoid
        }
        val baseFill = if (appearanceMode == AppearanceMode.MIDNIGHT_GLASS) {
            Color(0xFF0A1D42).copy(alpha = 0.34f * clampedIntensity + 0.12f)
        } else {
            Color(0xFF07142C).copy(alpha = 0.40f * clampedIntensity + 0.10f)
        }
        val baseStrong = if (appearanceMode == AppearanceMode.MIDNIGHT_GLASS) {
            Color(0xFF0D2754).copy(alpha = 0.50f * clampedIntensity + 0.18f)
        } else {
            Color(0xFF0A1C3B).copy(alpha = 0.58f * clampedIntensity + 0.16f)
        }
        LiquidGlassTokens(
            isDark = true,
            mode = appearanceMode,
            accent = accentPreset,
            backdrop = baseBackdrop,
            glassFill = baseFill,
            glassFillStrong = baseStrong,
            glassBorderTop = accentPreset.bright.copy(alpha = 0.34f * clampedIntensity + 0.08f),
            glassBorderBottom = accentPreset.primary.copy(alpha = 0.18f * clampedIntensity),
            specularSheen = Color(0xFFB6F4FF).copy(alpha = 0.10f * clampedIntensity),
            refractionCyan = CrystalCyan.copy(alpha = 0.24f * clampedIntensity),
            accentGlow = accentPreset.primary.copy(alpha = 0.26f),
            textPrimary = TextPrimaryDark,
            textSecondary = TextSecondaryDark,
            textTertiary = TextTertiaryDark,
            divider = accentPreset.bright.copy(alpha = 0.11f),
            userBubbleFill = accentPreset.primary.copy(alpha = 0.19f),
            userBubbleBorder = accentPreset.bright.copy(alpha = 0.52f * clampedIntensity),
            glassIntensity = clampedIntensity,
            ambientGlowEnabled = ambientGlowEnabled,
            reduceMotion = reduceMotion,
        )
    } else {
        LiquidGlassTokens(
            isDark = false,
            mode = appearanceMode,
            accent = accentPreset,
            backdrop = FrostBackground,
            glassFill = Color.White.copy(alpha = 0.72f * clampedIntensity + 0.10f),
            glassFillStrong = Color.White.copy(alpha = 0.90f),
            glassBorderTop = Color.White.copy(alpha = 0.95f),
            glassBorderBottom = accentPreset.primary.copy(alpha = 0.26f),
            specularSheen = Color.White.copy(alpha = 0.65f),
            refractionCyan = accentPreset.bright.copy(alpha = 0.35f),
            accentGlow = accentPreset.primary.copy(alpha = 0.16f),
            textPrimary = FrostTextPrimary,
            textSecondary = FrostTextSecondary,
            textTertiary = FrostTextTertiary,
            divider = Color(0x1E0A2F5C),
            userBubbleFill = accentPreset.primary.copy(alpha = 0.14f),
            userBubbleBorder = accentPreset.primary.copy(alpha = 0.44f),
            glassIntensity = clampedIntensity,
            ambientGlowEnabled = ambientGlowEnabled,
            reduceMotion = reduceMotion,
        )
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accentPreset.primary,
            onPrimary = ObsidianVoid,
            primaryContainer = accentPreset.deep.copy(alpha = 0.60f),
            onPrimaryContainer = accentPreset.bright,
            secondary = accentPreset.bright,
            onSecondary = ObsidianVoid,
            background = tokens.backdrop,
            onBackground = tokens.textPrimary,
            surface = if (appearanceMode == AppearanceMode.MIDNIGHT_GLASS) MidnightSurface else ObsidianSurface,
            onSurface = tokens.textPrimary,
            surfaceVariant = ObsidianElevated,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.glassBorderTop,
            outlineVariant = tokens.divider,
            error = StatusError,
            onError = Color.White,
        )
    } else {
        lightColorScheme(
            primary = accentPreset.primary,
            onPrimary = Color.White,
            primaryContainer = accentPreset.primary.copy(alpha = 0.16f),
            onPrimaryContainer = accentPreset.deep,
            secondary = accentPreset.deep,
            onSecondary = Color.White,
            background = FrostBackground,
            onBackground = FrostTextPrimary,
            surface = FrostSurface,
            onSurface = FrostTextPrimary,
            surfaceVariant = FrostElevated,
            onSurfaceVariant = FrostTextSecondary,
            outline = FrostBorder,
            outlineVariant = tokens.divider,
            error = StatusError,
            onError = Color.White,
        )
    }

    CompositionLocalProvider(LocalLiquidGlass provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CubeXTypography,
            shapes = CubeXShapes,
            content = content,
        )
    }
}
