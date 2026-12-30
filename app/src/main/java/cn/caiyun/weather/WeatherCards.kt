package cn.caiyun.weather

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
internal fun WeatherHeroCard(current: CurrentWeather, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    val darkTheme = isSystemInDarkTheme()
    val gradient = remember(current.skycon, darkTheme) { heroGradient(current.skycon, darkTheme) }
    val contentColor = Color.White
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(Brush.verticalGradient(gradient))
            .padding(layout.cardPadding + 4.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = current.condition,
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor.copy(alpha = 0.9f),
                )
                Text(
                    text = formatTemperature(current.temperature),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Light,
                    color = contentColor,
                )
                val summary = listOfNotNull(
                    current.apparentTemperature?.let { "体感 ${formatTemperature(it)}" },
                    current.humidity?.let { "湿度 ${formatPercent(it)}" },
                ).joinToString("  ·  ")
                if (summary.isNotEmpty()) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodyLarge,
                        color = contentColor.copy(alpha = 0.86f),
                    )
                }
            }
            Icon(
                imageVector = skyconIcon(current.skycon),
                contentDescription = null,
                tint = contentColor.copy(alpha = 0.92f),
                modifier = Modifier.size(if (layout.isCompact) 72.dp else 88.dp),
            )
        }
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HeroMetric("风速", windLabel(current.windSpeed, current.windDirection), contentColor, Modifier.weight(1f))
            HeroMetric("能见度", formatVisibility(current.visibility), contentColor, Modifier.weight(1f))
            HeroMetric("气压", formatPressure(current.pressure), contentColor, Modifier.weight(1f))
        }
    }
}

@Composable
private fun HeroMetric(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = color.copy(alpha = 0.72f),
        )
    }
}

@Composable
internal fun HourlyForecastCard(hourly: List<HourlyForecast>, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    if (hourly.isEmpty()) return
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Text(
                text = "逐小时预报",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(if (layout.isCompact) 10.dp else 14.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(if (layout.isCompact) 22.dp else 28.dp)) {
                itemsIndexed(hourly.take(24), key = { index, _ -> index }) { index, item ->
                    HourlyColumn(item, isNow = index == 0)
                }
            }
        }
    }
}

