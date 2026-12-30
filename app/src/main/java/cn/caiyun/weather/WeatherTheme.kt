package cn.caiyun.weather

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF3568A8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8E8FF),
    onPrimaryContainer = Color(0xFF081D36),
    secondary = Color(0xFF497A88),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1E9EF),
    onSecondaryContainer = Color(0xFF10242A),
    tertiary = Color(0xFF71618E),
    background = Color(0xFFF5F8FC),
    surface = Color(0xFFF5F8FC),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFAACBFF),
    onPrimary = Color(0xFF102F54),
    primaryContainer = Color(0xFF244D7D),
    onPrimaryContainer = Color(0xFFD8E8FF),
    secondary = Color(0xFFA6D0DC),
    secondaryContainer = Color(0xFF2C4F59),
    tertiary = Color(0xFFD2B9F5),
    background = Color(0xFF101820),
    surface = Color(0xFF101820),
)

@Composable
fun WeatherTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, content = content)
}
