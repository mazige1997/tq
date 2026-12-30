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

// 参考彩云天气主色（绿色强调色）与中性表面色板
private val LightColors = lightColorScheme(
    primary = Color(0xFF009E6A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC4F2DF),
    onPrimaryContainer = Color(0xFF002117),
    secondary = Color(0xFF4B635A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCEE9DF),
    onSecondaryContainer = Color(0xFF072018),
    tertiary = Color(0xFF3F6374),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC2E8FC),
    onTertiaryContainer = Color(0xFF001F2A),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF5F7F6),
    onBackground = Color(0xFF171D1B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF171D1B),
    surfaceVariant = Color(0xFFDBE5E0),
    onSurfaceVariant = Color(0xFF3F4945),
    outline = Color(0xFF6F7975),
    outlineVariant = Color(0xFFBFC9C4),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF2C3230),
    inverseOnSurface = Color(0xFFEDF1EE),
    inversePrimary = Color(0xFF7ADBB5),
    surfaceDim = Color(0xFFD5DBD8),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F4F2),
    surfaceContainer = Color(0xFFEBEFED),
    surfaceContainerHigh = Color(0xFFE5EAE7),
    surfaceContainerHighest = Color(0xFFDFE4E1),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7ADBB5),
    onPrimary = Color(0xFF003826),
    primaryContainer = Color(0xFF00513A),
    onPrimaryContainer = Color(0xFFC4F2DF),
    secondary = Color(0xFFB2CCC1),
    onSecondary = Color(0xFF1E352C),
    secondaryContainer = Color(0xFF344C42),
    onSecondaryContainer = Color(0xFFCEE9DF),
    tertiary = Color(0xFFA7CBDE),
    onTertiary = Color(0xFF0B3545),
    tertiaryContainer = Color(0xFF274C5C),
    onTertiaryContainer = Color(0xFFC2E8FC),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0F1412),
    onBackground = Color(0xFFDFE4E0),
    surface = Color(0xFF121815),
    onSurface = Color(0xFFDFE4E0),
    surfaceVariant = Color(0xFF3F4945),
    onSurfaceVariant = Color(0xFFBFC9C4),
    outline = Color(0xFF89938F),
    outlineVariant = Color(0xFF3F4945),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFDFE4E0),
    inverseOnSurface = Color(0xFF2C3230),
    inversePrimary = Color(0xFF009E6A),
    surfaceDim = Color(0xFF0F1412),
    surfaceBright = Color(0xFF353B38),
    surfaceContainerLowest = Color(0xFF0A0F0D),
    surfaceContainerLow = Color(0xFF171D1A),
    surfaceContainer = Color(0xFF1B211E),
    surfaceContainerHigh = Color(0xFF252B28),
    surfaceContainerHighest = Color(0xFF303633),
)

private val WeatherShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

/**
 * 窗口尺寸驱动的布局参数（借鉴 adaptive-apps-samples 的做法：按 WindowSizeClass 断点
 * 生成一份不可变快照，通过 CompositionLocal 下发，避免在各处重复写断点判断）。
 */
@Immutable
data class WeatherLayout(
    val columns: Int,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val cardSpacing: Dp,
    val cardPadding: Dp,
    val maxContentWidth: Dp,
    val isCompact: Boolean,
)

private val CompactLayout = WeatherLayout(
    columns = 1,
    horizontalPadding = 14.dp,
    verticalPadding = 10.dp,
    cardSpacing = 12.dp,
    cardPadding = 16.dp,
    maxContentWidth = 600.dp,
    isCompact = true,
)

private val MediumLayout = WeatherLayout(
    columns = 2,
    horizontalPadding = 20.dp,
    verticalPadding = 14.dp,
    cardSpacing = 14.dp,
    cardPadding = 18.dp,
    maxContentWidth = 1120.dp,
    isCompact = false,
)

private val ExpandedLayout = WeatherLayout(
    columns = 2,
    horizontalPadding = 28.dp,
    verticalPadding = 18.dp,
    cardSpacing = 16.dp,
    cardPadding = 20.dp,
    maxContentWidth = 1280.dp,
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

/**
 * 天气条件驱动的全屏背景渐变（顶部深、底部浅），参考彩云天气按天气现象切换配色的做法。
 */
fun weatherBackdrop(skycon: String, dark: Boolean): List<Color> = when {
    skycon.contains("THUNDER") || skycon.contains("STORM") ->
        if (dark) listOf(Color(0xFF161226), Color(0xFF2B2445), Color(0xFF463C66))
        else listOf(Color(0xFF1F1A33), Color(0xFF3C355C), Color(0xFF645A8B))

    skycon.contains("RAIN") ->
        if (dark) listOf(Color(0xFF16222E), Color(0xFF2A3E51), Color(0xFF4B6478))
        else listOf(Color(0xFF2A3D4F), Color(0xFF4C6A82), Color(0xFF86A1B3))

    skycon.contains("SNOW") ->
        if (dark) listOf(Color(0xFF1D2E40), Color(0xFF364F66), Color(0xFF5C7A92))
        else listOf(Color(0xFF36536E), Color(0xFF688CA7), Color(0xFFAFC7D8))

    skycon.contains("HAZE") || skycon.contains("FOG") || skycon.contains("DUST") || skycon.contains("SAND") ->
        if (dark) listOf(Color(0xFF2B2622), Color(0xFF4E443B), Color(0xFF6E6253))
        else listOf(Color(0xFF6A5A49), Color(0xFF92806C), Color(0xFFBFB19E))

    skycon.contains("WIND") ->
        if (dark) listOf(Color(0xFF163037), Color(0xFF2E5158), Color(0xFF51777E))
        else listOf(Color(0xFF2A525B), Color(0xFF58858D), Color(0xFF96B8BE))

    skycon == "CLEAR_NIGHT" ->
        if (dark) listOf(Color(0xFF0A1224), Color(0xFF16223D), Color(0xFF283A5E))
        else listOf(Color(0xFF101A33), Color(0xFF1F3054), Color(0xFF38507A))

    skycon.contains("PARTLY_CLOUDY") ->
        if (skycon.contains("NIGHT")) {
            if (dark) listOf(Color(0xFF0D1626), Color(0xFF1C2A44), Color(0xFF324663))
            else listOf(Color(0xFF141F36), Color(0xFF283A5E), Color(0xFF4A5F85))
        } else {
            if (dark) listOf(Color(0xFF142F49), Color(0xFF274C6D), Color(0xFF437295))
            else listOf(Color(0xFF2C5E8C), Color(0xFF5E8DB8), Color(0xFF9DBDD9))
        }

    skycon == "CLEAR_DAY" ->
        if (dark) listOf(Color(0xFF0E2C4E), Color(0xFF1C4A7A), Color(0xFF2F6BA6))
        else listOf(Color(0xFF1F5FA8), Color(0xFF4A8BCB), Color(0xFF8ABDE8))

    skycon.contains("CLOUD") ->
        if (dark) listOf(Color(0xFF232C35), Color(0xFF3A4651), Color(0xFF5B6A76))
        else listOf(Color(0xFF3E4E5C), Color(0xFF6B7C8B), Color(0xFFA7B5C1))

    else ->
        if (dark) listOf(Color(0xFF1A2C3F), Color(0xFF334F68), Color(0xFF557490))
        else listOf(Color(0xFF375A7E), Color(0xFF688FAF), Color(0xFFA6C1D5))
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
