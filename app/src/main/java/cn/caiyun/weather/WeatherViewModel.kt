package cn.caiyun.weather

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Immutable
data class WeatherUiState(
    val loading: Boolean = true,
    val weather: WeatherSnapshot? = null,
    val error: String? = null,
    val city: String = "北京 · 天安门",
    val longitude: Double = 116.397,
    val latitude: Double = 39.908,
    val updatedAt: Long? = null,
    val cities: List<City> = emptyList(),
    val searching: Boolean = false,
    val searchError: String? = null,
    val locationError: String? = null,
    val locating: Boolean = false,
)

class WeatherViewModel : ViewModel() {
    private val repository = WeatherRepository()
    private val citySearchRepository = CitySearchRepository()
    private val _state = MutableStateFlow(WeatherUiState())
    val state = _state.asStateFlow()
    private var searchJob: Job? = null
    private var weatherJob: Job? = null

    fun refresh(lon: Double = 116.397, lat: Double = 39.908, city: String? = null, force: Boolean = false) {
        if (!force && city == null && weatherJob?.isActive == true && _state.value.longitude == lon && _state.value.latitude == lat) return
        weatherJob?.cancel()
        val coordinateChanged = _state.value.longitude != lon || _state.value.latitude != lat
        weatherJob = viewModelScope.launch {
            _state.value = _state.value.copy(
                loading = true,
                error = null,
                locationError = null,
                locating = false,
                city = city ?: _state.value.city,
                longitude = lon,
                latitude = lat,
                weather = if (coordinateChanged) null else _state.value.weather,
                updatedAt = if (coordinateChanged) null else _state.value.updatedAt,
            )
            runCatching { repository.load(lon, lat) }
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
        _state.value = _state.value.copy(cities = emptyList(), searching = false, searchError = null, locationError = null)
        val label = listOf(city.name, city.address).filter(String::isNotBlank).distinct().joinToString(" · ")
        refresh(city.longitude, city.latitude, label, force = true)
    }

    fun setLocating(locating: Boolean) {
        _state.value = _state.value.copy(locating = locating, locationError = if (locating) null else _state.value.locationError)
    }

    fun showLocationError(message: String) {
        _state.value = _state.value.copy(locationError = message, locating = false)
    }

    init { refresh() }
}
