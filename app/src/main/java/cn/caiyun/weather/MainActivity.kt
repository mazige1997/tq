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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { WeatherTheme { WeatherApp() } }
    }
}

private enum class AppTab(val label: String, val icon: ImageVector) {
    Weather("天气", Icons.Filled.WbSunny),
    Precipitation("降水", Icons.Filled.WaterDrop),
    Alerts("预警", Icons.Filled.Warning),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeatherApp(model: WeatherViewModel = viewModel()) {
    val state by model.state.collectAsState()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var cityPickerOpen by rememberSaveable { mutableStateOf(false) }
    val requestLocation = rememberLocationRequester(model)

    val current = state.realtime?.optJSONObject("result")?.optJSONObject("realtime")
    val card = state.card?.optJSONObject("result")
    val minutely = state.minutely?.optJSONObject("result")?.optJSONObject("minutely")
    val alerts = card?.optJSONObject("alert")?.optJSONArray("content")
    val hourly = card?.optJSONObject("hourly")?.optJSONArray("precipitation")

    NavigationSuiteScaffold(
        navigationItems = {
            AppTab.entries.forEachIndexed { index, tab ->
                NavigationSuiteItem(
                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                    label = { Text(tab.label) },
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                )
            }
        },
    ) {
        Scaffold { padding ->
            BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
                val columnCount = when {
                    maxWidth >= 840.dp -> 3
                    maxWidth >= 600.dp -> 2
                    else -> 1
                }
                val spacing = when {
                    maxWidth >= 840.dp -> 24.dp
                    maxWidth >= 600.dp -> 20.dp
                    else -> 12.dp
                }
                val contentWidth = maxWidth.coerceAtMost(1120.dp)

                PullToRefreshBox(
                    isRefreshing = state.loading && state.realtime != null,
                    onRefresh = { model.refresh(state.longitude, state.latitude, force = true) },
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columnCount),
                        modifier = Modifier.widthIn(max = contentWidth).fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = spacing, vertical = spacing),
                        horizontalArrangement = Arrangement.spacedBy(spacing),
                        verticalArrangement = Arrangement.spacedBy(spacing),
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Header(
                                city = state.city,
                                updatedAt = state.updatedAt,
                                onChooseCity = { cityPickerOpen = true },
                                onLocate = requestLocation,
                                onRefresh = { model.refresh(state.longitude, state.latitude, force = true) },
                            )
                        }
                        state.locationError?.let { message ->
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                InfoCard("位置提示", message)
                            }
                        }
                        if (state.loading && state.realtime == null) {
                            item(span = { GridItemSpan(maxLineSpan) }) { LoadingBlock() }
                        }
                        state.error?.let { message ->
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                InfoCard("暂时无法获取天气", message)
                            }
                        }

                        when (AppTab.entries[selectedTab]) {
                            AppTab.Weather -> {
                                current?.let { weather ->
                                    item(key = "current-weather", span = { GridItemSpan(maxLineSpan) }) {
                                        CurrentWeather(weather)
                                    }
                                }
                                card?.optString("forecast_keypoint")
                                    ?.takeIf(String::isNotBlank)?.let { keypoint ->
                                        item(key = "forecast-keypoint", span = { GridItemSpan(maxLineSpan) }) {
                                            InfoCard("天气提示", keypoint)
                                        }
                                    }
                                minutely?.let { data ->
                                    item(key = "minutely-summary") { MinutelyCard(data) }
                                }
                                if (alerts != null && alerts.length() > 0) {
                                    item(key = "alerts-summary", span = { GridItemSpan(maxLineSpan) }) {
                                        AlertCard(alerts)
                                    }
                                }
                            }

                            AppTab.Precipitation -> {
                                minutely?.let { data ->
                                    item(key = "minutely-detail", span = { GridItemSpan(maxLineSpan) }) {
                                        MinutelyCard(data)
                                    }
                                }
                                if (hourly != null && hourly.length() > 0) {
                                    item(key = "hourly-precipitation", span = { GridItemSpan(maxLineSpan) }) {
                                        HourlyPrecipitationCard(hourly)
                                    }
                                }
                                if (minutely == null && (hourly == null || hourly.length() == 0)) {
                                    item(span = { GridItemSpan(maxLineSpan) }) {
                                        InfoCard("降水", "暂时没有可用的降水数据，下拉可重新获取。")
                                    }
                                }
                            }

                            AppTab.Alerts -> {
                                item(key = "alerts-full", span = { GridItemSpan(maxLineSpan) }) {
                                    AlertCard(alerts ?: JSONArray())
                                }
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
            error = state.searchError,
            onQueryChange = model::searchCities,
            onSelect = { city -> model.selectCity(city); cityPickerOpen = false },
            onDismiss = { model.cancelSearch(); cityPickerOpen = false },
        )
    }
}

