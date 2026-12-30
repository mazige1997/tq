package cn.caiyun.weather

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { WeatherTheme { WeatherApp() } }
    }
}

@Composable
private fun WeatherApp(model: WeatherViewModel = viewModel()) {
    val state by model.state.collectAsState()
    var selected by remember { mutableIntStateOf(0) }
    var cityPickerOpen by remember { mutableStateOf(false) }
    val tabs = listOf("天气", "降水", "预警")
    val requestLocation = rememberLocationRequester(model)

    NavigationSuiteScaffold(
        navigationItems = {
            tabs.forEachIndexed { index, title ->
                androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem(
                    icon = { Icon(if (index == 1) Icons.Filled.WaterDrop else Icons.Filled.Cloud, contentDescription = title) },
                    label = { Text(title) },
                    selected = selected == index,
                    onClick = { selected = index },
                )
            }
        },
    ) {
        Scaffold { padding ->
            BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
                val wideLayout = maxWidth >= 840.dp
                val columns = if (wideLayout) 3 else if (maxWidth >= 600.dp) 2 else 1
                val contentWidth = if (maxWidth >= 1200.dp) 1120.dp else maxWidth
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = if (maxWidth < 600.dp) 16.dp else 24.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    item {
                        Column(Modifier.widthIn(max = contentWidth).fillMaxWidth()) {
                            TopBar(city = state.city, onRefresh = { model.refresh() }, onChooseCity = { cityPickerOpen = true }, onLocate = requestLocation)
                        }
                    }
                    state.locationError?.let { message -> item { InfoCard("位置或城市提示", message, Modifier.widthIn(max = contentWidth).fillMaxWidth()) } }
                    if (state.loading && state.realtime == null) {
                        item {
                            Column(Modifier.widthIn(max = contentWidth).fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Text("正在获取天气…", Modifier.padding(top = 12.dp))
                            }
                        }
                    }
                    state.error?.let { message -> item { InfoCard("暂时无法获取天气", message, Modifier.widthIn(max = contentWidth).fillMaxWidth()) } }

                    val cards = buildList<@Composable () -> Unit> {
                        state.realtime?.optJSONObject("result")?.optJSONObject("realtime")?.let { weather ->
                            add { CurrentWeather(weather) }
                        }
                        state.card?.optJSONObject("result")?.optString("forecast_keypoint")
                            ?.takeIf(String::isNotBlank)?.let { keypoint ->
                                add { InfoCard("天气提示", keypoint, Modifier.fillMaxWidth()) }
                            }
                        state.minutely?.optJSONObject("result")?.optJSONObject("minutely")?.let { minutely ->
                            add { MinutelyCard(minutely) }
                        }
                        state.card?.optJSONObject("result")?.optJSONObject("alert")?.optJSONArray("content")?.let { alerts ->
                            add { AlertCard(alerts) }
                        }
                    }
                    if (columns == 1) {
                        items(cards) { card ->
                            Box(Modifier.widthIn(max = contentWidth).fillMaxWidth()) { card() }
                        }
                    } else {
                        item {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(columns),
                                modifier = Modifier.widthIn(max = contentWidth).fillMaxWidth(),
                                userScrollEnabled = false,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                gridItems(cards) { card -> card() }
                            }
                        }
                    }
                }
            }
        }
    }

    if (cityPickerOpen) {
        CityPickerDialog(
            cities = state.cities,
            searching = state.searching,
            error = state.locationError,
            onQueryChange = model::searchCities,
            onSelect = { city -> model.selectCity(city); cityPickerOpen = false },
            onDismiss = { cityPickerOpen = false },
        )
    }
}

@Composable
private fun TopBar(city: String, onRefresh: () -> Unit, onChooseCity: () -> Unit, onLocate: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).clickable(onClick = onChooseCity)) {
            Text("彩云天气", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(city, style = MaterialTheme.typography.bodyMedium)
                Icon(Icons.Filled.Search, contentDescription = "选择城市", tint = MaterialTheme.colorScheme.primary)
            }
        }
        IconButton(onClick = onLocate) { Icon(Icons.Filled.MyLocation, contentDescription = "定位到当前位置") }
        IconButton(onClick = onRefresh) { Icon(Icons.Filled.Refresh, contentDescription = "刷新天气") }
    }
}

