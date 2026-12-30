package cn.caiyun.weather

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { WeatherTheme { WeatherApp() } }
    }
}

private enum class AppTab(val label: String, val icon: ImageVector) {
    Weather("天气", WeatherIcons.WbSunny),
    Precipitation("降水", WeatherIcons.WaterDrop),
    Alerts("预警", WeatherIcons.Warning),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeatherApp(model: WeatherViewModel = viewModel()) {
    val state by model.state.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var cityPickerOpen by rememberSaveable { mutableStateOf(false) }
    val layout = rememberWeatherLayout()
    val requestLocation = rememberLocationRequester(model)

    CompositionLocalProvider(LocalWeatherLayout provides layout) {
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
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            Scaffold(containerColor = Color.Transparent) { padding ->
                val weather = state.weather
                PullToRefreshBox(
                    isRefreshing = state.loading && weather != null,
                    onRefresh = { model.refresh(state.longitude, state.latitude, force = true) },
                    modifier = Modifier.fillMaxSize().padding(padding),
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(layout.columns),
                        modifier = Modifier
                            .widthIn(max = layout.maxContentWidth)
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                        contentPadding = PaddingValues(
                            horizontal = layout.horizontalPadding,
                            vertical = layout.verticalPadding,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(layout.cardSpacing),
                        verticalArrangement = Arrangement.spacedBy(layout.cardSpacing),
                    ) {
                        item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
                            WeatherHeader(
                                city = state.city,
                                updatedAt = state.updatedAt,
                                locating = state.locating,
                                onChooseCity = { cityPickerOpen = true },
                                onLocate = requestLocation,
                                onRefresh = { model.refresh(state.longitude, state.latitude, force = true) },
                            )
                        }
                        state.locationError?.let { message ->
                            item(key = "location-error", span = { GridItemSpan(maxLineSpan) }) {
                                InfoMessageCard("位置提示", message)
                            }
                        }
                        if (state.loading && weather == null) {
                            item(key = "loading", span = { GridItemSpan(maxLineSpan) }) { LoadingSkeleton() }
                        }
                        state.error?.let { message ->
                            item(key = "error", span = { GridItemSpan(maxLineSpan) }) {
                                InfoMessageCard("暂时无法获取天气", message)
                            }
                        }

                        when (AppTab.entries.getOrElse(selectedTab) { AppTab.Weather }) {
                            AppTab.Weather -> {
                                weather?.current?.let { current ->
                                    item(key = "hero", span = { GridItemSpan(maxLineSpan) }) {
                                        WeatherHeroCard(current, weather?.daily?.firstOrNull())
                                    }
                                }
                                if (weather != null && weather.alerts.isNotEmpty()) {
                                    item(key = "alerts-summary", span = { GridItemSpan(maxLineSpan) }) {
                                        AlertsCard(weather.alerts)
                                    }
                                }
                                if (weather != null && weather.hourly.isNotEmpty()) {
                                    item(key = "hourly", span = { GridItemSpan(maxLineSpan) }) {
                                        HourlyForecastCard(weather.hourly)
                                    }
                                    item(key = "temperature-trend", span = { GridItemSpan(maxLineSpan) }) {
                                        TemperatureTrendCard(weather.hourly)
                                    }
                                }
                                if (weather != null && weather.daily.isNotEmpty()) {
                                    item(key = "daily", span = { GridItemSpan(maxLineSpan) }) {
                                        DailyForecastCard(weather.daily)
                                    }
                                }
                                val halfSpan = layout.columns > 1
                                weather?.minutely?.let { minutely ->
                                    item(key = "minutely", span = { if (halfSpan) GridItemSpan(1) else GridItemSpan(maxLineSpan) }) {
                                        MinutelyCard(minutely)
                                    }
                                }
                                weather?.current?.let { current ->
                                    item(key = "air-quality", span = { if (halfSpan) GridItemSpan(1) else GridItemSpan(maxLineSpan) }) {
                                        AirQualityCard(current)
                                    }
                                }
                                weather?.keypoint?.let { keypoint ->
                                    val thirdSpan = layout.columns > 2
                                    item(key = "keypoint", span = { if (thirdSpan) GridItemSpan(1) else GridItemSpan(maxLineSpan) }) {
                                        KeypointCard(keypoint)
                                    }
                                }
                                weather?.current?.let { current ->
                                    item(key = "details", span = { GridItemSpan(maxLineSpan) }) {
                                        WeatherDetailsCard(current, layout.metricColumns)
                                    }
                                }
                            }

                            AppTab.Precipitation -> {
                                val minutely = weather?.minutely
                                val hourly = weather?.hourly.orEmpty()
                                val daily = weather?.daily.orEmpty()
                                if (minutely != null) {
                                    item(key = "precip-minutely", span = { GridItemSpan(maxLineSpan) }) {
                                        MinutelyCard(minutely, expanded = true)
                                    }
                                }
                                if (hourly.isNotEmpty()) {
                                    item(key = "precip-hourly", span = { GridItemSpan(maxLineSpan) }) {
                                        HourlyPrecipitationCard(hourly)
                                    }
                                }
                                if (daily.isNotEmpty()) {
                                    item(key = "precip-daily", span = { GridItemSpan(maxLineSpan) }) {
                                        DailyPrecipitationCard(daily)
                                    }
                                }
                                if (minutely == null && hourly.isEmpty() && !state.loading) {
                                    item(key = "precip-empty", span = { GridItemSpan(maxLineSpan) }) {
                                        InfoMessageCard("降水预报", "暂时没有可用的降水数据，下拉可重新获取。")
                                    }
                                }
                            }

                            AppTab.Alerts -> {
                                item(key = "alerts-full", span = { GridItemSpan(maxLineSpan) }) {
                                    if (weather == null) {
                                        InfoMessageCard(
                                            title = "天气预警",
                                            body = if (state.loading) "正在获取预警数据…" else "暂无预警数据",
                                        )
                                    } else {
                                        AlertsCard(weather.alerts)
                                    }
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
private fun WeatherHeader(
    city: String,
    updatedAt: Long?,
    locating: Boolean,
    onChooseCity: () -> Unit,
    onLocate: () -> Unit,
    onRefresh: () -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val shape = MaterialTheme.shapes.large
        Surface(
            shape = shape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .weight(1f)
                .clip(shape)
                .clickable(onClick = onChooseCity),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = WeatherIcons.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(6.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = city,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = updatedAt?.let { "更新于 ${formatClock(it)}" } ?: "数据来自彩云天气",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = WeatherIcons.ArrowDropDown,
                    contentDescription = "选择城市",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(6.dp))
        IconButton(onClick = onLocate) {
            if (locating) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Icon(WeatherIcons.MyLocation, contentDescription = "定位到当前位置")
            }
        }
        IconButton(onClick = onRefresh) {
            Icon(WeatherIcons.Refresh, contentDescription = "刷新天气")
        }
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
    var query by rememberSaveable { mutableStateOf("") }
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
                    leadingIcon = { Icon(WeatherIcons.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = ""; onQueryChange("") }) {
                                Icon(WeatherIcons.Clear, contentDescription = "清空")
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onQueryChange(query) }),
                )
                if (searching) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    }
                }
                error?.let {
                    Text(
                        text = it,
                        modifier = Modifier.padding(top = 10.dp),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (cities.isNotEmpty()) {
                    LazyColumn(Modifier.heightIn(max = 360.dp)) {
                        itemsIndexed(cities, key = { index, _ -> index }) { _, city ->
                            ListItem(
                                headlineContent = {
                                    Text(city.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                },
                                supportingContent = city.address.takeIf { it.isNotBlank() }?.let { address ->
                                    {
                                        Text(address, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                },
                                leadingContent = { Icon(WeatherIcons.LocationOn, contentDescription = null) },
                                modifier = Modifier.clickable { onSelect(city) },
                            )
                            HorizontalDivider()
                        }
                    }
                }
                if (query.isNotBlank() && cities.isEmpty() && !searching && error == null) {
                    Text(
                        text = "没有找到地点",
                        modifier = Modifier.padding(top = 12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } },
    )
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

@SuppressLint("MissingPermission")
private fun fetchCurrentLocation(client: FusedLocationProviderClient, model: WeatherViewModel) {
    model.setLocating(true)
    client.lastLocation
        .addOnSuccessListener { location ->
            if (location != null) {
                model.refresh(location.longitude, location.latitude, "当前位置", force = true)
            } else {
                requestFreshLocation(client, model)
            }
        }
        .addOnFailureListener {
            requestFreshLocation(client, model)
        }
}

@SuppressLint("MissingPermission")
private fun requestFreshLocation(client: FusedLocationProviderClient, model: WeatherViewModel) {
    val cancellation = CancellationTokenSource()
    client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellation.token)
        .addOnSuccessListener { location ->
            if (location != null) {
                model.refresh(location.longitude, location.latitude, "当前位置", force = true)
            } else {
                model.showLocationError("暂时无法获取当前位置，请检查定位服务后重试。")
            }
        }
        .addOnFailureListener { error ->
            model.showLocationError(error.message ?: "定位失败，请重试。")
        }
}
