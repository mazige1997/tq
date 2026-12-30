package cn.caiyun.weather

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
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

internal fun formatUltraviolet(current: CurrentWeather): String {
    val index = current.ultravioletIndex ?: return "--"
    val description = current.ultravioletDescription
    return if (description.isBlank()) index.toString() else "$index $description"
}

internal fun formatPm25(value: Double?): String =
    if (value != null && value.isFinite()) "${value.roundToInt()} μg/m³" else "--"

internal fun windLabel(speed: Double?, direction: Double?): String {
    if (speed == null || !speed.isFinite()) return "--"
    val directionText = if (direction != null && direction.isFinite()) {
        windDirections[((direction % 360 + 360) % 360 / 22.5).roundToInt() % 16]
    } else {
        ""
    }
    return listOf(directionText, "${formatNumber(speed)} m/s").filter(String::isNotBlank).joinToString(" ")
}

internal fun formatClock(timestamp: Long): String =
    Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).format(clockFormatter)

internal fun skyconIcon(skycon: String): ImageVector = when {
    skycon.contains("THUNDER") || skycon.contains("STORM") -> Icons.Filled.FlashOn
    skycon.contains("RAIN") -> Icons.Filled.WaterDrop
    skycon.contains("SNOW") -> Icons.Filled.AcUnit
    skycon.contains("HAZE") || skycon.contains("FOG") || skycon.contains("DUST") || skycon.contains("SAND") -> Icons.Filled.BlurOn
    skycon.contains("WIND") -> Icons.Filled.Air
    skycon == "CLEAR_DAY" || skycon == "CLEAR_NIGHT" -> Icons.Filled.WbSunny
    else -> Icons.Filled.Cloud
}
