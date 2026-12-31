package cn.caiyun.weather

import android.app.Application
import android.content.Context
import android.location.Geocoder
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject

internal const val MAP_POINT_CITY = "地图选点"

@Immutable
data class WeatherUiState(
    val loading: Boolean = true,
    val weather: WeatherSnapshot? = null,
    val error: String? = null,
    val city: String = "北京",
    val cityDetail: String = "北京市",
    val longitude: Double = 116.397,
    val latitude: Double = 39.908,
    val updatedAt: Long? = null,
    val cities: List<City> = emptyList(),
    val searching: Boolean = false,
    val searchError: String? = null,
    val locationError: String? = null,
    val locating: Boolean = false,
    val isDeviceLocation: Boolean = false,
    val dataSource: WeatherDataSource = WeatherDataSource.Caiyun,
    val recentCities: List<City> = emptyList(),
    val favoriteCities: List<City> = emptyList(),
)

class WeatherViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WeatherRepository()
    private val citySearchRepository = CitySearchRepository()
    private val locationProvider = DeviceLocationProvider(application)
    private val prefs = application.getSharedPreferences("caiyun_weather", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(
        WeatherUiState(
            dataSource = WeatherDataSource.entries.firstOrNull { it.name == prefs.getString("weather_data_source", null) }
                ?: WeatherDataSource.Caiyun,
            recentCities = readCities("recent_cities"),
            favoriteCities = readCities("favorite_cities"),
        )
    )
    val state = _state.asStateFlow()
    private var searchJob: Job? = null
    private var weatherJob: Job? = null
    private var mapPointJob: Job? = null

    fun refresh(
        lon: Double = 116.397,
        lat: Double = 39.908,
        city: String? = null,
        cityDetail: String? = null,
        force: Boolean = false,
    ) {
        if (!force && city == null && weatherJob?.isActive == true && _state.value.longitude == lon && _state.value.latitude == lat) return
        weatherJob?.cancel()
        val coordinateChanged = _state.value.longitude != lon || _state.value.latitude != lat
        weatherJob = viewModelScope.launch {
            _state.value = _state.value.copy(
                loading = true,
                error = null,
                locationError = null,
                city = city ?: _state.value.city,
                cityDetail = cityDetail ?: _state.value.cityDetail,
                longitude = lon,
                latitude = lat,
                weather = if (coordinateChanged) null else _state.value.weather,
                updatedAt = if (coordinateChanged) null else _state.value.updatedAt,
            )
            val source = _state.value.dataSource
            runCatching { repository.load(lon, lat, source) }
                .onSuccess { snapshot ->
                    _state.value = _state.value.copy(
                        loading = false,
                        weather = snapshot,
                        updatedAt = System.currentTimeMillis(),
                    )
                }
                .onFailure { error ->
                    if (error !is CancellationException) {
                        _state.value = _state.value.copy(
                            loading = false,
                            error = error.message ?: "天气数据加载失败",
                        )
                    }
                }
        }
    }

    fun setDataSource(source: WeatherDataSource) {
        if (_state.value.dataSource == source) return
        prefs.edit().putString("weather_data_source", source.name).apply()
        _state.value = _state.value.copy(dataSource = source, weather = null, updatedAt = null)
        refresh(_state.value.longitude, _state.value.latitude, force = true)
    }

    fun searchCities(query: String) {
        searchJob?.cancel()
        _state.value = _state.value.copy(cities = emptyList(), searching = query.isNotBlank(), searchError = null)
        if (query.isBlank()) return
        searchJob = viewModelScope.launch {
            delay(300)
            runCatching { citySearchRepository.search(query) }
                .onSuccess { cities ->
                    _state.value = _state.value.copy(cities = cities, searching = false, searchError = null)
                }
                .onFailure { error ->
                    if (error !is CancellationException) {
                        _state.value = _state.value.copy(
                            cities = emptyList(),
                            searching = false,
                            searchError = error.message ?: "城市搜索失败",
                        )
                    }
                }
        }
    }

    fun cancelSearch() {
        searchJob?.cancel()
        _state.value = _state.value.copy(cities = emptyList(), searching = false, searchError = null)
    }

    fun selectCity(city: City) {
        searchJob?.cancel()
        val recent = (listOf(city) + _state.value.recentCities.filterNot { it.samePlace(city) }).take(6)
        saveCities("recent_cities", recent)
        _state.value = _state.value.copy(
            cities = emptyList(),
            searching = false,
            searchError = null,
            locationError = null,
            recentCities = recent,
            isDeviceLocation = false,
        )
        val label = city.name.substringAfterLast(" ").ifBlank { city.name }
        val detail = city.address.ifBlank { city.name }
        refresh(city.longitude, city.latitude, label, detail, force = true)
    }

    /** 定位到设备当前位置并以该坐标刷新天气；供顶部定位按钮与搜索页「当前位置」共用。 */
    fun locate() {
        if (_state.value.locating) return
        _state.value = _state.value.copy(locating = true, locationError = null)
        viewModelScope.launch {
            val location = try {
                locationProvider.current()
            } catch (error: SecurityException) {
                showLocationError(LOCATION_PERMISSION_ERROR)
                return@launch
            } catch (error: LocationException) {
                showLocationError(error.message ?: LOCATION_FAILURE_ERROR)
                return@launch
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                showLocationError(LOCATION_FAILURE_ERROR)
                return@launch
            }
            _state.value = _state.value.copy(isDeviceLocation = true, locating = false)
            refresh(location.longitude, location.latitude, DEVICE_LOCATION_CITY, DEVICE_LOCATION_DETAIL, force = true)
        }
    }

    /**
     * 用户在降水图上点选了一个位置（对照官方 onMapClick → geoSearch）：
     * 立即以该点坐标刷新天气，地名再由系统 Geocoder 异步补上；没有逆地理服务时保持「地图选点」。
     */
    fun selectMapPoint(lat: Double, lon: Double) {
        mapPointJob?.cancel()
        _state.value = _state.value.copy(isDeviceLocation = false)
        refresh(lon, lat, MAP_POINT_CITY, "地图选点（%.2f, %.2f）".format(lat, lon), force = true)
        mapPointJob = viewModelScope.launch {
            val place = resolvePlaceName(lat, lon) ?: return@launch
            if (_state.value.longitude == lon && _state.value.latitude == lat) {
                _state.value = _state.value.copy(city = place.first, cityDetail = place.second)
            }
        }
    }

    /** 返回 (标题地名, 详细地址)；设备没有逆地理服务或解析失败时返回 null。 */
    @Suppress("DEPRECATION")
    private suspend fun resolvePlaceName(lat: Double, lon: Double): Pair<String, String>? = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        val address = runCatching {
            withTimeoutOrNull(5_000) { Geocoder(getApplication()).getFromLocation(lat, lon, 1)?.firstOrNull() }
        }.getOrNull() ?: return@withContext null
        val name = listOfNotNull(address.subAdminArea, address.subLocality).distinct().joinToString("").ifBlank {
            address.locality ?: return@withContext null
        }
        name to address.getAddressLine(0).orEmpty()
    }

    fun clearRecentCities() {
        saveCities("recent_cities", emptyList())
        _state.value = _state.value.copy(recentCities = emptyList())
    }

    fun toggleFavorite(city: City) {
        val current = _state.value.favoriteCities
        val updated = if (current.any { it.samePlace(city) }) {
            current.filterNot { it.samePlace(city) }
        } else {
            (listOf(city) + current).take(12)
        }
        saveCities("favorite_cities", updated)
        _state.value = _state.value.copy(favoriteCities = updated)
    }

    fun showLocationError(message: String) {
        _state.value = _state.value.copy(locationError = message, locating = false)
    }

    private fun readCities(key: String): List<City> = runCatching {
        val raw = prefs.getString(key, null) ?: return emptyList()
        val array = JSONArray(raw)
        buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val name = item.optString("name")
                val address = item.optString("address")
                val longitude = item.optDouble("longitude", Double.NaN)
                val latitude = item.optDouble("latitude", Double.NaN)
                if (name.isBlank() || !longitude.isFinite() || !latitude.isFinite()) continue
                add(City(name, address, longitude, latitude))
            }
        }
    }.getOrDefault(emptyList())

    private fun saveCities(key: String, cities: List<City>) {
        val array = JSONArray()
        cities.forEach { city ->
            array.put(
                JSONObject()
                    .put("name", city.name)
                    .put("address", city.address)
                    .put("longitude", city.longitude)
                    .put("latitude", city.latitude)
            )
        }
        prefs.edit().putString(key, array.toString()).apply()
    }

    init {
        refresh()
    }
}