@Composable
private fun HourlyColumn(item: HourlyForecast, isNow: Boolean) {
    val rain = item.skycon.contains("RAIN") || item.skycon.contains("STORM") || (item.precipitationProbability ?: 0.0) >= 0.4
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (isNow) "现在" else item.timeLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Icon(
            imageVector = skyconIcon(item.skycon),
            contentDescription = null,
            tint = if (rain) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = formatTemperature(item.temperature),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Box(Modifier.height(18.dp), contentAlignment = Alignment.Center) {
            val probability = item.precipitationProbability
            if (probability != null && probability.isFinite() && probability > 0.05) {
                Text(
                    text = formatPercent(probability),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
internal fun MinutelyCard(minutely: MinutelyInfo, modifier: Modifier = Modifier, expanded: Boolean = false) {
    val layout = LocalWeatherLayout.current
    val hasRain = minutely.hasPrecipitation
    val container = if (hasRain) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
    val content = if (hasRain) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = container),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Text(
                text = "未来两小时降水",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = content,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = minutely.description,
                style = MaterialTheme.typography.bodyMedium,
                color = content.copy(alpha = 0.86f),
            )
            if (minutely.precipitation.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                PrecipitationChart(
                    values = minutely.precipitation,
                    color = if (hasRain) content else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth().height(if (expanded) 72.dp else 48.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "最高降水概率 ${formatPercent(minutely.maxProbability)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = content,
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
internal fun AirQualityCard(current: CurrentWeather, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    ) {
        val contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Text(
                text = "空气质量",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = current.aqi?.takeIf { it.isFinite() }?.let { it.roundToInt().toString() } ?: "--",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = current.aqiDescription.ifBlank { "暂无空气质量描述" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor.copy(alpha = 0.86f),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "PM2.5 ${formatPm25(current.pm25)}",
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor.copy(alpha = 0.86f),
            )
        }
    }
}

@Composable
internal fun WeatherDetailsCard(current: CurrentWeather, columnsPerRow: Int, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    val metrics = listOf(
        "湿度" to formatPercent(current.humidity),
        "风速" to windLabel(current.windSpeed, current.windDirection),
        "能见度" to formatVisibility(current.visibility),
        "气压" to formatPressure(current.pressure),
        "紫外线" to formatUltraviolet(current),
        "云量" to formatPercent(current.cloudrate),
    )
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Text(
                text = "详细信息",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(14.dp))
            val columns = columnsPerRow.coerceAtLeast(1)
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                metrics.chunked(columns).forEach { rowItems ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        rowItems.forEach { (label, value) ->
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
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
                            imageVector = Icons.Filled.WaterDrop,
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
internal fun AlertsCard(alerts: List<WeatherAlert>, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    val hasAlerts = alerts.isNotEmpty()
    val container = if (hasAlerts) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerLow
    val content = if (hasAlerts) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = container),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (hasAlerts) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = if (hasAlerts) content else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "天气预警",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = content,
                )
            }
            if (!hasAlerts) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "当前暂无气象预警",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                alerts.forEachIndexed { index, alert ->
                    Column(Modifier.padding(top = if (index == 0) 12.dp else 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = alert.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = content,
                                modifier = Modifier.weight(1f),
                            )
                            if (alert.severity.isNotBlank()) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = content.copy(alpha = 0.12f),
                                    contentColor = content,
                                ) {
                                    Text(
                                        text = alert.severity,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        if (alert.description.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = alert.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = content.copy(alpha = 0.86f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun KeypointCard(keypoint: String, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "天气提示",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = keypoint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun InfoMessageCard(title: String, body: String, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun heroGradient(skycon: String, dark: Boolean): List<Color> = when {
    skycon.contains("THUNDER") || skycon.contains("STORM") ->
        if (dark) listOf(Color(0xFF1F1B2E), Color(0xFF3B3355)) else listOf(Color(0xFF3D3A66), Color(0xFF6A5F9E))

    skycon.contains("RAIN") ->
        if (dark) listOf(Color(0xFF16222E), Color(0xFF29405A)) else listOf(Color(0xFF2E4A66), Color(0xFF5D84A8))

    skycon.contains("SNOW") ->
        if (dark) listOf(Color(0xFF20303E), Color(0xFF415B70)) else listOf(Color(0xFF456780), Color(0xFF7FA0BA))

    skycon.contains("HAZE") || skycon.contains("FOG") || skycon.contains("DUST") || skycon.contains("SAND") ->
        if (dark) listOf(Color(0xFF2B2622), Color(0xFF4E443B)) else listOf(Color(0xFF6E5745), Color(0xFF9A8168))

    skycon.contains("WIND") ->
        if (dark) listOf(Color(0xFF1E2E33), Color(0xFF3A555C)) else listOf(Color(0xFF2F5A63), Color(0xFF6D99A2))

    skycon.contains("CLOUD") ->
        if (dark) listOf(Color(0xFF1C2733), Color(0xFF384C61)) else listOf(Color(0xFF3F5F80), Color(0xFF7392B2))

    skycon == "CLEAR_NIGHT" ->
        if (dark) listOf(Color(0xFF0E1A2B), Color(0xFF27395C)) else listOf(Color(0xFF1B2A4A), Color(0xFF3F5C88))

    skycon == "CLEAR_DAY" ->
        if (dark) listOf(Color(0xFF13406B), Color(0xFF2E6EA6)) else listOf(Color(0xFF2E6FB5), Color(0xFF69A7DD))

    else ->
        if (dark) listOf(Color(0xFF1E2A36), Color(0xFF394C60)) else listOf(Color(0xFF3D6185), Color(0xFF7596B5))
}
