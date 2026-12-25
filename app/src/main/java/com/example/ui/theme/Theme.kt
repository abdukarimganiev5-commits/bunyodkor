package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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

@Immutable
data class SemanticColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val danger: Color,
    val onDanger: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val brandNavy: Color,
    val onBrandNavy: Color,
)

private val LightSemanticColors = SemanticColors(
    success = EmeraldDark,
    onSuccess = Color.White,
    successContainer = EmeraldContainer,
    onSuccessContainer = OnEmeraldContainer,
    warning = AmberDark,
    onWarning = Color.White,
    warningContainer = AmberContainer,
    onWarningContainer = OnAmberContainer,
    danger = CrimsonDanger,
    onDanger = Color.White,
    dangerContainer = CrimsonContainer,
    onDangerContainer = OnCrimsonContainer,
    brandNavy = SlateNavy,
    onBrandNavy = Color.White,
)

private val DarkSemanticColors = SemanticColors(
    success = EmeraldSuccess,
    onSuccess = Color(0xFF002114),
    successContainer = Color(0xFF064E3B),
    onSuccessContainer = Color(0xFFA7F3D0),
    warning = AmberAccent,
    onWarning = Color(0xFF2B1800),
    warningContainer = Color(0xFF5C3A06),
    onWarningContainer = Color(0xFFFDE68A),
    danger = Color(0xFFF87171),
    onDanger = Color(0xFF450A0A),
    dangerContainer = Color(0xFF5C1515),
    onDangerContainer = Color(0xFFFECACA),
    brandNavy = Color(0xFF1A2333),
    onBrandNavy = Color.White,
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = SlateNavy,
    onSecondary = Color.White,
    secondaryContainer = SlateNavyContainer,
    onSecondaryContainer = SlateNavy,
    tertiary = AmberAccent,
    onTertiary = Color(0xFF231600),
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = OnAmberContainer,
    error = CrimsonDanger,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = OnCrimsonContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltLight,
    onPrimary = Color(0xFF0A245C),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF94A3B8),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF253247),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = AmberAccent,
    onTertiary = Color(0xFF2B1800),
    tertiaryContainer = Color(0xFF5C3A06),
    onTertiaryContainer = Color(0xFFFDE68A),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF5C1515),
    onErrorContainer = Color(0xFFFECACA),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
)

val ArendaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ArendaProTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ArendaTypography,
            shapes = ArendaShapes,
            content = content,
        )
    }
}

object ArendaTheme {
    val semantic: SemanticColors
        @Composable get() = LocalSemanticColors.current
}
