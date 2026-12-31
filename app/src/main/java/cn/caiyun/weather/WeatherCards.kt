package cn.caiyun.weather

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private data class HeroMetric(
    val icon: ImageVector,
    val value: String,
    val label: String,
    val onClick: () -> Unit,
)

private data class MetricDetail(
    val title: String,
    val rows: List<Pair<String, String>>,
)

/**
 * 仿彩云天气首页主视觉：居中大温度、天气现象、2x2 半透明毛玻璃指标卡（宽屏为 1x4）、
 * 虚线“添加城市”按钮。背景渐变与天际线由外层容器绘制。
 */
@Composable
internal fun WeatherHeroSection(
    current: CurrentWeather,
    today: DailyForecast?,
    wide: Boolean,
    onAddCity: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var detail by remember { mutableStateOf<MetricDetail?>(null) }
    val todayRange = if (today?.tempMax != null && today.tempMin != null) {
        "最高 ${formatTemperature(today.tempMax)} · 最低 ${formatTemperature(today.tempMin)}"
    } else {
        null
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                text = formatTemperatureValue(current.temperature),
                fontSize = if (wide) 116.sp else 100.sp,
                lineHeight = if (wide) 120.sp else 104.sp,
                fontWeight = FontWeight.Light,
                color = Color.White,
            )
            Text(
                text = "°",
                fontSize = if (wide) 50.sp else 42.sp,
                lineHeight = if (wide) 54.sp else 46.sp,
                fontWeight = FontWeight.Light,
                color = Color.White,
                modifier = Modifier.padding(top = if (wide) 14.dp else 10.dp),
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(CircleShape)
                .clickable { detail = conditionDetail(current, today) }
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Icon(
                imageVector = skyconIcon(current.skycon),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = current.condition,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = Color.White,
            )
            Icon(
                imageVector = WeatherIcons.ArrowDropDown,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(20.dp).rotate(-90f),
            )
        }
        if (todayRange != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = todayRange,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.86f),
            )
        }
        Spacer(Modifier.height(18.dp))
        val metrics = listOf(
            HeroMetric(
                icon = WeatherIcons.Thermostat,
                value = formatTemperature(current.apparentTemperature),
                label = "体感",
                onClick = {
                    detail = MetricDetail(
                        title = "体感温度",
                        rows = listOf(
                            "体感温度" to formatTemperature(current.apparentTemperature),
                            "实际温度" to formatTemperature(current.temperature),
                            "露点温度" to formatTemperature(current.dewpoint),
                        ),
                    )
                },
            ),
            HeroMetric(
                icon = WeatherIcons.Air,
                value = windStrengthLabel(current.windSpeed, current.windDirection),
                label = gustLabel(current.gust),
                onClick = {
                    detail = MetricDetail(
                        title = "风",
                        rows = listOf(
                            "风向" to windDirectionLabel(current.windDirection).ifBlank { "--" },
                            "风速" to formatWindSpeed(current.windSpeed),
                            "阵风" to gustLabel(current.gust),
                            "风力等级" to (beaufortLevel(current.windSpeed)?.let { "$it 级" } ?: "--"),
                        ),
                    )
                },
            ),
            HeroMetric(
                icon = WeatherIcons.WaterDrop,
                value = formatPercent(current.humidity),
                label = "湿度",
                onClick = {
                    detail = MetricDetail(
                        title = "湿度",
                        rows = listOf(
                            "相对湿度" to formatPercent(current.humidity),
                            "露点温度" to formatTemperature(current.dewpoint),
                            "云量" to formatPercent(current.cloudrate),
                        ),
                    )
                },
            ),
            HeroMetric(
                icon = WeatherIcons.Eco,
                value = aqiHeroValue(current),
                label = "空气质量",
                onClick = {
                    detail = MetricDetail(
                        title = "空气质量",
                        rows = listOf(
                            "AQI" to (current.aqi?.takeIf { it.isFinite() }?.roundToInt()?.toString() ?: "--"),
                            "等级" to aqiLevelLabel(current.aqi, current.aqiDescription),
                            "PM2.5" to formatPm25(current.pm25),
                            "PM10" to formatPm25(current.pm10),
                        ),
                    )
                },
            ),
        )
        if (wide) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                metrics.forEach { metric -> FrostedMetricCard(metric, Modifier.weight(1f)) }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                metrics.chunked(2).forEach { rowItems ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowItems.forEach { metric -> FrostedMetricCard(metric, Modifier.weight(1f)) }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        AddCityButton(onClick = onAddCity)
    }

    detail?.let { selected ->
        AlertDialog(
            onDismissRequest = { detail = null },
            title = { Text(selected.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    selected.rows.forEach { (label, value) ->
                        Row(Modifier.fillMaxWidth()) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = value,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { detail = null }) { Text("关闭") } },
        )
    }
}