@Composable
private fun Header(
    city: String,
    updatedAt: Long?,
    onChooseCity: () -> Unit,
    onLocate: () -> Unit,
    onRefresh: () -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).clickable(onClick = onChooseCity).padding(vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = city,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Filled.Search,
                    contentDescription = "搜索城市",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = updatedAt?.let { "更新于 ${formatClock(it)}" } ?: "数据来自彩云天气",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onLocate) {
            Icon(Icons.Filled.MyLocation, contentDescription = "定位到当前位置")
        }
        IconButton(onClick = onRefresh) {
            Icon(Icons.Filled.Refresh, contentDescription = "刷新天气")
        }
    }
}

@Composable
private fun LoadingBlock() {
    Column(
        Modifier.fillMaxWidth().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Text("正在获取天气…", Modifier.padding(top = 12.dp))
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
                if (searching) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(top = 14.dp).size(20.dp),
                    )
                }
                error?.let {
                    Text(it, Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.error)
                }
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(cities, key = { city -> "${city.longitude},${city.latitude}" }) { city ->
                        ListItem(
                            headlineContent = { Text(city.name) },
                            supportingContent = { if (city.address.isNotBlank()) Text(city.address) },
                            leadingContent = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                            modifier = Modifier.clickable { onSelect(city) },
                        )
                        HorizontalDivider()
                    }
                    if (query.isNotBlank() && cities.isEmpty() && !searching && error == null) {
                        item {
                            Text(
                                "没有找到地点",
                                Modifier.padding(top = 12.dp),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } },
    )
}

@Composable
private fun CurrentWeather(weather: JSONObject) {
    val skycon = weather.optString("skycon", "")
    val temp = weather.optDouble("temperature", Double.NaN)
    val apparent = weather.optDouble("apparent_temperature", Double.NaN)
    val humidity = weather.optDouble("humidity", Double.NaN)
    val wind = weather.optJSONObject("wind")
    val windSpeed = wind?.optDouble("speed", Double.NaN) ?: Double.NaN
    val windDirection = wind?.optDouble("direction", Double.NaN) ?: Double.NaN
    val visibility = weather.optDouble("visibility", Double.NaN)
    val pressure = weather.optDouble("pressure", Double.NaN)
    val air = weather.optJSONObject("air_quality")
    val aqi = air?.optJSONObject("aqi")
    val aqiValue = aqi?.optDouble("chn", Double.NaN) ?: Double.NaN
    val aqiDescription = air?.optJSONObject("description")?.optString("chn").orEmpty()
    val pm25 = air?.optDouble("pm25", Double.NaN) ?: Double.NaN

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(Modifier.fillMaxWidth().padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = WeatherBridge.describeSkycon(skycon.ifBlank { "未知天气" }),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = if (temp.isNaN()) "--°" else "${temp.roundToInt()}°",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Light,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Icon(
                    imageVector = skyconIcon(skycon),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(72.dp),
                )
            }
            Text(
                text = "体感 ${formatNumber(apparent)}°  ·  湿度 ${formatPercent(humidity)}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(20.dp))
            MetricRow(
                first = "风速" to windLabel(windSpeed, windDirection),
                second = "能见度" to if (visibility.isFinite()) "${visibility.roundToInt()} km" else "--",
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(12.dp))
            MetricRow(
                first = "气压" to if (pressure.isFinite()) "${(pressure / 100).roundToInt()} hPa" else "--",
                second = "空气质量" to airQualityLabel(aqiValue, aqiDescription),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            if (pm25.isFinite()) {
                Spacer(Modifier.height(12.dp))
                MetricRow(
                    first = "PM2.5" to "${pm25.roundToInt()} μg/m³",
                    second = "紫外线" to ultravioletLabel(weather),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun MetricRow(first: Pair<String, String>, second: Pair<String, String>, color: Color) {
    Row(Modifier.fillMaxWidth()) {
        MetricCell(first.first, first.second, color, Modifier.weight(1f))
        MetricCell(second.first, second.second, color, Modifier.weight(1f))
    }
}

@Composable
private fun MetricCell(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = color)
        Text(label, style = MaterialTheme.typography.bodySmall, color = color.copy(alpha = 0.72f))
    }
}

@Composable
private fun MinutelyCard(minutely: JSONObject) {
    val probability = minutely.optJSONArray("probability")
    var max = 0.0
    if (probability != null) {
        for (index in 0 until probability.length()) max = maxOf(max, probability.optDouble(index))
    }
    val hasRain = max > 0.0
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = if (hasRain) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        } else {
            CardDefaults.cardColors()
        },
    ) {
        val contentColor = if (hasRain) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text(
                "未来两小时降水",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
            )
            Text(
                minutely.optString("description", "暂无分钟级降水描述"),
                Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor,
            )
            Text(
                "降水概率 ${formatPercent(max)}",
                Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
            )
        }
    }
}

