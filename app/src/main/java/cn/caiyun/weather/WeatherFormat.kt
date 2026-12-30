package cn.caiyun.weather

import androidx.compose.runtime.Immutable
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

@Immutable
data class LifeTip(
    val icon: ImageVector,
    val tint: Color,
    val value: String,
    val label: String,
)

internal fun formatNumber(value: Double?): String =
    if (value != null && value.isFinite()) String.format(Locale.US, "%.1f", value) else "--"

internal fun formatPercent(fraction: Double?): String =
    if (fraction == null || !fraction.isFinite()) "--" else "${(fraction.coerceIn(0.0, 1.0) * 100).roundToInt()}%"

internal fun formatTemperature(value: Double?): String =
    if (value != null && value.isFinite()) "${value.roundToInt()}°" else "--°"

internal fun formatTemperatureValue(value: Double?): String =
    if (value != null && value.isFinite()) value.roundToInt().toString() else "--"

internal fun formatVisibility(km: Double?): String =
    if (km != null && km.isFinite()) "${km.roundToInt()} km" else "--"

internal fun formatPressure(pascal: Double?): String =
    if (pascal != null && pascal.isFinite()) "${(pascal / 100).roundToInt()} hPa" else "--"

internal fun formatRadiation(value: Double?): String =
    if (value != null && value.isFinite()) "${value.roundToInt()} W/m²" else "--"

internal fun formatWindSpeed(speed: Double?): String =
    if (speed != null && speed.isFinite()) "${formatNumber(speed)} m/s" else "--"

internal fun formatUltraviolet(current: CurrentWeather): String {
    val index = current.ultravioletIndex ?: return "--"
    val description = current.ultravioletDescription
    return if (description.isBlank()) index.toString() else "$index $description"
}

internal fun formatPm25(value: Double?): String =
    if (value != null && value.isFinite()) "${value.roundToInt()} μg/m³" else "--"

private fun windDirectionIndex(direction: Double?): Int? {
    if (direction == null || !direction.isFinite()) return null
    return ((direction % 360 + 360) % 360 / 22.5).roundToInt() % 16
}

internal fun windDirectionName(direction: Double?): String =
    windDirectionIndex(direction)?.let { windDirections[it] }.orEmpty()

internal fun windDirectionLabel(direction: Double?): String =
    windDirectionName(direction).let { if (it.isBlank()) "" else it + "风" }

private val shortWindDirections = listOf("北", "东北", "东", "东南", "南", "西南", "西", "西北")

// 8 方位短名称，用于首页毛玻璃卡片，避免长方位词（如“西北偏北风”）被截断
internal fun windDirectionShortName(direction: Double?): String {
    if (direction == null || !direction.isFinite()) return ""
    val normalized = (direction % 360 + 360) % 360
    val index = (((normalized + 22.5) / 45.0).toInt()) % 8
    return shortWindDirections[index]
}

private val beaufortThresholds = doubleArrayOf(
    0.3, 1.6, 3.4, 5.5, 8.0, 10.8, 13.9, 17.2, 20.8, 24.5, 28.5, 32.7,
)

internal fun beaufortLevel(speed: Double?): Int? {
    if (speed == null || !speed.isFinite() || speed < 0.0) return null
    var level = 0
    for (threshold in beaufortThresholds) {
        if (speed >= threshold) level++ else break
    }
    return level
}

internal fun windStrengthLabel(speed: Double?, direction: Double?): String {
    val level = beaufortLevel(speed) ?: return "--"
    val name = windDirectionShortName(direction)
    return if (name.isBlank()) "${level}级" else "${name}风${level}级"
}

internal fun gustLabel(speed: Double?): String {
    val level = beaufortLevel(speed) ?: return "阵风--"
    return "阵风${level}级"
}

internal fun windLabel(speed: Double?, direction: Double?): String {
    if (speed == null || !speed.isFinite()) return "--"
    val name = windDirectionName(direction)
    return listOf(name, formatWindSpeed(speed)).filter(String::isNotBlank).joinToString(" ")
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

/**
 * 生活指南：紫外线、舒适度取自彩云 life_index；其余按通行的气象经验规则由温湿度、风、降水、AQI 推导。
 */
internal fun lifeTips(current: CurrentWeather): List<LifeTip> {
    val temp = (current.apparentTemperature ?: current.temperature)?.takeIf { it.isFinite() }
    val rainy = current.skycon.contains("RAIN") || current.skycon.contains("STORM")
    val snowy = current.skycon.contains("SNOW")
    val clothing = when {
        temp == null -> "--"
        temp >= 28 -> "炎热"
        temp >= 24 -> "舒适"
        temp >= 18 -> "温暖"
        temp >= 12 -> "微凉"
        temp >= 6 -> "较冷"
        temp >= 0 -> "寒冷"
        else -> "严寒"
    }
    val sport = when {
        current.aqi != null && current.aqi > 200 -> "不宜"
        current.aqi != null && current.aqi > 150 -> "较不宜"
        rainy || snowy -> "不宜"
        else -> "适宜"
    }
    val fishing = when {
        current.windSpeed != null && current.windSpeed >= 8.0 -> "不宜"
        rainy || snowy -> "不宜"
        else -> "适宜"
    }
    val drying = when {
        rainy || snowy -> "不宜"
        current.humidity != null && current.humidity >= 0.85 -> "不宜"
        current.humidity != null && current.humidity >= 0.7 -> "较不宜"
        else -> "适宜"
    }
    val coldRisk = when {
        temp != null && temp <= 5 -> "易发"
        rainy || snowy -> "较易发"
        else -> "少发"
    }
    return listOf(
        LifeTip(WeatherIcons.WbSunny, Color(0xFFF9A825), current.ultravioletDescription.ifBlank { "--" }, "紫外线"),
        LifeTip(WeatherIcons.SentimentSatisfied, Color(0xFF009E6A), current.comfortDescription.ifBlank { "--" }, "舒适度"),
        LifeTip(WeatherIcons.Checkroom, Color(0xFF3F7FD1), clothing, "穿衣"),
        LifeTip(WeatherIcons.DirectionsRun, Color(0xFFEF6C00), sport, "运动"),
        LifeTip(WeatherIcons.WaterDrop, Color(0xFF2F9FD0), fishing, "钓鱼"),
        LifeTip(WeatherIcons.Umbrella, Color(0xFF8E5BD1), drying, "晾晒"),
        LifeTip(WeatherIcons.Masks, Color(0xFFD9534F), coldRisk, "感冒"),
        LifeTip(WeatherIcons.Eco, aqiLevelColor(current.aqi, false), aqiLevelLabel(current.aqi, current.aqiDescription), "空气质量"),
    )
}
