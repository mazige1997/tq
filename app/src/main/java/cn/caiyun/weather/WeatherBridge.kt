package cn.caiyun.weather

object WeatherBridge {
    private val nativeAvailable = runCatching { System.loadLibrary("caiyun_bridge") }.isSuccess

    private external fun nativeDescribeSkycon(code: String): String

    fun describeSkycon(code: String): String = if (nativeAvailable) {
        nativeDescribeSkycon(code)
    } else {
        mapOf(
            "CLEAR_DAY" to "晴",
            "CLEAR_NIGHT" to "晴",
            "PARTLY_CLOUDY_DAY" to "多云",
            "PARTLY_CLOUDY_NIGHT" to "多云",
            "CLOUDY" to "阴",
            "LIGHT_RAIN" to "小雨",
            "MODERATE_RAIN" to "中雨",
            "HEAVY_RAIN" to "大雨",
            "STORM_RAIN" to "暴雨",
            "LIGHT_SNOW" to "小雪",
            "MODERATE_SNOW" to "中雪",
            "HEAVY_SNOW" to "大雪",
            "STORM_SNOW" to "暴雪",
            "FOG" to "雾",
            "WIND" to "大风",
        )[code] ?: code
    }
}