@Composable
private fun HourlyPrecipitationCard(hourly: JSONArray) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text("逐小时降水", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                repeat(minOf(hourly.length(), 12)) { index ->
                    val entry = hourly.optJSONObject(index)
                    if (entry != null) {
                        item {
                            val value = entry.optDouble("value", 0.0)
                            val probabilityValue = entry.optDouble("probability", 0.0)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    formatHour(entry.optString("datetime")),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Icon(
                                    Icons.Filled.WaterDrop,
                                    contentDescription = null,
                                    tint = if (value > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.padding(vertical = 6.dp).size(20.dp),
                                )
                                Text(formatPercent(probabilityValue), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertCard(alerts: JSONArray) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text(
                "天气预警",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            if (alerts.length() == 0) {
                Text(
                    "当前暂无气象预警",
                    Modifier.padding(top = 8.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            } else {
                for (index in 0 until alerts.length()) {
                    val alert = alerts.optJSONObject(index) ?: continue
                    Text(
                        alert.optString("title", "气象预警"),
                        Modifier.padding(top = 10.dp),
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                    Text(
                        alert.optString("description"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.extraLarge) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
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
        if (hasPermission) {
            fetchCurrentLocation(fusedClient, model)
        } else {
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }
}

@Suppress("MissingPermission")
private fun fetchCurrentLocation(client: FusedLocationProviderClient, model: WeatherViewModel) {
    client.lastLocation
        .addOnSuccessListener { location ->
            if (location == null) {
                model.showLocationError("暂时无法获取当前位置，请检查定位服务后重试。")
            } else {
                model.refresh(location.longitude, location.latitude, "当前位置", force = true)
            }
        }
        .addOnFailureListener { error ->
            model.showLocationError(error.message ?: "定位失败，请重试。")
        }
}

private val windDirections = listOf(
    "北", "东北偏北", "东北", "东北偏东", "东", "东南偏东", "东南", "东南偏南",
    "南", "西南偏南", "西南", "西南偏西", "西", "西北偏西", "西北", "西北偏北",
)

private val hourFormatter = DateTimeFormatter.ofPattern("HH:mm")

private fun skyconIcon(skycon: String): ImageVector = when {
    skycon.contains("RAIN") -> Icons.Filled.WaterDrop
    skycon.contains("SNOW") -> Icons.Filled.AcUnit
    skycon.contains("HAZE") || skycon.contains("FOG") -> Icons.Filled.BlurOn
    skycon.contains("WIND") -> Icons.Filled.Air
    skycon == "CLEAR_DAY" || skycon == "CLEAR_NIGHT" -> Icons.Filled.WbSunny
    else -> Icons.Filled.Cloud
}

private fun windLabel(speed: Double, direction: Double): String {
    if (!speed.isFinite()) return "--"
    val directionText = if (direction.isFinite()) windDirections[((direction % 360 + 360) % 360 / 22.5).roundToInt() % 16] else ""
    return "$directionText ${formatNumber(speed)} m/s".trim()
}

private fun airQualityLabel(aqi: Double, description: String): String = when {
    !aqi.isFinite() -> "--"
    description.isNotBlank() -> "${aqi.roundToInt()} $description"
    else -> aqi.roundToInt().toString()
}

private fun ultravioletLabel(weather: JSONObject): String {
    val ultraviolet = weather.optJSONObject("life_index")?.optJSONObject("ultraviolet") ?: return "--"
    val index = ultraviolet.optInt("index", -1)
    if (index < 0) return "--"
    val desc = ultraviolet.optString("desc")
    return if (desc.isBlank()) index.toString() else "$index $desc"
}

private fun formatNumber(value: Double): String =
    if (value.isFinite()) String.format(Locale.US, "%.1f", value) else "--"

private fun formatPercent(value: Double): String {
    if (!value.isFinite()) return "--"
    val percent = if (value <= 1.0) value * 100 else value
    return "${percent.roundToInt()}%"
}

private fun formatClock(timestamp: Long): String =
    Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).format(hourFormatter)

private fun formatHour(value: String): String = runCatching {
    OffsetDateTime.parse(value).format(hourFormatter)
}.recoverCatching {
    LocalDateTime.parse(value).format(hourFormatter)
}.getOrElse {
    value.takeLast(5)
}
