package cn.caiyun.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

data class WeatherUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val realtime: JSONObject? = null,
    val minutely: JSONObject? = null,
    val card: JSONObject? = null,
    val city: String = "北京 · 天安门",
    val cities: List<City> = emptyList(),
    val searching: Boolean = false,
    val locationError: String? = null,
)

class WeatherViewModel : ViewModel() {
    private val repository = WeatherRepository()
    private val citySearchRepository = CitySearchRepository()
    private val _state = MutableStateFlow(WeatherUiState())
    val state = _state.asStateFlow()
    private var searchJob: Job? = null

    fun refresh(lon: Double = 116.397, lat: Double = 39.908, city: String? = null) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null, locationError = null, city = city ?: _state.value.city)
            runCatching { repository.load(lon, lat) }
                .onSuccess { data -> _state.value = _state.value.copy(loading = false, realtime = data.realtime, minutely = data.minutely, card = data.card) }
                .onFailure { error -> _state.value = _state.value.copy(loading = false, error = error.message ?: "天气数据加载失败") }
        }
    }

    fun searchCities(query: String) {
        searchJob?.cancel()
        if (query.isBlank()) {
            _state.value = _state.value.copy(cities = emptyList(), searching = false)
            return
        }
        searchJob = viewModelScope.launch {
            delay(300)
            _state.value = _state.value.copy(searching = true)
            runCatching { citySearchRepository.search(query) }
                .onSuccess { _state.value = _state.value.copy(cities = it, searching = false) }
                .onFailure { _state.value = _state.value.copy(cities = emptyList(), searching = false, locationError = it.message ?: "城市搜索失败") }
        }
    }

    fun selectCity(city: City) {
        _state.value = _state.value.copy(cities = emptyList(), locationError = null)
        refresh(city.longitude, city.latitude, listOf(city.name, city.address).filter(String::isNotBlank).distinct().joinToString(" · "))
    }

    fun showLocationError(message: String) {
        _state.value = _state.value.copy(locationError = message)
    }

    init { refresh() }
}
