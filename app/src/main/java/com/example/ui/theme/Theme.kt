package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkOnEmerald,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = DarkOnEmeraldContainer,
    secondary = DarkGoldSecondary,
    onSecondary = DarkOnGold,
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = DarkOnGoldContainer,
    tertiary = DarkEmeraldPrimary,
    background = DarkForestBackground,
    onBackground = DarkInk,
    surface = DarkPineSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkPineSurfaceVariant,
    onSurfaceVariant = DarkMutedInk,
    surfaceContainerLow = DarkPineSurface,
    surfaceContainer = DarkPineSurfaceVariant,
    outline = DarkOutline,
    error = DarkCrimsonError,
    errorContainer = DarkCrimsonContainer,
    onErrorContainer = DarkOnCrimsonContainer
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmerald,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = GoldSecondary,
    onSecondary = OnGold,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = SageTertiary,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = OnSageContainer,
    background = WarmCreamBackground,
    onBackground = SlateInk,
    surface = CrispIvorySurface,
    onSurface = SlateInk,
    surfaceVariant = AlabasterSurfaceVariant,
    onSurfaceVariant = MutedSlateInk,
    surfaceContainerLow = WarmSurfaceContainer,
    surfaceContainer = AlabasterSurfaceVariant,
    outline = WarmOutline,
    error = CrimsonError,
    onError = OnCrimsonError,
    errorContainer = CrimsonErrorContainer,
    onErrorContainer = OnCrimsonErrorContainer
)

val NuShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NuCgpaTheme(
    language: AppLanguage = AppLanguage.BANGLA,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val typography = buildAppTypography(language)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = NuShapes,
        content = content
    )
}