private fun aqiHeroValue(current: CurrentWeather): String {
    val label = aqiLevelLabel(current.aqi, current.aqiDescription).removeSuffix("污染")
    val value = current.aqi?.takeIf { it.isFinite() }?.roundToInt()?.toString()
    return if (value != null) "$value $label" else label
}

private fun conditionDetail(current: CurrentWeather, today: DailyForecast?): MetricDetail {
    val rows = buildList {
        add("天气现象" to current.condition)
        add("当前温度" to formatTemperature(current.temperature))
        add("体感温度" to formatTemperature(current.apparentTemperature))
        if (today?.tempMax != null && today.tempMin != null) {
            add("今日范围" to "${formatTemperature(today.tempMin)} ~ ${formatTemperature(today.tempMax)}")
        }
        add("相对湿度" to formatPercent(current.humidity))
        add("能见度" to formatVisibility(current.visibility))
        add("气压" to formatPressure(current.pressure))
    }
    return MetricDetail("当前天气", rows)
}

@Composable
private fun FrostedMetricCard(metric: HeroMetric, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .height(74.dp)
            .clip(MaterialTheme.shapes.large)
            .background(Color.White.copy(alpha = 0.16f))
            .clickable(onClick = metric.onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = metric.icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = metric.value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = metric.label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.76f),
                maxLines = 1,
            )
        }
        Icon(
            imageVector = WeatherIcons.ArrowDropDown,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.6f),
            modifier = Modifier.size(18.dp).rotate(-90f),
        )
    }
}

@Composable
private fun AddCityButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.78f),
                radius = size.minDimension / 2f - 1.5.dp.toPx(),
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(6.dp.toPx(), 5.dp.toPx()),
                        0f,
                    ),
                ),
            )
        }
        Icon(
            imageVector = WeatherIcons.Add,
            contentDescription = "添加城市",
            tint = Color.White,
            modifier = Modifier.size(22.dp),
        )
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(top = 4.dp, end = 4.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(Color(0xFFFF5252)),
        )
    }
}

