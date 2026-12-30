package cn.caiyun.weather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private const val BASE = "https://wrapper.cyapi.cn/v2.7/Y2FpeXVuIGFuZHJvaWQgYXBp"

data class WeatherSnapshot(
    val realtime: JSONObject,
    val minutely: JSONObject,
    val card: JSONObject,
)

class WeatherRepository {
    suspend fun load(lon: Double, lat: Double): WeatherSnapshot = withContext(Dispatchers.IO) {
        val location = URLEncoder.encode("$lon,$lat", Charsets.UTF_8.name()).replace("+", "%20")
        coroutineScope {
            val realtime = async { request("$BASE/$location/realtime?lang=zh_CN") }
            val minutely = async { request("$BASE/$location/minutely?lang=zh_CN") }
            val card = async {
                request("$BASE/$location/weather?granu=minutely,hourly&alert=true&fields=skycon,precipitation,alert,radar,wind,tmp&unit=metric%3Av2&hourlysteps=48&lang=zh_CN")
            }
            WeatherSnapshot(realtime.await(), minutely.await(), card.await())
        }
    }

    private fun request(address: String): JSONObject {
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.connectTimeout = 12_000
        connection.readTimeout = 20_000
        connection.setRequestProperty("User-Agent", "okhttp/4.9.3")
        return try {
            val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            check(json.optString("status") == "ok") { json.optString("status", "天气服务返回异常") }
            json
        } finally {
            connection.disconnect()
        }
    }
}
