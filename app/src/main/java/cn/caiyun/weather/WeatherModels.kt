package cn.caiyun.weather

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@Immutable
data class CurrentWeather(
    val skycon: String,
    val condition: String,
    val temperature: Double?,
    val apparentTemperature: Double?,
    val humidity: Double?,
    val cloudrate: Double?,
    val windSpeed: Double?,
    val windDirection: Double?,
    val gust: Double?,
    val dewpoint: Double?,
    val visibility: Double?,
    val pressure: Double?,
    val dswrf: Double?,
    val aqi: Double?,
    val aqiDescription: String,
    val pm25: Double?,
    val pm10: Double?,
    val ultravioletIndex: Int?,
    val ultravioletDescription: String,
    val comfortDescription: String,
)

@Immutable
data class MinutelyInfo(
    val description: String,
    val maxProbability: Double,
    val probabilities: List<Double>,
    val precipitation: List<Double>,
) {
    val hasPrecipitation: Boolean
        get() = maxProbability > 0.0 || precipitation.any { it > 0.0 }
}

@Immutable
data class HourlyForecast(
    val timeLabel: String,
    val timestampMillis: Long?,
    val temperature: Double?,
    val skycon: String,
    val precipitationProbability: Double?,
    val precipitationIntensity: Double?,
    val windSpeed: Double?,
    val windDirection: Double?,
)

@Immutable
data class DailyForecast(
    val dateLabel: String,
    val skycon: String,
    val tempMin: Double?,
    val tempMax: Double?,
    val precipitationProbability: Double?,
)

@Immutable
data class WeatherAlert(
    val title: String,
    val description: String,
    val severity: String,
)

@Immutable
data class RadarFrame(
    val url: String,
    val timestamp: Long,
    val south: Double,
    val west: Double,
    val north: Double,
    val east: Double,
)

@Immutable
data class RadarOverlay(val frames: List<RadarFrame>)

@Immutable
data class WeatherSnapshot(
    val current: CurrentWeather?,
    val minutely: MinutelyInfo?,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val alerts: List<WeatherAlert>,
    val keypoint: String?,
    val radar: RadarOverlay? = null,
)

/**
 * Converts the three raw Caiyun API payloads into immutable UI models once on a background thread,
 * so composition never re-parses JSON.
 */
object WeatherParser {
    fun parse(realtime: JSONObject, minutely: JSONObject, card: JSONObject): WeatherSnapshot {
        val realtimeResult = realtime.optJSONObject("result")?.optJSONObject("realtime")
        val minutelyResult = minutely.optJSONObject("result")?.optJSONObject("minutely")
        val cardResult = card.optJSONObject("result")
        return WeatherSnapshot(
            current = realtimeResult?.toCurrentWeather(),
            minutely = minutelyResult?.toMinutelyInfo(),
            hourly = cardResult?.toHourlyForecast().orEmpty(),
            daily = cardResult?.toDailyForecast().orEmpty(),
            alerts = cardResult?.optJSONObject("alert")?.optJSONArray("content").toWeatherAlerts(),
            keypoint = cardResult?.optString("forecast_keypoint").orEmpty().takeIf { it.isNotBlank() },
        )
    }
}

private fun JSONObject.toCurrentWeather(): CurrentWeather {
    val wind = optJSONObject("wind")
    val air = optJSONObject("air_quality")
    val ultraviolet = optJSONObject("life_index")?.optJSONObject("ultraviolet")
    val comfort = optJSONObject("life_index")?.optJSONObject("comfort")
    val skycon = stringOrNull("skycon").orEmpty()
    val uvIndex = if (ultraviolet != null && ultraviolet.has("index") && !ultraviolet.isNull("index")) {
        ultraviolet.optInt("index", -1).takeIf { it >= 0 }
    } else {
        null
    }
    return CurrentWeather(
        skycon = skycon,
        condition = WeatherBridge.describeSkycon(skycon.ifBlank { "未知天气" }),
        temperature = doubleOrNull("temperature"),
        apparentTemperature = doubleOrNull("apparent_temperature"),
        humidity = doubleOrNull("humidity"),
        cloudrate = doubleOrNull("cloudrate"),
        windSpeed = wind?.doubleOrNull("speed"),
        windDirection = wind?.doubleOrNull("direction"),
        gust = doubleOrNull("gust"),
        dewpoint = doubleOrNull("dewpoint"),
        visibility = doubleOrNull("visibility"),
        pressure = doubleOrNull("pressure"),
        dswrf = doubleOrNull("dswrf"),
        aqi = air?.optJSONObject("aqi")?.doubleOrNull("chn"),
        aqiDescription = air?.optJSONObject("description")?.stringOrNull("chn").orEmpty(),
        pm25 = air?.doubleOrNull("pm25"),
        pm10 = air?.doubleOrNull("pm10"),
        ultravioletIndex = uvIndex,
        ultravioletDescription = ultraviolet?.stringOrNull("desc").orEmpty(),
        comfortDescription = comfort?.stringOrNull("desc").orEmpty(),
    )
}

private fun JSONObject.toMinutelyInfo(): MinutelyInfo {
    val probability = optJSONArray("probability").toDoubleList().map { if (it > 1.0) it / 100.0 else it }
    val precipitation = optJSONArray("precipitation").toDoubleList()
    return MinutelyInfo(
        description = stringOrNull("description") ?: "暂无分钟级降水描述",
        maxProbability = probability.maxOrNull() ?: 0.0,
        probabilities = probability,
        precipitation = precipitation,
    )
}

