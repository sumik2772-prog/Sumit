package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemePreset
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor

private val SaffronLightScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = Color.White,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = OnSaffronContainer,
    secondary = HerbGreen,
    onSecondary = Color.White,
    secondaryContainer = HerbGreenContainer,
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = UpiCobalt,
    onTertiary = Color.White,
    tertiaryContainer = UpiCobaltContainer,
    onTertiaryContainer = Color(0xFF1E40AF),
    background = WarmIvoryBackground,
    onBackground = EspressoInk,
    surface = WarmCardSurface,
    onSurface = EspressoInk,
    surfaceVariant = WarmSandSurface,
    onSurfaceVariant = StoneMuted,
    outline = SubtleOutline,
    outlineVariant = Color(0xFFF3EDE6),
    error = ChiliRed,
    onError = Color.White,
    errorContainer = ChiliRedContainer,
    onErrorContainer = Color(0xFF991B1B)
)

private val EmeraldLightScheme = lightColorScheme(
    primary = Color(0xFF059669),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF065F46),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF075985),
    tertiary = SaffronPrimary,
    onTertiary = Color.White,
    tertiaryContainer = SaffronContainer,
    onTertiaryContainer = OnSaffronContainer,
    background = Color(0xFFF8FFFC),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFECFDF5),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFD1E7DD),
    outlineVariant = Color(0xFFE2F5EC),
    error = ChiliRed,
    onError = Color.White,
    errorContainer = ChiliRedContainer,
    onErrorContainer = Color(0xFF991B1B)
)

private val RoyalBlueLightScheme = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E40AF),
    secondary = HerbGreen,
    onSecondary = Color.White,
    secondaryContainer = HerbGreenContainer,
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = HoneyAmber,
    onTertiary = Color.White,
    tertiaryContainer = HoneyAmberContainer,
    onTertiaryContainer = Color(0xFF92400E),
    background = Color(0xFFF8FAFF),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEFF6FF),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFD9E2F3),
    outlineVariant = Color(0xFFEAF0FB),
    error = ChiliRed,
    onError = Color.White,
    errorContainer = ChiliRedContainer,
    onErrorContainer = Color(0xFF991B1B)
)

private val RoseBerryLightScheme = lightColorScheme(
    primary = Color(0xFFE11D48),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4E6),
    onPrimaryContainer = Color(0xFF9F1239),
    secondary = Color(0xFF7C3AED),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF5B21B6),
    tertiary = HerbGreen,
    onTertiary = Color.White,
    tertiaryContainer = HerbGreenContainer,
    onTertiaryContainer = Color(0xFF065F46),
    background = Color(0xFFFFFAFB),
    onBackground = Color(0xFF1F2937),
    surface = Color.White,
    onSurface = Color(0xFF1F2937),
    surfaceVariant = Color(0xFFFFF1F2),
    onSurfaceVariant = Color(0xFF6B7280),
    outline = Color(0xFFF5D0D6),
    outlineVariant = Color(0xFFFCE7EA),
    error = ChiliRed,
    onError = Color.White,
    errorContainer = ChiliRedContainer,
    onErrorContainer = Color(0xFF991B1B)
)

private val MidnightDarkScheme = darkColorScheme(
    primary = Color(0xFFFF7A3D),
    onPrimary = Color(0xFF1F1108),
    primaryContainer = Color(0xFF4B210B),
    onPrimaryContainer = Color(0xFFFFD6C2),
    secondary = Color(0xFF34D399),
    onSecondary = Color(0xFF052E1E),
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = Color(0xFF60A5FA),
    onTertiary = Color(0xFF0B1F3A),
    tertiaryContainer = Color(0xFF1E3A8A),
    onTertiaryContainer = Color(0xFFDBEAFE),
    background = Color(0xFF0F172A),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF1E293B),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF283548),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF293548),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

fun colorSchemeFor(preset: AppThemePreset): ColorScheme = when (preset) {
    AppThemePreset.SAFFRON_LIGHT -> SaffronLightScheme
    AppThemePreset.EMERALD_LIGHT -> EmeraldLightScheme
    AppThemePreset.ROYAL_BLUE_LIGHT -> RoyalBlueLightScheme
    AppThemePreset.ROSE_BERRY_LIGHT -> RoseBerryLightScheme
    AppThemePreset.MIDNIGHT_DARK -> MidnightDarkScheme
}

val SrgoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SrgoTheme(
    themePreset: AppThemePreset = AppThemePreset.SAFFRON_LIGHT,
    language: AppLanguage = AppLanguage.HINDI,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalAppStrings provides stringsFor(language)) {
        MaterialTheme(
            colorScheme = colorSchemeFor(themePreset),
            typography = SrgoTypography,
            shapes = SrgoShapes,
            content = content
        )
    }
}
