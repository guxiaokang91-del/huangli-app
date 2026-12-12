package com.example.huangli.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import com.example.huangli.domain.model.AppThemeMode

private val LightColors = lightColorScheme(
    primary = Vermilion,
    onPrimary = Color.White,
    primaryContainer = VermilionSoft,
    onPrimaryContainer = VermilionDark,
    secondary = Jade,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E4CE),
    onSecondaryContainer = Color(0xFF5A2E25),
    tertiary = Gold,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF7EBD4),
    onTertiaryContainer = Color(0xFF6B4D1B),
    background = Paper,
    onBackground = Ink,
    surface = Color(0xFFFFFBF4),
    onSurface = Ink,
    surfaceTint = Color.Transparent,
    surfaceVariant = PaperDeep,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFBF4),
    surfaceContainer = Color(0xFFF7EFE1),
    surfaceContainerHigh = Color(0xFFF2E6D3),
    surfaceContainerHighest = Color(0xFFEBDEC8),
    outline = Color(0xFFC9BBAA),
    outlineVariant = Color(0xFFE5D8C5),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB4AA),
    onPrimary = Color(0xFF650B08),
    primaryContainer = VermilionDark,
    onPrimaryContainer = Color(0xFFFFDAD5),
    secondary = Color(0xFF9FD4BF),
    onSecondary = Color(0xFF0E372B),
    secondaryContainer = Color(0xFF46322C),
    onSecondaryContainer = Color(0xFFFFDFC4),
    tertiary = Color(0xFFE6C17A),
    onTertiary = Color(0xFF3E2D08),
    tertiaryContainer = Color(0xFF483A22),
    onTertiaryContainer = Color(0xFFF6DCA0),
    background = NightPaper,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceTint = Color.Transparent,
    surfaceVariant = Color(0xFF3A322F),
    onSurfaceVariant = Color(0xFFD8C4BA),
    surfaceContainerLowest = Color(0xFF181514),
    surfaceContainerLow = Color(0xFF221E1C),
    surfaceContainer = Color(0xFF2C2624),
    surfaceContainerHigh = Color(0xFF362F2C),
    surfaceContainerHighest = Color(0xFF413935),
    outline = Color(0xFF6E5E57),
    outlineVariant = Color(0xFF463C38),
)

@Composable
fun HuangliTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    largeText: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density,
            fontScale = density.fontScale * if (largeText) 1.12f else 1f,
        ),
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = HuangliTypography,
            content = content,
        )
    }
}
