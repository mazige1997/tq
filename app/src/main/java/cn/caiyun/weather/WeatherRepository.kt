package cn.caiyun.weather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// 彩云天气 Android 客户端内置 token（base64 原文即官方拼写 "caiyun andriod api"）
internal const val CAIYUN_TOKEN = "Y2FpeXVuIGFuZHJpb2QgYXBp"
private const val BASE = "https://wrapper.cyapi.cn/v2.7/$CAIYUN_TOKEN"
private const val USER_AGENT = "okhttp/4.9.3"

internal fun weatherRequest(address: String): JSONObject {
    val connection = URL(address).openConnection() as HttpURLConnection
    connection.connectTimeout = 12_000
    connection.readTimeout = 20_000
    connection.setRequestProperty("User-Agent", USER_AGENT)
    return try {
        val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
        val body = stream.bufferedReader().use { it.readText() }
        val json = runCatching { JSONObject(body) }.getOrElse { error("天气服务返回了无法解析的数据") }
        if (json.optString("status") != "ok") {
            val reason = json.optString("error")
            error(
                when (reason) {
                    "token is invalid" -> "服务凭证失效，请稍后重试"
                    "not found" -> "未找到该地点的天气数据"
                    "" -> "天气服务暂时不可用，请稍后重试"
                    else -> "天气服务返回异常：$reason"
                }
            )
        }
        json
    } finally {
        connection.disconnect()
    }
}

enum class WeatherDataSource(val label: String) {
    Caiyun("彩云天气"),
    Moji("墨迹天气"),
}

class WeatherRepository {
    private val radarRepository = RadarRepository()
    private val mojiRepository = MojiWeatherRepository()

    suspend fun load(lon: Double, lat: Double, source: WeatherDataSource): WeatherSnapshot =
        when (source) {
            WeatherDataSource.Caiyun -> loadCaiyun(lon, lat)
            WeatherDataSource.Moji -> mojiRepository.load(lon, lat)
        }

    private suspend fun loadCaiyun(lon: Double, lat: Double): WeatherSnapshot = withContext(Dispatchers.IO) {
        val location = "$lon,$lat"
        coroutineScope {
            val realtime = async { weatherRequest("$BASE/$location/realtime?lang=zh_CN") }
            val minutely = async { weatherRequest("$BASE/$location/minutely?lang=zh_CN") }
            val card = async {
                weatherRequest(
                    "$BASE/$location/weather?granu=minutely,hourly,daily&alert=true" +
                        "&fields=skycon,precipitation,alert,radar,wind,tmp,temperature" +
                        "&unit=metric%3Av2&hourlysteps=48&dailysteps=7&lang=zh_CN"
                )
            }
            val radar = async { runCatching { radarRepository.load(lon, lat) }.getOrNull() }
            withContext(Dispatchers.Default) {
                WeatherParser.parse(realtime.await(), minutely.await(), card.await())
                    .copy(radar = radar.await())
            }
        }
    }
}
