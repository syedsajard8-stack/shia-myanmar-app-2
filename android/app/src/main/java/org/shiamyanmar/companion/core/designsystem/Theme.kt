package org.shiamyanmar.companion.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import org.shiamyanmar.companion.core.localization.AppLanguage
import org.shiamyanmar.companion.domain.model.AppThemeMode

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = CleanWhite,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDark,
    secondary = HighlightGold,
    onSecondary = CleanWhite,
    secondaryContainer = WarmAmberSoft,
    onSecondaryContainer = HighlightOrange,
    tertiary = HighlightOrange,
    background = CleanWhite,
    onBackground = TextPrimaryLight,
    surface = CleanWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SoftOffWhite,
    onSurfaceVariant = TextSecondaryLight,
    outline = HairlineLight
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldLightAccent,
    onPrimary = SlateDeep,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = EmeraldSoft,
    secondary = HighlightAmber,
    onSecondary = SlateDeep,
    tertiary = HighlightOrange,
    background = SlateDeep,
    onBackground = TextPrimaryDark,
    surface = SlatePanel,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlatePanel,
    onSurfaceVariant = TextSecondaryDark,
    outline = SlateBorder
)

@Composable
fun ShiaMyanmarTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ShiaMyanmarTypography,
            shapes = ShiaMyanmarShapes,
            content = content
        )
    }
}
