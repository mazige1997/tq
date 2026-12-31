package cn.caiyun.weather

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

@Immutable
data class City(val name: String, val address: String, val longitude: Double, val latitude: Double)

internal fun City.samePlace(other: City): Boolean =
    name == other.name &&
        kotlin.math.abs(longitude - other.longitude) < 0.01 &&
        kotlin.math.abs(latitude - other.latitude) < 0.01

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
            val root = JSONObject(stream.bufferedReader().use { it.readText() })
            if (root.optString("status") != "ok") {
                if (root.optString("error") == "not found") return@withContext emptyList()
                error("地点搜索暂时不可用，请稍后重试")
            }
            val places = root.optJSONArray("places") ?: JSONArray()
            buildList {
                for (index in 0 until places.length()) {
                    val place = places.optJSONObject(index) ?: continue
                    val location = place.optJSONObject("location") ?: continue
                    val longitude = location.optDouble("lng", Double.NaN)
                    val latitude = location.optDouble("lat", Double.NaN)
                    if (!longitude.isFinite() || !latitude.isFinite()) continue
                    val name = place.optString("name").removePrefix("中国 ").trim()
                    if (name.isBlank()) continue
                    val formatted = place.optString("formatted_address").removePrefix("中国 ").trim()
                    add(
                        City(
                            name = name,
                            address = formatted.takeIf { it != name }.orEmpty(),
                            longitude = longitude,
                            latitude = latitude,
                        )
                    )
                }
            }
        } finally {
            connection.disconnect()
        }
    }
}
