package cn.caiyun.weather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class CitySearchActivity : ComponentActivity() {
    private val model by viewModels<WeatherViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherTheme {
                val state by model.state.collectAsStateWithLifecycle()
                CitySearchPage(
                    state = state,
                    onQueryChange = model::searchCities,
                    onSelect = { city ->
                        setResult(RESULT_OK, intent.apply {
                            putExtra("longitude", city.longitude)
                            putExtra("latitude", city.latitude)
                            putExtra("city", city.name.substringAfterLast(" ").ifBlank { city.name })
                            putExtra("cityDetail", city.address.ifBlank { city.name })
                        })
                        finish()
                    },
                    onClearRecent = model::clearRecentCities,
                    onToggleFavorite = model::toggleFavorite,
                    onBack = { finish() },
                )
            }
        }
    }
}
