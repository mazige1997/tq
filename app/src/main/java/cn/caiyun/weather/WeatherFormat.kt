package cn.caiyun.weather

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val windDirections = listOf(
    "北", "东北偏北", "东北", "东北偏东", "东", "东南偏东", "东南", "东南偏南",
    "南", "西南偏南", "西南", "西南偏西", "西", "西北偏西", "西北", "西北偏北",
)

private val clockFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())

internal fun formatNumber(value: Double?): String =
    if (value != null && value.isFinite()) String.format(Locale.US, "%.1f", value) else "--"

internal fun formatPercent(fraction: Double?): String =
    if (fraction == null || !fraction.isFinite()) "--" else "${(fraction.coerceIn(0.0, 1.0) * 100).roundToInt()}%"

internal fun formatTemperature(value: Double?): String =
    if (value != null && value.isFinite()) "${value.roundToInt()}°" else "--°"

internal fun formatVisibility(km: Double?): String =
    if (km != null && km.isFinite()) "${km.roundToInt()} km" else "--"

internal fun formatPressure(pascal: Double?): String =
    if (pascal != null && pascal.isFinite()) "${(pascal / 100).roundToInt()} hPa" else "--"

internal fun formatWindSpeed(speed: Double?): String =
    if (speed != null && speed.isFinite()) "${formatNumber(speed)} m/s" else "--"

internal fun formatUltraviolet(current: CurrentWeather): String {
    val index = current.ultravioletIndex ?: return "--"
    val description = current.ultravioletDescription
    return if (description.isBlank()) index.toString() else "$index $description"
}

internal fun formatPm25(value: Double?): String =
    if (value != null && value.isFinite()) "${value.roundToInt()} μg/m³" else "--"

internal fun windDirectionLabel(direction: Double?): String {
    if (direction == null || !direction.isFinite()) return ""
    return windDirections[((direction % 360 + 360) % 360 / 22.5).roundToInt() % 16] + "风"
}

internal fun windLabel(speed: Double?, direction: Double?): String {
    if (speed == null || !speed.isFinite()) return "--"
    val directionText = if (direction != null && direction.isFinite()) {
        windDirections[((direction % 360 + 360) % 360 / 22.5).roundToInt() % 16]
    } else {
        ""
    }
    return listOf(directionText, formatWindSpeed(speed)).filter(String::isNotBlank).joinToString(" ")
}

internal fun formatClock(timestamp: Long): String =
    Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).format(clockFormatter)

internal fun aqiLevelLabel(aqi: Double?, fallback: String): String = fallback.ifBlank {
    when {
        aqi == null || !aqi.isFinite() -> "未知"
        aqi <= 50 -> "优"
        aqi <= 100 -> "良"
        aqi <= 150 -> "轻度污染"
        aqi <= 200 -> "中度污染"
        aqi <= 300 -> "重度污染"
        else -> "严重污染"
    }
}

internal fun aqiLevelColor(aqi: Double?, darkTheme: Boolean): Color {
    val level = when {
        aqi == null || !aqi.isFinite() -> 0
        aqi <= 50 -> 1
        aqi <= 100 -> 2
        aqi <= 150 -> 3
        aqi <= 200 -> 4
        else -> 5
    }
    return if (darkTheme) {
        listOf(
            Color(0xFF9AA5B1), Color(0xFF81C784), Color(0xFFFFD54F),
            Color(0xFFFFB74D), Color(0xFFE57373), Color(0xFFBA68C8),
        )[level]
    } else {
        listOf(
            Color(0xFF607D8B), Color(0xFF43A047), Color(0xFFF9A825),
            Color(0xFFEF6C00), Color(0xFFE53935), Color(0xFF8E24AA),
        )[level]
    }
}

internal fun skyconIcon(skycon: String): ImageVector = when {
    skycon.contains("THUNDER") || skycon.contains("STORM") -> WeatherIcons.FlashOn
    skycon.contains("RAIN") -> WeatherIcons.WaterDrop
    skycon.contains("SNOW") -> WeatherIcons.AcUnit
    skycon.contains("HAZE") || skycon.contains("FOG") || skycon.contains("DUST") || skycon.contains("SAND") -> WeatherIcons.BlurOn
    skycon.contains("WIND") -> WeatherIcons.Air
    skycon == "CLEAR_DAY" || skycon == "CLEAR_NIGHT" -> WeatherIcons.WbSunny
    else -> WeatherIcons.Cloud
}
