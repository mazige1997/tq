package cn.caiyun.weather

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * 独立的城市搜索页（对应官方 AddressActivity）：返回箭头 + 圆角搜索框“输入地址” + 分类标签，
 * 空查询时展示“当前位置”与“最近记录”（可清除记录、收藏），输入时展示搜索结果列表。
 * 点击“当前位置”会重新定位设备并刷新天气。
 */
@Composable
internal fun CitySearchPage(
    state: WeatherUiState,
    onQueryChange: (String) -> Unit,
    onSelect: (City) -> Unit,
    onLocate: () -> Unit,
    onClearRecent: () -> Unit,
    onToggleFavorite: (City) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var query by rememberSaveable { mutableStateOf("") }
    var notice by remember { mutableStateOf<String?>(null) }
    val focusRequester = remember { FocusRequester() }
    val dark = isSystemInDarkTheme()
    val fieldColor = if (dark) MaterialTheme.colorScheme.surfaceContainerHigh else Color(0xFFECEEF0)
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .imePadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = WeatherIcons.ArrowBack,
                    contentDescription = "返回",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp),
                )
            }
            Surface(
                modifier = Modifier.weight(1f).height(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = fieldColor,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = "输入地址",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it; onQueryChange(it) },
                            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        )
                    }
                    if (query.isNotEmpty()) {
                        Icon(
                            imageVector = WeatherIcons.Clear,
                            contentDescription = "清空",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .clickable {
                                    query = ""
                                    onQueryChange("")
                                },
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = WeatherIcons.Whatshot,
                    contentDescription = null,
                    tint = Color(0xFFFF6D00),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "推荐",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            listOf("台风路径", "驾驶天气", "降水图", "空气质量").forEach { label ->
                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.clip(CircleShape).clickable { notice = "「$label」分类暂未开放" },
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        if (query.isBlank()) {
            val currentPlace = City(
                name = state.city,
                address = state.cityDetail,
                longitude = state.longitude,
                latitude = state.latitude,
            )
            LazyColumn(Modifier.fillMaxSize()) {
                item(key = "current-header") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = WeatherIcons.NearMe,
                            contentDescription = null,
                            tint = Color(0xFF009E6A),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "当前位置",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                item(key = "current-place") {
                    CurrentPlaceRow(
                        state = state,
                        favorite = state.favoriteCities.any { it.samePlace(currentPlace) },
                        onClick = onLocate,
                        onToggleFavorite = { onToggleFavorite(currentPlace) },
                        onNotice = { notice = it },
                    )
                }
                item(key = "divider-1") {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    )
                }
                item(key = "recent-header") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "最近记录",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        if (state.recentCities.isNotEmpty()) {
                            Text(
                                text = "清除记录",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(onClick = onClearRecent)
                                    .padding(4.dp),
                            )
                        }
                    }
                }
                if (state.recentCities.isEmpty()) {
                    item(key = "recent-empty") {
                        Text(
                            text = "暂无搜索记录",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
                        )
                    }
                } else {
                    itemsIndexed(
                        state.recentCities,
                        key = { index, city -> "recent-$index-${city.name}" },
                    ) { index, city ->
                        PlaceResultRow(
                            city = city,
                            favorite = state.favoriteCities.any { it.samePlace(city) },
                            onClick = { onSelect(city) },
                            onToggleFavorite = { onToggleFavorite(city) },
                        )
                        if (index < state.recentCities.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            )
                        }
                    }
                }
            }
        } else {
            when {
                state.searching -> Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                }

                state.searchError != null -> Text(
                    text = state.searchError ?: "城市搜索失败",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )

                state.cities.isEmpty() -> Text(
                    text = "没有找到地点",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )

                else -> LazyColumn(Modifier.fillMaxSize()) {
                    itemsIndexed(
                        state.cities,
                        key = { index, city -> "result-$index-${city.name}" },
                    ) { index, city ->
                        PlaceResultRow(
                            city = city,
                            favorite = state.favoriteCities.any { it.samePlace(city) },
                            onClick = { onSelect(city) },
                            onToggleFavorite = { onToggleFavorite(city) },
                        )
                        if (index < state.cities.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            )
                        }
                    }
                }
            }
        }
    }
    notice?.let { message ->
        AlertDialog(
            onDismissRequest = { notice = null },
            title = { Text("提示") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { notice = null }) { Text("知道了") } },
        )
    }
}

@Composable
private fun CurrentPlaceRow(
    state: WeatherUiState,
    favorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onNotice: (String) -> Unit,
) {
    // 只有当前展示的天气确实是设备定位时，才在“当前位置”旁显示其温度
    val current = state.weather?.current?.takeIf { state.isDeviceLocation }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !state.locating, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = if (state.locating) "正在定位…" else DEVICE_LOCATION_CITY,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = when {
                    state.locating -> "正在获取设备位置"
                    state.isDeviceLocation -> "已定位，点击可重新定位并刷新天气"
                    else -> "点击定位并刷新天气"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (current != null) {
            Icon(
                imageVector = skyconIcon(current.skycon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = formatTemperature(current.temperature),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Normal,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SmallActionButton(
                label = "收藏",
                icon = if (favorite) WeatherIcons.Star else WeatherIcons.StarBorder,
                active = favorite,
                onClick = onToggleFavorite,
            )
            SmallActionButton(
                label = "通知",
                icon = WeatherIcons.Notifications,
                active = state.weather?.alerts?.isNotEmpty() == true,
                onClick = { onNotice("预警通知暂未开放") },
            )
        }
    }
}

@Composable
private fun PlaceResultRow(
    city: City,
    favorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = city.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (city.address.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = city.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        SmallActionButton(
            label = "收藏",
            icon = if (favorite) WeatherIcons.Star else WeatherIcons.StarBorder,
            active = favorite,
            onClick = onToggleFavorite,
        )
    }
}

@Composable
private fun SmallActionButton(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
) {
    val tint = if (active) Color(0xFF009E6A) else MaterialTheme.colorScheme.onSurfaceVariant
    val background = if (active) Color(0xFFE3F6EC) else MaterialTheme.colorScheme.surfaceContainerHigh
    Column(
        modifier = Modifier
            .width(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
        )
    }
}