private fun JSONObject.toHourlyForecast(): List<HourlyForecast> {
    val hourly = optJSONObject("hourly") ?: return emptyList()
    val precipitationByTime = linkedMapOf<String, Pair<Double?, Double?>>()
    hourly.optJSONArray("precipitation")?.let { array ->
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val datetime = item.stringOrNull("datetime") ?: continue
            precipitationByTime[datetime] = item.doubleOrNull("probability") to item.doubleOrNull("value")
        }
    }
    val temperatureByTime = linkedMapOf<String, Double?>()
    hourly.optJSONArray("temperature")?.let { array ->
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val datetime = item.stringOrNull("datetime") ?: continue
            temperatureByTime[datetime] = item.doubleOrNull("value")
        }
    }
    val skyconByTime = linkedMapOf<String, String>()
    hourly.optJSONArray("skycon")?.let { array ->
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val datetime = item.stringOrNull("datetime") ?: continue
            item.stringOrNull("value")?.let { skyconByTime[datetime] = it }
        }
    }
    val windByTime = linkedMapOf<String, Pair<Double?, Double?>>()
    hourly.optJSONArray("wind")?.let { array ->
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val datetime = item.stringOrNull("datetime") ?: continue
            windByTime[datetime] = item.doubleOrNull("speed") to item.doubleOrNull("direction")
        }
    }
    val times = linkedSetOf<String>().apply {
        addAll(precipitationByTime.keys)
        addAll(temperatureByTime.keys)
        addAll(skyconByTime.keys)
        addAll(windByTime.keys)
    }
    return times.map { time ->
        val precipitation = precipitationByTime[time]
        val wind = windByTime[time]
        HourlyForecast(
            timeLabel = formatHourLabel(time),
            timestampMillis = parseTimestamp(time),
            temperature = temperatureByTime[time],
            skycon = skyconByTime[time].orEmpty(),
            precipitationProbability = precipitation?.first,
            precipitationIntensity = precipitation?.second,
            windSpeed = wind?.first,
            windDirection = wind?.second,
        )
    }
}

private fun parseTimestamp(value: String): Long? = runCatching {
    OffsetDateTime.parse(value).toInstant().toEpochMilli()
}.getOrNull()

private fun JSONObject.toDailyForecast(): List<DailyForecast> {
    val daily = optJSONObject("daily") ?: return emptyList()
    val skyconByDate = linkedMapOf<String, String>()
    daily.optJSONArray("skycon")?.let { array ->
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val date = item.stringOrNull("date") ?: continue
            item.stringOrNull("value")?.let { skyconByDate[date] = it }
        }
    }
    val temperatureByDate = linkedMapOf<String, Pair<Double?, Double?>>()
    daily.optJSONArray("temperature")?.let { array ->
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val date = item.stringOrNull("date") ?: continue
            temperatureByDate[date] = item.doubleOrNull("min") to item.doubleOrNull("max")
        }
    }
    val precipitationByDate = linkedMapOf<String, Double>()
    daily.optJSONArray("precipitation")?.let { array ->
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val date = item.stringOrNull("date") ?: continue
            val probability = item.doubleOrNull("probability")?.let { if (it > 1.0) it / 100.0 else it }
            if (probability != null) precipitationByDate[date] = probability
        }
    }
    val dates = linkedSetOf<String>().apply {
        addAll(skyconByDate.keys)
        addAll(temperatureByDate.keys)
        addAll(precipitationByDate.keys)
    }
    return dates.map { date ->
        val temperature = temperatureByDate[date]
        DailyForecast(
            dateLabel = formatDayLabel(date),
            skycon = skyconByDate[date].orEmpty(),
            tempMin = temperature?.first,
            tempMax = temperature?.second,
            precipitationProbability = precipitationByDate[date],
        )
    }
}

private val severityRegex = Regex("\\[([^\\]]+)]")

private fun JSONArray?.toWeatherAlerts(): List<WeatherAlert> {
    if (this == null) return emptyList()
    return buildList {
        for (index in 0 until length()) {
            val item = optJSONObject(index) ?: continue
            val title = item.stringOrNull("title") ?: "气象预警"
            val severity = severityRegex.find(title)?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() }
                ?: item.stringOrNull("status").orEmpty()
            add(
                WeatherAlert(
                    title = title,
                    description = item.stringOrNull("description").orEmpty(),
                    severity = severity,
                )
            )
        }
    }
}

private fun JSONArray?.toDoubleList(): List<Double> {
    if (this == null) return emptyList()
    return buildList {
        for (index in 0 until length()) {
            val value = optDouble(index, Double.NaN)
            if (value.isFinite()) add(value)
        }
    }
}

private fun JSONObject.doubleOrNull(name: String): Double? {
    if (!has(name) || isNull(name)) return null
    return optDouble(name).takeIf { it.isFinite() }
}

private fun JSONObject.stringOrNull(name: String): String? {
    if (!has(name) || isNull(name)) return null
    return optString(name).takeIf { it.isNotBlank() && it != "null" }
}

private val hourFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())

private val weekdays = arrayOf("周日", "周一", "周二", "周三", "周四", "周五", "周六")

private fun formatHourLabel(value: String): String = runCatching {
    OffsetDateTime.parse(value).atZoneSameInstant(ZoneId.systemDefault()).format(hourFormatter)
}.getOrElse { value.takeLast(5) }

private fun formatDayLabel(value: String): String = runCatching {
    val date = OffsetDateTime.parse(value).atZoneSameInstant(ZoneId.systemDefault()).toLocalDate()
    val today = LocalDate.now(ZoneId.systemDefault())
    when (ChronoUnit.DAYS.between(today, date)) {
        0L -> "今天"
        1L -> "明天"
        2L -> "后天"
        else -> weekdays[date.dayOfWeek.value % 7]
    }
}.getOrElse { value.take(10) }
