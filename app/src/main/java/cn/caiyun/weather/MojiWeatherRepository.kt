package cn.caiyun.weather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val MOJI_ENDPOINT = "https://weather.api.moji.com/data/detail"

internal class MojiWeatherRepository {
    suspend fun load(lon: Double, lat: Double): WeatherSnapshot = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val body = JSONObject()
            .put(
                "common",
                JSONObject()
                    .put("identifier", "")
                    .put("app_version", "8030002")
                    .put("os", "35")
                    .put("device", "android")
                    .put("brand", "android")
                    .put("platform", "Android")
                    .put("channel", "29999")
                    .put("language", "cn")
                    .put("uid", "0")
                    .put("width", 1080)
                    .put("height", 1920)
                    .put("pkg", "com.moji.mjweather.light")
                    .put("amp", now.toString())
                    .put("token", "")
                    .put("security_request", 1)
            )
            .put(
                "params",
                JSONObject().put(
                    "city",
                    org.json.JSONArray().put(
                        JSONObject()
                            .put("avatarId", 2)
                            .put("type", 1)
                            .put("lat", lat)
                            .put("lon", lon)
                            .put("coordinate", 2)
                            .put("voice", JSONObject().put("lang", "CN").put("tu", "c").put("wu", "beau"))
                            .put("cr", 1)
                    )
                )
            )
        val connection = URL(MOJI_ENDPOINT).openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.connectTimeout = 15_000
        connection.readTimeout = 20_000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        connection.setRequestProperty("RTraceID", "${now}_${java.util.UUID.randomUUID().toString().replace("-", "").take(8)}_0")
        try {
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val bytes = stream?.use { it.readBytes() } ?: byteArrayOf()
            check(code in 200..299) { "墨迹天气服务暂时不可用（HTTP $code）" }
            check(bytes.isNotEmpty() && bytes[0] != 's'.code.toByte()) { "墨迹天气暂时没有返回有效数据" }
            MojiWeatherParser.parse(bytes)
        } finally {
            connection.disconnect()
        }
    }
}

private object MojiWeatherParser {
    fun parse(bytes: ByteArray): WeatherSnapshot {
        val top = ProtoReader(bytes).fields()
        val detailBytes = top.firstBytes(1) ?: error("墨迹天气数据格式异常")
        val detail = ProtoReader(detailBytes).fields()
        val condition = detail.firstBytes(1)?.let { parseCondition(it) } ?: MojiCondition()
        val hours = detail.firstBytes(3)?.let(::parseHours).orEmpty()
        val days = detail.firstBytes(16)?.let(::parseDays).orEmpty()
        val air = detail.firstBytes(6)?.let { parseAir(it) }
        val current = condition.toCurrent(air)
        return WeatherSnapshot(
            current = current,
            minutely = null,
            hourly = hours,
            daily = days,
            alerts = emptyList(),
            keypoint = condition.tips.takeIf(String::isNotBlank) ?: condition.summary.takeIf(String::isNotBlank),
        )
    }

    private fun parseCondition(bytes: ByteArray): MojiCondition {
        val fields = ProtoReader(bytes).fields()
        return MojiCondition(
            weather = fields.firstString(2).orEmpty(),
            temperature = fields.firstLong(3)?.div(2.0),
            realFeel = fields.firstLong(4)?.div(2.0),
            humidity = fields.firstLong(5)?.div(200.0),
            pressure = fields.firstLong(6)?.toDouble()?.times(50.0),
            windKmh = fields.firstLong(7)?.toDouble(),
            windDirection = fields.firstString(8).orEmpty(),
            windDescription = fields.firstString(9).orEmpty(),
            sunrise = fields.firstLong(10)?.div(2),
            sunset = fields.firstLong(11)?.div(2),
            low = fields.firstLong(13)?.div(2.0),
            updatedAt = fields.firstLong(14)?.div(2),
            tips = fields.firstString(15).orEmpty(),
            uv = fields.firstDouble(18),
            visibility = fields.firstLong(26)?.toDouble(),
            summary = fields.firstString(24).orEmpty(),
        )
    }

