package cn.caiyun.weather

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private const val CAIYUN_TOKEN = "Y2FpeXVuIGFuZHJvaWQgYXBp"

@Immutable
data class City(val name: String, val address: String, val longitude: Double, val latitude: Double)

class CitySearchRepository {
    suspend fun search(query: String): List<City> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        val encoded = URLEncoder.encode(query.trim(), Charsets.UTF_8.name())
        val address = "https://wrapper.cyapi.cn/v2/place?query=$encoded&token=$CAIYUN_TOKEN&lang=zh_CN&count=10"
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.connectTimeout = 12_000
        connection.readTimeout = 20_000
        connection.setRequestProperty("User-Agent", "okhttp/4.9.3")
        try {
            val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
            val root = org.json.JSONObject(stream.bufferedReader().use { it.readText() })
            check(root.optString("status") == "ok") { root.optString("status", "地点搜索失败") }
            val places = root.optJSONObject("result")?.optJSONArray("items") ?: JSONArray()
            buildList {
                for (index in 0 until places.length()) {
                    val place = places.optJSONObject(index) ?: continue
                    val location = place.optJSONObject("location") ?: continue
                    val longitude = location.optDouble("longitude", Double.NaN)
                    val latitude = location.optDouble("latitude", Double.NaN)
                    if (!longitude.isFinite() || !latitude.isFinite()) continue
                    add(City(place.optString("name"), place.optString("address"), longitude, latitude))
                }
            }
        } finally {
            connection.disconnect()
        }
    }
}
