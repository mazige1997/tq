package cn.caiyun.weather

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass

private val LightColors = lightColorScheme(
    primary = Color(0xFF3568A8),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD8E8FF),
    onPrimaryContainer = Color(0xFF081D36),
    secondary = Color(0xFF497A88),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD1E9EF),
    onSecondaryContainer = Color(0xFF10242A),
    tertiary = Color(0xFF6B5B8E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEADDFF),
    onTertiaryContainer = Color(0xFF261A3E),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF5F8FC),
    onBackground = Color(0xFF191C20),
    surface = Color(0xFFF5F8FC),
    onSurface = Color(0xFF191C20),
    surfaceVariant = Color(0xFFDDE3EA),
    onSurfaceVariant = Color(0xFF41474D),
    outline = Color(0xFF71787E),
    outlineVariant = Color(0xFFC1C7CE),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF2E3135),
    inverseOnSurface = Color(0xFFEFF0F4),
    inversePrimary = Color(0xFFA4C9FF),
    surfaceDim = Color(0xFFD5DAE0),
    surfaceBright = Color(0xFFF5F8FC),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF3F9),
    surfaceContainer = Color(0xFFE9EEF4),
    surfaceContainerHigh = Color(0xFFE3E8EE),
    surfaceContainerHighest = Color(0xFFDDE3E9),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA4C9FF),
    onPrimary = Color(0xFF00315C),
    primaryContainer = Color(0xFF14497A),
    onPrimaryContainer = Color(0xFFD8E8FF),
    secondary = Color(0xFFA6CEDB),
    onSecondary = Color(0xFF0B343F),
    secondaryContainer = Color(0xFF2C4F59),
    onSecondaryContainer = Color(0xFFD1E9EF),
    tertiary = Color(0xFFD3BBF7),
    onTertiary = Color(0xFF3A2C53),
    tertiaryContainer = Color(0xFF4D3F67),
    onTertiaryContainer = Color(0xFFEADDFF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF101418),
    onBackground = Color(0xFFE1E2E6),
    surface = Color(0xFF101418),
    onSurface = Color(0xFFE1E2E6),
    surfaceVariant = Color(0xFF41474D),
    onSurfaceVariant = Color(0xFFC1C7CE),
    outline = Color(0xFF8B9198),
    outlineVariant = Color(0xFF41474D),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE1E2E6),
    inverseOnSurface = Color(0xFF2E3135),
    inversePrimary = Color(0xFF3568A8),
    surfaceDim = Color(0xFF101418),
    surfaceBright = Color(0xFF36393E),
    surfaceContainerLowest = Color(0xFF0B0E12),
    surfaceContainerLow = Color(0xFF191C20),
    surfaceContainer = Color(0xFF1D2024),
    surfaceContainerHigh = Color(0xFF272A2F),
    surfaceContainerHighest = Color(0xFF32353A),
)

private val WeatherShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * Window-size driven dimensions, borrowed from the adaptive samples: one immutable snapshot per
 * window size class instead of scattering breakpoints across composables.
 */
@Immutable
data class WeatherLayout(
    val columns: Int,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val cardSpacing: Dp,
    val cardPadding: Dp,
    val metricColumns: Int,
    val maxContentWidth: Dp,
    val isCompact: Boolean,
)

private val CompactLayout = WeatherLayout(
    columns = 1,
    horizontalPadding = 12.dp,
    verticalPadding = 12.dp,
    cardSpacing = 12.dp,
    cardPadding = 18.dp,
    metricColumns = 2,
    maxContentWidth = 1120.dp,
    isCompact = true,
)

private val MediumLayout = WeatherLayout(
    columns = 2,
    horizontalPadding = 20.dp,
    verticalPadding = 16.dp,
    cardSpacing = 16.dp,
    cardPadding = 20.dp,
    metricColumns = 3,
    maxContentWidth = 1120.dp,
    isCompact = false,
)

private val ExpandedLayout = WeatherLayout(
    columns = 3,
    horizontalPadding = 24.dp,
    verticalPadding = 20.dp,
    cardSpacing = 20.dp,
    cardPadding = 24.dp,
    metricColumns = 3,
    maxContentWidth = 1200.dp,
    isCompact = false,
)

val LocalWeatherLayout = staticCompositionLocalOf { CompactLayout }

@Composable
fun rememberWeatherLayout(): WeatherLayout {
    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    return remember(windowSizeClass) {
        when {
            windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> ExpandedLayout
            windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> MediumLayout
            else -> CompactLayout
        }
    }
}

@Composable
fun WeatherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)

        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        shapes = WeatherShapes,
        content = content,
    )
}