    private fun parseHours(bytes: ByteArray): List<HourlyForecast> =
        ProtoReader(bytes).fields().allBytes(1).map { hourBytes ->
            val fields = ProtoReader(hourBytes).fields()
            val weather = fields.firstString(2).orEmpty()
            val timestamp = fields.firstLong(12)?.div(2)
            val windLevel = fields.firstString(9).orEmpty().toIntOrNull()
            val windMps = windLevel?.let(::windLevelToMps)
            HourlyForecast(
                timeLabel = timestamp?.let(::formatTime) ?: "--:--",
                timestampMillis = timestamp,
                temperature = fields.firstLong(3)?.div(2.0),
                skycon = skycon(weather),
                precipitationProbability = fields.firstFloat(21)?.div(100.0),
                precipitationIntensity = null,
                windSpeed = windMps,
                windDirection = directionDegrees(fields.firstString(8).orEmpty()),
            )
        }

    private fun parseDays(bytes: ByteArray): List<DailyForecast> =
        ProtoReader(bytes).fields().allBytes(1).map { dayBytes ->
            val fields = ProtoReader(dayBytes).fields()
            val timestamp = fields.firstLong(11)?.div(2)
            val weather = fields.firstString(3).orEmpty().ifBlank { fields.firstString(4).orEmpty() }
            DailyForecast(
                dateLabel = timestamp?.let(::formatDay) ?: "--",
                skycon = skycon(weather),
                tempMin = fields.firstLong(6)?.div(2.0),
                tempMax = fields.firstLong(5)?.div(2.0),
                precipitationProbability = fields.firstFloat(42)?.div(100.0),
            )
        }

    private fun parseAir(bytes: ByteArray): Pair<Double?, String> {
        val fields = ProtoReader(bytes).fields()
        return fields.firstLong(1)?.toDouble() to fields.firstString(3).orEmpty()
    }

    private fun MojiCondition.toCurrent(air: Pair<Double?, String>?): CurrentWeather = CurrentWeather(
        skycon = skycon(weather),
        condition = weather.ifBlank { "未知天气" },
        temperature = temperature,
        apparentTemperature = realFeel,
        humidity = humidity,
        cloudrate = null,
        windSpeed = windKmh?.div(3.6),
        windDirection = directionDegrees(windDirection),
        gust = null,
        dewpoint = null,
        visibility = visibility,
        pressure = pressure,
        dswrf = null,
        aqi = air?.first,
        aqiDescription = air?.second.orEmpty(),
        pm25 = null,
        pm10 = null,
        ultravioletIndex = uv?.toInt(),
        ultravioletDescription = "",
        comfortDescription = "",
    )

    private fun skycon(weather: String): String = when {
        weather.contains("雷") -> "STORM_RAIN"
        weather.contains("雨") -> when {
            weather.contains("大") || weather.contains("暴") -> "HEAVY_RAIN"
            weather.contains("中") -> "MODERATE_RAIN"
            else -> "LIGHT_RAIN"
        }
        weather.contains("雪") -> when {
            weather.contains("大") || weather.contains("暴") -> "HEAVY_SNOW"
            weather.contains("中") -> "MODERATE_SNOW"
            else -> "LIGHT_SNOW"
        }
        weather.contains("雾") || weather.contains("霾") -> "FOG"
        weather.contains("沙") || weather.contains("尘") -> "DUST"
        weather.contains("晴") && !weather.contains("多云") -> "CLEAR_DAY"
        weather.contains("多云") || weather.contains("阴转晴") -> "PARTLY_CLOUDY_DAY"
        weather.contains("阴") -> "CLOUDY"
        else -> "CLOUDY"
    }

    private fun windLevelToMps(level: Int): Double? = when (level.coerceIn(0, 12)) {
        0 -> 0.2
        1 -> 0.9
        2 -> 2.4
        3 -> 4.4
        4 -> 6.7
        5 -> 9.4
        6 -> 12.3
        7 -> 15.5
        8 -> 18.9
        9 -> 22.6
        10 -> 26.4
        11 -> 30.5
        else -> 34.0
    }

    private fun directionDegrees(direction: String): Double? = when {
        direction.contains("北") && direction.contains("东") -> 45.0
        direction.contains("东") && direction.contains("南") -> 135.0
        direction.contains("南") && direction.contains("西") -> 225.0
        direction.contains("西") && direction.contains("北") -> 315.0
        direction.contains("北") -> 0.0
        direction.contains("东") -> 90.0
        direction.contains("南") -> 180.0
        direction.contains("西") -> 270.0
        else -> null
    }

