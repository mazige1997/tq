package cn.caiyun.weather

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
internal fun WeatherHeroCard(current: CurrentWeather, today: DailyForecast?, modifier: Modifier = Modifier) {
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = current.condition,
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor.copy(alpha = 0.92f),
                )
                Text(
                    text = formatTemperature(current.temperature),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Light,
                    color = contentColor,
                )
                val todayRange = if (today != null && today.tempMax != null && today.tempMin != null) {
                    "最高 ${formatTemperature(today.tempMax)}  最低 ${formatTemperature(today.tempMin)}"
                } else {
                    null
                }
                val summary = listOfNotNull(
                    todayRange,
                    current.apparentTemperature?.let { "体感 ${formatTemperature(it)}" },
                ).joinToString("  ·  ")
                if (summary.isNotEmpty()) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodyLarge,
                        color = contentColor.copy(alpha = 0.88f),
                    )
                }
            }
            Icon(
                imageVector = skyconIcon(current.skycon),
                contentDescription = null,
                tint = contentColor.copy(alpha = 0.92f),
                modifier = Modifier.size(if (layout.isCompact) 76.dp else 96.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        HorizontalDivider(color = contentColor.copy(alpha = 0.18f))
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HeroMetric("湿度", formatPercent(current.humidity), contentColor, Modifier.weight(1f))
            HeroMetric(
                label = windDirectionLabel(current.windDirection).ifBlank { "风速" },
                value = formatWindSpeed(current.windSpeed),
                color = contentColor,
                modifier = Modifier.weight(1f),
            )
            HeroMetric("能见度", formatVisibility(current.visibility), contentColor, Modifier.weight(1f))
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
            color = color.copy(alpha = 0.78f),
            maxLines = 1,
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
    val rain = item.skycon.contains("RAIN") || item.skycon.contains("STORM") ||
        (item.precipitationProbability ?: 0.0) >= 0.4
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (isNow) "现在" else item.timeLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isNow) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isNow) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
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
                        colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.02f)),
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
                    modifier = Modifier.fillMaxWidth().height(if (expanded) 76.dp else 50.dp),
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
internal fun DailyForecastCard(daily: List<DailyForecast>, modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    if (daily.isEmpty()) return
    val weekMin = daily.mapNotNull { it.tempMin }.minOrNull()
    val weekMax = daily.mapNotNull { it.tempMax }.maxOrNull()
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Text(
                text = "7 天预报",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            daily.forEachIndexed { index, day ->
                if (index > 0) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = day.dateLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (index == 0) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.width(42.dp),
                    )
                    Icon(
                        imageVector = skyconIcon(day.skycon),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                    Box(Modifier.width(42.dp), contentAlignment = Alignment.CenterStart) {
                        val probability = day.precipitationProbability
                        if (probability != null && probability.isFinite() && probability > 0.05) {
                            Text(
                                text = formatPercent(probability),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 4.dp),
                            )
                        }
                    }
                    Text(
                        text = formatTemperature(day.tempMin),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(34.dp),
                    )
                    TempRangeBar(
                        min = day.tempMin,
                        max = day.tempMax,
                        weekMin = weekMin,
                        weekMax = weekMax,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    )
                    Text(
                        text = formatTemperature(day.tempMax),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(34.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TempRangeBar(min: Double?, max: Double?, weekMin: Double?, weekMax: Double?, modifier: Modifier = Modifier) {
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val coldColor = Color(0xFF64B5F6)
    val warmColor = Color(0xFFFFB74D)
    Canvas(modifier.height(8.dp)) {
        val radius = size.height / 2f
        drawRoundRect(color = trackColor, cornerRadius = CornerRadius(radius, radius))
        if (min == null || max == null || weekMin == null || weekMax == null) return@Canvas
        val span = (weekMax - weekMin).takeIf { it > 0.1 } ?: 1.0
        val startFraction = ((min - weekMin) / span).coerceIn(0.0, 1.0).toFloat()
        val endFraction = ((max - weekMin) / span).coerceIn(0.0, 1.0).toFloat()
        val left = size.width * startFraction
        val right = (size.width * endFraction).coerceAtLeast(left + radius * 2)
        val barWidth = right - left
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(coldColor, warmColor),
                startX = 0f,
                endX = barWidth,
            ),
            topLeft = Offset(left, 0f),
            size = Size(barWidth, size.height),
            cornerRadius = CornerRadius(radius, radius),
        )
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.fillMaxWidth().padding(layout.cardPadding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLow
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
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
                    imageVector = if (hasAlerts) WeatherIcons.Warning else WeatherIcons.CheckCircle,
                    contentDescription = null,
                    tint = if (hasAlerts) content else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (hasAlerts) "天气预警（${alerts.size}）" else "天气预警",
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
                    imageVector = WeatherIcons.Info,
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

@Composable
internal fun LoadingSkeleton(modifier: Modifier = Modifier) {
    val layout = LocalWeatherLayout.current
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(animation = tween(900), repeatMode = RepeatMode.Reverse),
        label = "skeletonAlpha",
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(layout.cardSpacing),
    ) {
        SkeletonBlock(Modifier.fillMaxWidth().height(224.dp), alpha)
        Row(horizontalArrangement = Arrangement.spacedBy(layout.cardSpacing)) {
            SkeletonBlock(Modifier.weight(1f).height(112.dp), alpha)
            SkeletonBlock(Modifier.weight(1f).height(112.dp), alpha)
        }
        SkeletonBlock(Modifier.fillMaxWidth().height(160.dp), alpha)
    }
}

@Composable
private fun SkeletonBlock(modifier: Modifier, alpha: Float) {
    Box(
        modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = alpha)),
    )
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
