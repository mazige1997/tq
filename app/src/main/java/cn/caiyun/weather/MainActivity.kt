package cn.caiyun.weather

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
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
    Precipitation("降水图", WeatherIcons.WaterDrop),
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
    val darkTheme = isSystemInDarkTheme()
    val skycon = state.weather?.current?.skycon.orEmpty()
    val backdrop = remember(skycon, darkTheme) { weatherBackdrop(skycon, darkTheme) }
    val topColor by animateColorAsState(backdrop[0], tween(600), label = "backdropTop")
    val midColor by animateColorAsState(backdrop[1], tween(600), label = "backdropMid")
    val bottomColor by animateColorAsState(backdrop[2], tween(600), label = "backdropBottom")
    val isWide = layout.columns > 1
    val weather = state.weather
    val currentTab = AppTab.entries.getOrElse(selectedTab) { AppTab.Weather }
    val precipitationTab = currentTab == AppTab.Precipitation
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = precipitationTab && !darkTheme
    }

    CompositionLocalProvider(LocalWeatherLayout provides layout) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        if (precipitationTab) listOf(surfaceColor, surfaceColor) else listOf(topColor, midColor, bottomColor),
                    ),
                ),
        ) {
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
                containerColor = Color.Transparent,
                navigationSuiteColors = if (precipitationTab) {
                    NavigationSuiteDefaults.colors(
                        navigationBarContainerColor = surfaceColor,
                        navigationBarContentColor = onSurfaceColor,
                        shortNavigationBarContainerColor = surfaceColor,
                        shortNavigationBarContentColor = onSurfaceColor,
                        navigationRailContainerColor = surfaceColor,
                        navigationRailContentColor = onSurfaceColor,
                        navigationDrawerContainerColor = surfaceColor,
                        navigationDrawerContentColor = onSurfaceColor,
                    )
                } else {
                    NavigationSuiteDefaults.colors(
                        navigationBarContainerColor = Color.Transparent,
                        navigationBarContentColor = Color.White,
                        shortNavigationBarContainerColor = Color.Transparent,
                        shortNavigationBarContentColor = Color.White,
                        navigationRailContainerColor = Color.Transparent,
                        navigationRailContentColor = Color.White,
                        navigationDrawerContainerColor = Color.Transparent,
                        navigationDrawerContentColor = Color.White,
                    )
                },
            ) {
                Scaffold(containerColor = Color.Transparent) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding)) {
                        WeatherTopBar(
                            city = state.city,
                            locating = state.locating,
                            onChooseCity = { cityPickerOpen = true },
                            onLocate = requestLocation,
                            onRefresh = { model.refresh(state.longitude, state.latitude, force = true) },
                            contentColor = if (precipitationTab) onSurfaceColor else Color.White,
                            accentColor = if (precipitationTab) MaterialTheme.colorScheme.primary else Color.White,
                        )
                        if (precipitationTab && weather != null) {
                            PrecipitationMapPage(
                                weather = weather,
                                centerLon = state.longitude,
                                centerLat = state.latitude,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            PullToRefreshBox(
                                isRefreshing = state.loading && weather != null,
                                onRefresh = { model.refresh(state.longitude, state.latitude, force = true) },
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                WeatherContentGrid(
                                    state = state,
                                    layout = layout,
                                    selectedTab = selectedTab,
                                    isWide = isWide,
                                    onAddCity = { cityPickerOpen = true },
                                    onRefresh = { model.refresh(state.longitude, state.latitude, force = true) },
                                    modifier = Modifier.align(Alignment.TopCenter),
                                )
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
private fun WeatherContentGrid(
    state: WeatherUiState,
    layout: WeatherLayout,
    selectedTab: Int,
    isWide: Boolean,
    onAddCity: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val weather = state.weather
    LazyVerticalGrid(
        columns = GridCells.Fixed(layout.columns),
        modifier = modifier
            .widthIn(max = layout.maxContentWidth)
            .fillMaxWidth(),
        contentPadding = PaddingValues(
            horizontal = layout.horizontalPadding,
            vertical = layout.verticalPadding,
        ),
        horizontalArrangement = Arrangement.spacedBy(layout.cardSpacing),
        verticalArrangement = Arrangement.spacedBy(layout.cardSpacing),
    ) {
        val tab = AppTab.entries.getOrElse(selectedTab) { AppTab.Weather }
        if (tab == AppTab.Weather) {
            item(key = "hero", span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth()) {
                    HeroSkyline(Modifier.matchParentSize())
                    Column(Modifier.fillMaxWidth()) {
                        if (state.loading && weather == null) {
                            LoadingSkeleton()
                        } else {
                            weather?.current?.let { current ->
                                WeatherHeroSection(
                                    current = current,
                                    today = weather?.daily?.firstOrNull(),
                                    wide = isWide,
                                    onAddCity = onAddCity,
                                )
                            }
                            state.locationError?.let { message ->
                                Spacer(Modifier.height(layout.cardSpacing))
                                InfoMessageCard("位置提示", message)
                            }
                            state.error?.let { message ->
                                Spacer(Modifier.height(layout.cardSpacing))
                                InfoMessageCard("暂时无法获取天气", message)
                            }
                            if (weather == null && !state.loading && state.error == null) {
                                Spacer(Modifier.height(layout.cardSpacing))
                                InfoMessageCard("暂时没有数据", "下拉刷新或点击右上角刷新按钮重新获取天气。")
                            }
                        }
                    }
                }
            }
            if (weather != null) {
                item(key = "refresh-pill", span = { GridItemSpan(maxLineSpan) }) {
                    Box(Modifier.fillMaxWidth()) {
                        RefreshPill(onClick = onRefresh)
                    }
                }
                weather.keypoint?.let { keypoint ->
                    item(key = "keypoint", span = { GridItemSpan(maxLineSpan) }) {
                        KeypointCard(keypoint)
                    }
                }
                if (weather.alerts.isNotEmpty()) {
                    item(key = "alert-banner", span = { GridItemSpan(maxLineSpan) }) {
                        AlertBannerCard(weather.alerts.first())
                    }
                }
                if (weather.daily.isNotEmpty()) {
                    item(key = "daily-strip", span = { GridItemSpan(maxLineSpan) }) {
                        DailyMiniStripCard(
                            daily = weather.daily,
                            todayAqi = weather.current?.aqi,
                            aqiDescription = weather.current?.aqiDescription.orEmpty(),
                        )
                    }
                }
                if (weather.hourly.isNotEmpty()) {
                    item(key = "hourly", span = { GridItemSpan(maxLineSpan) }) {
                        HourlyScrollCard(weather.hourly)
                    }
                    item(key = "trend", span = { if (isWide) GridItemSpan(1) else GridItemSpan(maxLineSpan) }) {
                        TemperatureTrendCard(weather.hourly)
                    }
                }
                weather.current?.let { current ->
                    item(key = "pro-data", span = { if (isWide) GridItemSpan(1) else GridItemSpan(maxLineSpan) }) {
                        ProDataCard(current)
                    }
                    item(key = "air-quality", span = { if (isWide) GridItemSpan(1) else GridItemSpan(maxLineSpan) }) {
                        AirQualityCard(current)
                    }
                    item(key = "life-guide", span = { GridItemSpan(maxLineSpan) }) {
                        LifeGuideCard(current)
                    }
                }
            }
        } else if (weather == null) {
            item(key = "state", span = { GridItemSpan(maxLineSpan) }) {
                WeatherStateBlock(state)
            }
        } else {
            when (tab) {
                AppTab.Precipitation -> {
                    val minutely = weather.minutely
                    val hourly = weather.hourly
                    if (minutely != null || hourly.isNotEmpty()) {
                        item(key = "rain-timeline", span = { GridItemSpan(maxLineSpan) }) {
                            PrecipitationTimelineCard(minutely, hourly)
                        }
                    }
                    weather.keypoint?.let { keypoint ->
                        item(key = "rain-keypoint", span = { GridItemSpan(maxLineSpan) }) {
                            KeypointCard(keypoint)
                        }
                    }
                    if (hourly.isNotEmpty()) {
                        item(key = "rain-hourly", span = { GridItemSpan(maxLineSpan) }) {
                            HourlyPrecipitationCard(hourly)
                        }
                    }
                    if (weather.daily.isNotEmpty()) {
                        item(key = "rain-daily", span = { GridItemSpan(maxLineSpan) }) {
                            DailyPrecipitationCard(weather.daily)
                        }
                    }
                    if (minutely == null && hourly.isEmpty()) {
                        item(key = "rain-empty", span = { GridItemSpan(maxLineSpan) }) {
                            InfoMessageCard("降水预报", "暂时没有可用的降水数据，下拉可重新获取。")
                        }
                    }
                }
                AppTab.Alerts -> {
                    item(key = "alerts-full", span = { GridItemSpan(maxLineSpan) }) {
                        AlertsTabContent(weather.alerts)
                    }
                }
                AppTab.Weather -> Unit
            }
        }
    }
}

@Composable
private fun WeatherStateBlock(state: WeatherUiState, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when {
            state.loading -> LoadingSkeleton()
            state.error != null -> InfoMessageCard("暂时无法获取天气", state.error ?: "天气服务暂时不可用")
            else -> InfoMessageCard("暂时没有数据", "下拉刷新或点击右上角刷新按钮重新获取天气。")
        }
    }
}

@Composable
private fun WeatherTopBar(
    city: String,
    locating: Boolean,
    onChooseCity: () -> Unit,
    onLocate: () -> Unit,
    onRefresh: () -> Unit,
    contentColor: Color,
    accentColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(MaterialTheme.shapes.large)
                .clickable(onClick = onChooseCity)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = WeatherIcons.LocationOn,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "彩云天气",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = city,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Icon(
                imageVector = WeatherIcons.ArrowDropDown,
                contentDescription = "选择城市",
                tint = contentColor.copy(alpha = 0.85f),
                modifier = Modifier.size(22.dp),
            )
        }
        IconButton(onClick = onLocate) {
            if (locating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = accentColor,
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = WeatherIcons.MyLocation,
                    contentDescription = "定位到当前位置",
                    tint = accentColor,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        IconButton(onClick = onRefresh) {
            Icon(
                imageVector = WeatherIcons.Refresh,
                contentDescription = "刷新天气",
                tint = accentColor,
                modifier = Modifier.size(22.dp),
            )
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