    private fun formatTime(timestamp: Long): String =
        Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))

    private fun formatDay(timestamp: Long): String {
        val date = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
        val today = java.time.LocalDate.now(ZoneId.systemDefault())
        return when (java.time.temporal.ChronoUnit.DAYS.between(today, date)) {
            0L -> "今天"
            1L -> "明天"
            2L -> "后天"
            else -> date.format(DateTimeFormatter.ofPattern("M/d", Locale.getDefault()))
        }
    }

    private data class MojiCondition(
        val weather: String = "",
        val temperature: Double? = null,
        val realFeel: Double? = null,
        val humidity: Double? = null,
        val pressure: Double? = null,
        val windKmh: Double? = null,
        val windDirection: String = "",
        val windDescription: String = "",
        val sunrise: Long? = null,
        val sunset: Long? = null,
        val low: Double? = null,
        val updatedAt: Long? = null,
        val tips: String = "",
        val uv: Double? = null,
        val visibility: Double? = null,
        val summary: String = "",
    )
}

private class ProtoReader(private val data: ByteArray) {
    private var position = 0

    fun fields(): ProtoFields {
        val result = ProtoFields()
        while (position < data.size) {
            val tag = readVarint().toInt()
            val number = tag ushr 3
            when (tag and 7) {
                0 -> result.addVarint(number, readVarint())
                1 -> {
                    check(position + 8 <= data.size) { "墨迹天气数据截断" }
                    result.addFixed64(number, data.copyOfRange(position, position + 8))
                    position += 8
                }
                2 -> {
                    val length = readVarint().toInt()
                    check(length >= 0 && position + length <= data.size) { "墨迹天气数据截断" }
                    result.addBytes(number, data.copyOfRange(position, position + length))
                    position += length
                }
                5 -> {
                    check(position + 4 <= data.size) { "墨迹天气数据截断" }
                    result.addFixed32(number, data.copyOfRange(position, position + 4))
                    position += 4
                }
                else -> error("墨迹天气数据格式不支持")
            }
        }
        return result
    }

    private fun readVarint(): Long {
        var value = 0L
        var shift = 0
        while (shift < 64) {
            check(position < data.size) { "墨迹天气数据截断" }
            val byte = data[position++].toInt() and 0xff
            value = value or ((byte and 0x7f).toLong() shl shift)
            if (byte and 0x80 == 0) return value
            shift += 7
        }
        error("墨迹天气数据格式异常")
    }
}

private class ProtoFields {
    private val varints = mutableMapOf<Int, MutableList<Long>>()
    private val bytes = mutableMapOf<Int, MutableList<ByteArray>>()
    private val fixed32 = mutableMapOf<Int, MutableList<ByteArray>>()
    private val fixed64 = mutableMapOf<Int, MutableList<ByteArray>>()

    fun addVarint(number: Int, value: Long) { varints.getOrPut(number) { mutableListOf() }.add(value) }
    fun addBytes(number: Int, value: ByteArray) { bytes.getOrPut(number) { mutableListOf() }.add(value) }
    fun addFixed32(number: Int, value: ByteArray) { fixed32.getOrPut(number) { mutableListOf() }.add(value) }
    fun addFixed64(number: Int, value: ByteArray) { fixed64.getOrPut(number) { mutableListOf() }.add(value) }
    fun firstLong(number: Int): Long? = varints[number]?.firstOrNull()
    fun firstBytes(number: Int): ByteArray? = bytes[number]?.firstOrNull()
    fun allBytes(number: Int): List<ByteArray> = bytes[number].orEmpty()
    fun firstString(number: Int): String? = firstBytes(number)?.toString(Charsets.UTF_8)
    fun firstDouble(number: Int): Double? = fixed64[number]?.firstOrNull()?.let { java.nio.ByteBuffer.wrap(it).order(java.nio.ByteOrder.LITTLE_ENDIAN).getDouble() }
    fun firstFloat(number: Int): Float? = fixed32[number]?.firstOrNull()?.let { java.nio.ByteBuffer.wrap(it).order(java.nio.ByteOrder.LITTLE_ENDIAN).getFloat() }
}