@Composable
internal fun RefreshPill(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier.clip(CircleShape).clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = WeatherIcons.Refresh,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "刷新天气",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
internal fun KeypointCard(keypoint: String, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(layout.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = WeatherIcons.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = keypoint,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
internal fun AlertBannerCard(
    alert: WeatherAlert,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
) {
    val layout = LocalWeatherLayout.current
    var showDetail by remember { mutableStateOf(false) }
    val dark = isSystemInDarkTheme()
    val container = if (dark) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else Color(0xFFE8F7EF)
    val accent = if (dark) MaterialTheme.colorScheme.primary else Color(0xFF009E6A)
    val content = if (dark) MaterialTheme.colorScheme.onPrimaryContainer else Color(0xFF16332A)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = container),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(layout.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = WeatherIcons.Warning,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = alert.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = content,
                    maxLines = if (expanded) 3 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (alert.description.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = alert.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = content.copy(alpha = 0.82f),
                        maxLines = if (expanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (!expanded) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = accent,
                    contentColor = Color.White,
                    modifier = Modifier.clip(CircleShape).clickable { showDetail = true },
                ) {
                    Text(
                        text = "详情",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
    if (showDetail) {
        AlertDialog(
            onDismissRequest = { showDetail = false },
            title = { Text(alert.title) },
            text = {
                Column {
                    if (alert.severity.isNotBlank()) {
                        Text(
                            text = "预警等级：${alert.severity}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    Text(
                        text = alert.description.ifBlank { "暂无详细描述" },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = { TextButton(onClick = { showDetail = false }) { Text("关闭") } },
        )
    }
}

@Composable
internal fun AlertsTabContent(alerts: List<WeatherAlert>, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    if (alerts.isEmpty()) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(layout.cardPadding + 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = WeatherIcons.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "当前暂无气象预警",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "请留意天气变化，下拉可刷新最新预警信息。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(layout.cardSpacing)) {
        alerts.forEach { alert -> AlertBannerCard(alert, expanded = true) }
    }
}

@Composable
internal fun DailyMiniStripCard(
    daily: List<DailyForecast>,
    todayAqi: Double?,
    aqiDescription: String,
    modifier: Modifier = Modifier,
) {
    if (daily.isEmpty()) return
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        LazyRow(
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(daily, key = { index, _ -> index }) { index, day ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Column(Modifier.width(150.dp).padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${formatTemperature(day.tempMin)}~${formatTemperature(day.tempMax)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = skyconIcon(day.skycon),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = day.dateLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (index == 0 && todayAqi != null) {
                                Spacer(Modifier.width(6.dp))
                                AqiTag(todayAqi, aqiDescription)
                            }
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = WeatherBridge.describeSkycon(day.skycon).ifBlank { "--" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AqiTag(aqi: Double, description: String) {
    val dark = isSystemInDarkTheme()
    val color = aqiLevelColor(aqi, dark)
    val label = aqiLevelLabel(aqi, description).removeSuffix("污染")
    Surface(
        shape = MaterialTheme.shapes.small,
        color = color.copy(alpha = 0.16f),
        contentColor = color,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
        )
    }
}

@Composable
internal fun HourlyScrollCard(hourly: List<HourlyForecast>, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    val items = remember(hourly) { hourly.take(24) }
    if (items.isEmpty()) return
    val primary = MaterialTheme.colorScheme.primary
    val variant = MaterialTheme.colorScheme.onSurfaceVariant
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "逐小时预报",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "未来 24 小时",
                    style = MaterialTheme.typography.bodySmall,
                    color = variant,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items.forEachIndexed { index, item ->
                    val rain = item.skycon.contains("RAIN") || item.skycon.contains("STORM") ||
                        (item.precipitationProbability ?: 0.0) >= 0.4
                    Column(Modifier.width(64.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (index == 0) "现在" else item.timeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (index == 0) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (index == 0) MaterialTheme.colorScheme.onSurface else variant,
                        )
                        Spacer(Modifier.height(8.dp))
                        Icon(
                            imageVector = skyconIcon(item.skycon),
                            contentDescription = null,
                            tint = if (rain) primary else variant,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = formatTemperature(item.temperature),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Box(Modifier.height(14.dp), contentAlignment = Alignment.Center) {
                            val probability = item.precipitationProbability
                            if (probability != null && probability.isFinite() && probability > 0.05) {
                                Text(
                                    text = formatPercent(probability),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = primary,
                                )
                            }
                        }
                        Text(
                            text = WeatherBridge.describeSkycon(item.skycon).ifBlank { "--" },
                            style = MaterialTheme.typography.labelSmall,
                            color = variant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (item.windSpeed != null) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = windStrengthLabel(item.windSpeed, item.windDirection),
                                style = MaterialTheme.typography.labelSmall,
                                color = variant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun TemperatureTrendCard(hourly: List<HourlyForecast>, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    val items = remember(hourly) {
        hourly.take(24).mapNotNull { item ->
            val temperature = item.temperature?.takeIf { it.isFinite() } ?: return@mapNotNull null
            item.timeLabel to temperature
        }
    }
    if (items.size < 3) return
    val temperatures = items.map { it.second }
    val minTemp = temperatures.min()
    val maxTemp = temperatures.max()
    val lineColor = MaterialTheme.colorScheme.primary
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "温度趋势",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "最高 ${formatTemperature(maxTemp)}  最低 ${formatTemperature(minTemp)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = labelColor,
                )
            }
            Spacer(Modifier.height(12.dp))
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(if (layout.isCompact) 104.dp else 124.dp),
            ) {
                val chartTop = 10.dp.toPx()
                val chartBottom = size.height - 8.dp.toPx()
                val chartHeight = chartBottom - chartTop
                val span = (maxTemp - minTemp).takeIf { it > 0.5 } ?: 1.0
                fun pointAt(index: Int): Offset {
                    val x = size.width * index / (temperatures.size - 1)
                    val ratio = ((temperatures[index] - minTemp) / span).coerceIn(0.0, 1.0).toFloat()
                    return Offset(x, chartTop + chartHeight * (1f - ratio))
                }
                val linePath = Path().apply {
                    val first = pointAt(0)
                    moveTo(first.x, first.y)
                    for (index in 1 until temperatures.size) {
                        val previous = pointAt(index - 1)
                        val current = pointAt(index)
                        val midX = (previous.x + current.x) / 2f
                        cubicTo(midX, previous.y, midX, current.y, current.x, current.y)
                    }
                }
                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(size.width, chartBottom)
                    lineTo(0f, chartBottom)
                    close()
                }
                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.26f), lineColor.copy(alpha = 0.02f)),
                        startY = chartTop,
                        endY = chartBottom,
                    ),
                )
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                drawLine(
                    color = labelColor.copy(alpha = 0.25f),
                    start = Offset(0f, chartBottom),
                    end = Offset(size.width, chartBottom),
                    strokeWidth = 1.dp.toPx(),
                )
                for (index in temperatures.indices) {
                    if (index % 3 == 0 || index == temperatures.lastIndex) {
                        val point = pointAt(index)
                        drawCircle(color = Color.White, radius = 3.4.dp.toPx(), center = point)
                        drawCircle(color = lineColor, radius = 2.4.dp.toPx(), center = point)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(items.first().first, style = MaterialTheme.typography.labelSmall, color = labelColor)
                Text(items[items.size / 2].first, style = MaterialTheme.typography.labelSmall, color = labelColor)
                Text(items.last().first, style = MaterialTheme.typography.labelSmall, color = labelColor)
            }
        }
    }
}

private data class RainPoint(
    val label: String,
    val detail: String,
    val intensity: Double,
    val probability: Double?,
)

private val timelineDateFormatter = DateTimeFormatter.ofPattern("M 月 d 日 E HH:mm", Locale.CHINA)

private fun rainIntensityColor(intensity: Double): Color = when {
    intensity <= 0.03 -> Color(0xFF90A4AE).copy(alpha = 0.35f)
    intensity < 2.5 -> Color(0xFF4FC3F7)
    intensity < 8.0 -> Color(0xFF43A047)
    intensity < 16.0 -> Color(0xFFFBC02D)
    else -> Color(0xFFE53935)
}

/**
 * 仿彩云天气“降水图”页：顶部为降水强度可视化面板（图例、定位点、强度着色柱、时间游标），
 * 下方为播放/暂停、时间轴拖动与 2h/48h 切换。数据来自彩云 minutely（逐 2 分钟）与 hourly（逐小时）。
 */
@Composable
internal fun PrecipitationTimelineCard(
    minutely: MinutelyInfo?,
    hourly: List<HourlyForecast>,
    modifier: Modifier = Modifier,
) {
    val layout = LocalWeatherLayout.current
    val dark = isSystemInDarkTheme()
    val nowMillis = remember(minutely) { System.currentTimeMillis() }
    var range by remember { mutableIntStateOf(0) }
    var selectedIndex by remember(range) { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    val points = remember(range, minutely, hourly, nowMillis) {
        if (range == 0) {
            val values = minutely?.precipitation.orEmpty()
            val probabilities = minutely?.probabilities.orEmpty()
            val stepMinutes = if (values.isEmpty()) 2 else (120 / values.size).coerceAtLeast(1)
            values.mapIndexed { index, value ->
                val millis = nowMillis + index * stepMinutes * 60_000L
                RainPoint(
                    label = formatClock(millis),
                    detail = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(timelineDateFormatter),
                    intensity = value,
                    probability = if (probabilities.isEmpty()) null else probabilities[index * probabilities.size / values.size],
                )
            }
        } else {
            hourly.take(48).map { item ->
                RainPoint(
                    label = item.timeLabel,
                    detail = item.timeLabel,
                    intensity = item.precipitationIntensity ?: 0.0,
                    probability = item.precipitationProbability,
                )
            }
        }
    }
    val count = points.size
    LaunchedEffect(playing, count) {
        if (!playing || count <= 1) return@LaunchedEffect
        while (true) {
            delay(320)
            selectedIndex = (selectedIndex + 1) % count
        }
    }
    val safeIndex = if (count == 0) 0 else selectedIndex.coerceIn(0, count - 1)
    val selected = points.getOrNull(safeIndex)
    val maxIntensity = points.maxOfOrNull { it.intensity }?.takeIf { it > 0.0 } ?: 1.0
    val panelBg = if (dark) Color(0xFF15212C) else Color(0xFFE7EEF4)
    val gridColor = if (dark) Color.White.copy(alpha = 0.08f) else Color(0xFF90A4AE).copy(alpha = 0.32f)
    val panelText = if (dark) Color.White.copy(alpha = 0.82f) else Color(0xFF37474F)
    val cursorColor = MaterialTheme.colorScheme.primary
    val title = if (range == 0) "2 小时降水趋势" else "48 小时降水趋势"
    val selectedInfo = if (selected == null) {
        "暂无数据"
    } else {
        buildString {
            append(formatNumber(selected.intensity))
            append(" mm/h")
            val probability = selected.probability
            if (probability != null && probability.isFinite() && probability > 0.0) {
                append(" · ")
                append(formatPercent(probability))
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(if (layout.isCompact) 216.dp else 248.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(panelBg),
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    for (i in 1..3) {
                        val y = size.height * i / 4f
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                    }
                    for (i in 1..5) {
                        val x = size.width * i / 6f
                        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                    }
                    val center = Offset(size.width / 2f, size.height * 0.30f)
                    drawCircle(gridColor, radius = 32.dp.toPx(), center = center, style = Stroke(1.dp.toPx()))
                    drawCircle(gridColor, radius = 58.dp.toPx(), center = center, style = Stroke(1.dp.toPx()))
                    drawCircle(Color.White, radius = 7.dp.toPx(), center = center)
                    drawCircle(Color(0xFF1E88E5), radius = 5.dp.toPx(), center = center)
                    if (points.isNotEmpty()) {
                        val chartBottom = size.height - 14.dp.toPx()
                        val chartTop = size.height * 0.44f
                        val slot = size.width / points.size
                        points.forEachIndexed { index, point ->
                            val ratio = (point.intensity / maxIntensity).coerceIn(0.0, 1.0).toFloat()
                            val barHeight = if (point.intensity > 0.03) {
                                (ratio * (chartBottom - chartTop)).coerceAtLeast(3.dp.toPx())
                            } else {
                                2.dp.toPx()
                            }
                            val barWidth = (slot * 0.62f).coerceAtLeast(2.dp.toPx())
                            val left = slot * index + (slot - barWidth) / 2f
                            drawRoundRect(
                                color = rainIntensityColor(point.intensity),
                                topLeft = Offset(left, chartBottom - barHeight),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                            )
                        }
                        val cursorX = slot * (safeIndex + 0.5f)
                        drawLine(cursorColor, Offset(cursorX, 10.dp.toPx()), Offset(cursorX, chartBottom), 2.dp.toPx())
                        drawCircle(Color.White, radius = 4.dp.toPx(), center = Offset(cursorX, 10.dp.toPx()))
                        drawCircle(cursorColor, radius = 2.6.dp.toPx(), center = Offset(cursorX, 10.dp.toPx()))
                    }
                }
                Row(
                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("小雨", style = MaterialTheme.typography.labelSmall, color = panelText)
                    Spacer(Modifier.width(6.dp))
                    Box(
                        Modifier
                            .width(64.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF4FC3F7), Color(0xFF43A047), Color(0xFFFBC02D), Color(0xFFE53935)),
                                ),
                            ),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("暴雨", style = MaterialTheme.typography.labelSmall, color = panelText)
                }
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    Text(
                        text = selectedInfo,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable(enabled = count > 1) { playing = !playing },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (playing) WeatherIcons.Pause else WeatherIcons.PlayArrow,
                            contentDescription = if (playing) "暂停" else "播放",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = selected?.detail ?: "暂无降水数据",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("2h" to 0, "48h" to 1).forEach { (label, value) ->
                        val active = range == value
                        Surface(
                            shape = CircleShape,
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            contentColor = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clip(CircleShape).clickable {
                                range = value
                                playing = false
                            },
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
            if (count > 1) {
                Spacer(Modifier.height(4.dp))
                Slider(
                    value = safeIndex.toFloat(),
                    onValueChange = { value ->
                        selectedIndex = value.roundToInt().coerceIn(0, count - 1)
                        playing = false
                    },
                    valueRange = 0f..(count - 1).toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    ),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(points.first().label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(points[points.size / 2].label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(points.last().label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
internal fun MinutelyCard(minutely: MinutelyInfo, modifier: Modifier = Modifier, expanded: Boolean = false) {
    val layout = LocalWeatherLayout.current
    val hasRain = minutely.hasPrecipitation
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = WeatherIcons.WaterDrop,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "未来两小时降水",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = minutely.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (minutely.precipitation.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                PrecipitationChart(
                    values = minutely.precipitation,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth().height(if (expanded) 76.dp else 50.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "最高降水概率 ${formatPercent(minutely.maxProbability)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (hasRain) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun PrecipitationChart(values: List<Double>, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        if (values.isEmpty()) return@Canvas
        val max = values.maxOrNull()?.takeIf { it > 0.0 }
        val slot = size.width / values.size
        values.forEachIndexed { index, value ->
            val barWidth = slot * 0.55f
            val active = value > 0.0 && max != null
            val ratio = if (max != null) (value / max).coerceIn(0.0, 1.0).toFloat() else 0f
            val barHeight = if (active) {
                (size.height * ratio).coerceAtLeast(3.dp.toPx())
            } else {
                2.dp.toPx()
            }
            drawRoundRect(
                color = if (active) color else color.copy(alpha = 0.22f),
                topLeft = Offset(slot * index + (slot - barWidth) / 2f, size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}

@Composable
internal fun ProDataCard(current: CurrentWeather, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    val items = listOf(
        Triple(WeatherIcons.Speed, formatPressure(current.pressure), "气压"),
        Triple(WeatherIcons.Visibility, formatVisibility(current.visibility), "能见度"),
        Triple(WeatherIcons.Cloud, formatPercent(current.cloudrate), "云量"),
        Triple(WeatherIcons.WbSunny, formatRadiation(current.dswrf), "短波辐射通量"),
    )
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Text(
                text = "专业数据",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items.chunked(2).forEach { rowItems ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        rowItems.forEach { (icon, value, label) ->
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun LifeGuideCard(current: CurrentWeather, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    val tips = remember(current) { lifeTips(current) }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Text(
                text = "生活指南",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                tips.chunked(4).forEach { rowTips ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowTips.forEach { tip ->
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(tip.tint.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = tip.icon,
                                        contentDescription = null,
                                        tint = tip.tint,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = tip.value,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = tip.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                        repeat(4 - rowTips.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AirQualityCard(current: CurrentWeather, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    val darkTheme = isSystemInDarkTheme()
    val aqiColor = aqiLevelColor(current.aqi, darkTheme)
    val level = aqiLevelLabel(current.aqi, current.aqiDescription)
    val aqiValue = current.aqi?.takeIf { it.isFinite() }?.roundToInt()?.toString() ?: "--"
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = WeatherIcons.Eco,
                    contentDescription = null,
                    tint = aqiColor,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "空气质量",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = aqiColor.copy(alpha = 0.16f),
                    contentColor = aqiColor,
                ) {
                    Text(
                        text = level,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = aqiValue,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Medium,
                    color = aqiColor,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "AQI",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 5.dp),
                )
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "PM2.5  ${formatPm25(current.pm25)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "PM10  ${formatPm25(current.pm10)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            AqiScaleBar(current.aqi)
        }
    }
}

@Composable
private fun AqiScaleBar(aqi: Double?) {
    val segmentColors = listOf(
        Color(0xFF43A047), Color(0xFFF9A825), Color(0xFFEF6C00),
        Color(0xFFE53935), Color(0xFF8E24AA), Color(0xFF7B1FA2),
    )
    val surfaceColor = MaterialTheme.colorScheme.surface
    Canvas(Modifier.fillMaxWidth().height(18.dp)) {
        val barHeight = 6.dp.toPx()
        val top = (size.height - barHeight) / 2f
        val gap = 2.dp.toPx()
        val segmentWidth = (size.width - gap * (segmentColors.size - 1)) / segmentColors.size
        segmentColors.forEachIndexed { index, color ->
            drawRoundRect(
                color = color.copy(alpha = 0.85f),
                topLeft = Offset(index * (segmentWidth + gap), top),
                size = Size(segmentWidth, barHeight),
                cornerRadius = CornerRadius(barHeight / 2f, barHeight / 2f),
            )
        }
        if (aqi != null && aqi.isFinite()) {
            val fraction = (aqi / 300.0).coerceIn(0.0, 1.0).toFloat()
            val x = (size.width * fraction).coerceIn(5.dp.toPx(), size.width - 5.dp.toPx())
            drawCircle(color = surfaceColor, radius = 5.5.dp.toPx(), center = Offset(x, size.height / 2f))
            drawCircle(color = Color(0xFF263238), radius = 3.8.dp.toPx(), center = Offset(x, size.height / 2f))
        }
    }
}

@Composable
internal fun HourlyPrecipitationCard(hourly: List<HourlyForecast>, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    val items = remember(hourly) { hourly.take(24) }
    if (items.isEmpty()) return
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Text(
                text = "逐小时降水",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(14.dp))
            HourlyPrecipitationChart(
                items = items,
                modifier = Modifier.fillMaxWidth().height(64.dp),
            )
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(items.first().timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (items.size > 2) {
                    Text(items[items.size / 2].timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(items.last().timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(14.dp))
            val maxProbability = items.mapNotNull { it.precipitationProbability }.maxOrNull() ?: 0.0
            val maxIntensity = items.mapNotNull { it.precipitationIntensity }.maxOrNull() ?: 0.0
            Text(
                text = "最高降水概率 ${formatPercent(maxProbability)}  ·  最大强度 ${formatNumber(maxIntensity)} mm/h",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(if (layout.isCompact) 20.dp else 26.dp)) {
                itemsIndexed(items, key = { index, _ -> index }) { _, item ->
                    val probability = item.precipitationProbability
                    val intensity = item.precipitationIntensity ?: 0.0
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = item.timeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(6.dp))
                        Icon(
                            imageVector = WeatherIcons.WaterDrop,
                            contentDescription = null,
                            tint = if (intensity > 0.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formatPercent(probability),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (intensity > 0.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HourlyPrecipitationChart(items: List<HourlyForecast>, modifier: Modifier = Modifier) {
    val activeColor = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        val max = items.mapNotNull { it.precipitationIntensity }.maxOrNull()?.takeIf { it > 0.0 } ?: 1.0
        val slot = size.width / items.size.coerceAtLeast(1)
        items.forEachIndexed { index, item ->
            val intensity = (item.precipitationIntensity ?: 0.0).coerceAtLeast(0.0)
            val ratio = (intensity / max).coerceIn(0.0, 1.0).toFloat()
            val barHeight = (size.height * ratio).coerceAtLeast(2.dp.toPx())
            val barWidth = slot * 0.55f
            drawRoundRect(
                color = if (intensity > 0.0) activeColor else activeColor.copy(alpha = 0.18f),
                topLeft = Offset(slot * index + (slot - barWidth) / 2f, size.height - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}

@Composable
internal fun DailyPrecipitationCard(daily: List<DailyForecast>, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    if (daily.isEmpty()) return
    val primary = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Text(
                text = "7 天降水概率",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            daily.forEach { day ->
                val probability = day.precipitationProbability ?: 0.0
                val active = probability > 0.05
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(day.dateLabel, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(42.dp))
                    Box(
                        Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(track),
                    ) {
                        val fraction = probability.coerceIn(0.0, 1.0).toFloat()
                        if (active) {
                            Box(
                                Modifier
                                    .fillMaxWidth(fraction)
                                    .fillMaxHeight()
                                    .background(primary),
                            )
                        }
                    }
                    Text(
                        text = formatPercent(day.precipitationProbability),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) primary else labelColor,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(48.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun InfoMessageCard(title: String, body: String, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun LoadingSkeleton(modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(animation = tween(900), repeatMode = RepeatMode.Reverse),
        label = "skeletonAlpha",
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(layout.cardSpacing),
    ) {
        SkeletonBlock(Modifier.width(160.dp).height(96.dp), alpha)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SkeletonBlock(Modifier.weight(1f).height(74.dp), alpha)
            SkeletonBlock(Modifier.weight(1f).height(74.dp), alpha)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SkeletonBlock(Modifier.weight(1f).height(74.dp), alpha)
            SkeletonBlock(Modifier.weight(1f).height(74.dp), alpha)
        }
        Spacer(Modifier.height(4.dp))
        SkeletonBlock(Modifier.fillMaxWidth().height(56.dp), alpha)
        SkeletonBlock(Modifier.fillMaxWidth().height(150.dp), alpha)
    }
}

@Composable
private fun SkeletonBlock(modifier: Modifier, alpha: Float) {
    Box(
        modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(Color.White.copy(alpha = alpha)),
    )
}

@Composable
internal fun HeroSkyline(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val buildings = listOf(
            floatArrayOf(0.00f, 0.10f, 0.34f),
            floatArrayOf(0.09f, 0.07f, 0.52f),
            floatArrayOf(0.15f, 0.11f, 0.40f),
            floatArrayOf(0.25f, 0.06f, 0.62f),
            floatArrayOf(0.30f, 0.12f, 0.46f),
            floatArrayOf(0.41f, 0.08f, 0.70f),
            floatArrayOf(0.48f, 0.10f, 0.54f),
            floatArrayOf(0.57f, 0.07f, 0.44f),
            floatArrayOf(0.63f, 0.12f, 0.60f),
            floatArrayOf(0.74f, 0.09f, 0.48f),
            floatArrayOf(0.82f, 0.08f, 0.66f),
            floatArrayOf(0.89f, 0.11f, 0.38f),
        )
        val baseY = size.height
        buildings.forEach { spec ->
            val left = size.width * spec[0]
            val width = size.width * spec[1]
            val height = size.height * spec[2] * 0.42f
            drawRect(
                color = Color.White.copy(alpha = 0.06f),
                topLeft = Offset(left, baseY - height),
                size = Size(width, height),
            )
        }
        drawRect(
            color = Color.Black.copy(alpha = 0.04f),
            topLeft = Offset(0f, baseY - size.height * 0.06f),
            size = Size(size.width, size.height * 0.06f),
        )
    }
}
