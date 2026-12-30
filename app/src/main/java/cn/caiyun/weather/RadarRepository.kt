package cn.caiyun.weather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

/**
 * 彩云“降水图”雷达帧数据：/v1/radar/fine_images 返回若干按 6 分钟间隔的雷达彩色图 URL
 * 及其经纬度覆盖范围（南、西、北、东），与官方 App 的降水图叠加层同源。
 */
class RadarRepository {
    suspend fun load(lon: Double, lat: Double): RadarOverlay? = withContext(Dispatchers.IO) {
        request(lon, lat, level = 1) ?: request(lon, lat, level = 2)
    }

    private fun request(lon: Double, lat: Double, level: Int): RadarOverlay? = runCatching {
        val address = "https://wrapper.cyapi.cn/v1/radar/fine_images" +
            "?level=$level&device_id=android&user_id=0&lon=$lon&lat=$lat" +
            "&token=$CAIYUN_TOKEN&product=rain_0m&cncast=false"
        val json = weatherRequest(address)
        val images = json.optJSONArray("images") ?: JSONArray()
        val frames = buildList {
            for (index in 0 until images.length()) {
                val item = images.optJSONArray(index) ?: continue
                val rawUrl = item.optString(0).replaceFirst("http://", "https://")
                val timestamp = item.optDouble(1, Double.NaN)
                val bounds = item.optJSONArray(2) ?: continue
                if (rawUrl.isBlank() || !timestamp.isFinite() || bounds.length() < 4) continue
                val south = bounds.optDouble(0, Double.NaN)
                val west = bounds.optDouble(1, Double.NaN)
                val north = bounds.optDouble(2, Double.NaN)
                val east = bounds.optDouble(3, Double.NaN)
                if (!south.isFinite() || !west.isFinite() || !north.isFinite() || !east.isFinite()) continue
                add(
                    RadarFrame(
                        url = rawUrl,
                        timestamp = timestamp.toLong(),
                        south = south,
                        west = west,
                        north = north,
                        east = east,
                    )
                )
            }
        }
        if (frames.isEmpty()) null else RadarOverlay(frames)
    }.getOrNull()
}