@Composable
private fun CityPickerDialog(
    cities: List<City>,
    searching: Boolean,
    error: String?,
    onQueryChange: (String) -> Unit,
    onSelect: (City) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择城市") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it; onQueryChange(it) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("搜索城市或地点") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onQueryChange(query) }),
                )
                if (searching) CircularProgressIndicator(Modifier.padding(top = 14.dp))
                error?.let { Text(it, Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.error) }
                cities.forEach { city ->
                    Column(Modifier.fillMaxWidth().clickable { onSelect(city) }.padding(vertical = 10.dp)) {
                        Text(city.name, style = MaterialTheme.typography.bodyLarge)
                        if (city.address.isNotBlank()) Text(city.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    HorizontalDivider()
                }
                if (query.isNotBlank() && cities.isEmpty() && !searching && error == null) {
                    Text("没有找到地点", Modifier.padding(top = 12.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } },
    )
}

@Composable
private fun CurrentWeather(weather: JSONObject) {
    val skycon = weather.optString("skycon", "未知天气")
    val temp = weather.optDouble("temperature", Double.NaN)
    val apparent = weather.optDouble("apparent_temperature", Double.NaN)
    val humidity = weather.optDouble("humidity", Double.NaN)
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(22.dp)) {
            Text(WeatherBridge.describeSkycon(skycon), style = MaterialTheme.typography.titleLarge)
            Text(if (temp.isNaN()) "--°" else "${temp.toInt()}°", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Light)
            Text("体感 ${format(apparent)}°   ·   湿度 ${if (humidity.isNaN()) "--" else "${(humidity * 100).toInt()}%"}", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(14.dp))
            val wind = weather.optJSONObject("wind")
            Text("风速 ${format(wind?.optDouble("speed", Double.NaN) ?: Double.NaN)} m/s", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun MinutelyCard(minutely: JSONObject) {
    val probability = minutely.optJSONArray("probability")
    var max = 0.0
    if (probability != null) for (index in 0 until probability.length()) max = maxOf(max, probability.optDouble(index))
    Card {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text("未来降水", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(minutely.optString("description", "暂无分钟级降水描述"), Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodyLarge)
            Text("降水概率 ${if (max <= 1.0) "${(max * 100).toInt()}%" else "${max.toInt()}%"}", Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun AlertCard(alerts: JSONArray) {
    Card {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text("天气预警", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (alerts.length() == 0) Text("当前暂无气象预警", Modifier.padding(top = 8.dp))
            else for (index in 0 until alerts.length()) {
                val alert = alerts.optJSONObject(index) ?: continue
                Text(alert.optString("title", "气象预警"), Modifier.padding(top = 10.dp), fontWeight = FontWeight.Medium)
                Text(alert.optString("description"), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(body, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun rememberLocationRequester(model: WeatherViewModel): () -> Unit {
    val context = LocalContext.current
    val fusedClient = remember(context) { LocationServices.getFusedLocationProviderClient(context) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants[Manifest.permission.ACCESS_FINE_LOCATION] == true || grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            fetchCurrentLocation(fusedClient, model)
        } else {
            model.showLocationError("未获得定位权限，请在系统设置中允许位置访问。")
        }
    }
    return {
        val hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) fetchCurrentLocation(fusedClient, model)
        else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
}

@Suppress("MissingPermission")
private fun fetchCurrentLocation(client: com.google.android.gms.location.FusedLocationProviderClient, model: WeatherViewModel) {
    client.lastLocation
        .addOnSuccessListener { location ->
            if (location == null) model.showLocationError("暂时无法获取当前位置，请检查定位服务后重试。")
            else model.refresh(location.longitude, location.latitude, "当前位置")
        }
        .addOnFailureListener { error -> model.showLocationError(error.message ?: "定位失败，请重试。") }
}

private fun format(value: Double) = if (value.isNaN()) "--" else "%.1f".format(value)
