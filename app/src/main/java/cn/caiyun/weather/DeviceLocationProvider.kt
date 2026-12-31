package cn.caiyun.weather

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal const val DEVICE_LOCATION_CITY = "当前位置"
internal const val DEVICE_LOCATION_DETAIL = "设备定位"
internal const val LOCATION_PERMISSION_ERROR = "未获得定位权限，请在系统设置中允许位置访问。"
internal const val LOCATION_FAILURE_ERROR = "暂时无法获取当前位置，请检查定位服务是否开启后重试。"

internal class LocationException(message: String) : Exception(message)

/**
 * 基于系统 LocationManager 的定位，不依赖 Google Play 服务。
 * 国行 ROM 通常默认禁用 GMS，此时 play-services-location 的 FusedLocationProviderClient 既不回调成功也不回调失败，
 * 定位按钮会一直转圈；这里直接使用框架 API，并加超时兜底。
 */
internal class DeviceLocationProvider(private val context: Context) {
    private val manager: LocationManager
        get() = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    /**
     * 2 分钟内的最近定位直接使用；否则监听新定位，最长等待 [timeoutMs]；
     * 超时后退回 1 小时内的缓存定位，仍没有则抛出 [LocationException]。
     */
    suspend fun current(timeoutMs: Long = 20_000): Location {
        val last = lastKnown()
        if (last != null && isFresh(last)) return last
        val fresh = withTimeoutOrNull(timeoutMs) { awaitFix() }
        if (fresh != null) return fresh
        if (last != null && System.currentTimeMillis() - last.time <= STALE_THRESHOLD) return last
        throw LocationException(LOCATION_FAILURE_ERROR)
    }

    private fun isFresh(location: Location): Boolean =
        System.currentTimeMillis() - location.time <= FRESH_THRESHOLD

    @SuppressLint("MissingPermission")
    private fun lastKnown(): Location? = runCatching {
        manager.allProviders
            .filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
            .mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }
    }.getOrNull()

    @SuppressLint("MissingPermission")
    private suspend fun awaitFix(): Location? = suspendCancellableCoroutine { continuation ->
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (!continuation.isActive) return
                // 注册后系统可能先补发旧缓存，只接受真正的新定位
                if (!isFresh(location)) return
                manager.removeUpdates(this)
                continuation.resume(location)
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

            override fun onProviderEnabled(provider: String) = Unit

            override fun onProviderDisabled(provider: String) = Unit
        }
        continuation.invokeOnCancellation { manager.removeUpdates(listener) }

        val providers = fixProviders()
        if (providers.isEmpty()) {
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }
        var registered = 0
        var failure: Exception? = null
        providers.forEach { provider ->
            try {
                manager.requestLocationUpdates(provider, 1_000L, 0f, listener, Looper.getMainLooper())
                registered++
            } catch (error: SecurityException) {
                failure = error
            } catch (error: IllegalArgumentException) {
                failure = error
            }
        }
        if (registered == 0) {
            val error = failure
            if (error != null) continuation.resumeWithException(error) else continuation.resume(null)
        }
    }

    /** 同时监听所有可用的定位源，谁先返回就用谁；网络定位通常几秒内即有结果。 */
    private fun fixProviders(): List<String> {
        val manager = manager
        val candidates = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.GPS_PROVIDER)
        }
        val available = manager.allProviders
        return candidates.filter { provider ->
            provider in available && runCatching { manager.isProviderEnabled(provider) }.getOrDefault(false)
        }
    }

    private companion object {
        const val FRESH_THRESHOLD = 2 * 60 * 1000L
        const val STALE_THRESHOLD = 60 * 60 * 1000L
    }
}
