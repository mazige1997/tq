package cn.caiyun.weather

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

private const val TILE_SIZE = 256.0
private const val MAP_TILE_STYLE = 7
private const val DEFAULT_ZOOM = 10f

private data class LatLon(val lat: Double, val lon: Double)

private data class MapTile(val key: String, val x: Int, val y: Int, val url: String)

private fun lonToWorldX(lon: Double, zoom: Float): Double =
    (lon + 180.0) / 360.0 * TILE_SIZE * 2.0.pow(zoom.toDouble())

private fun latToWorldY(lat: Double, zoom: Float): Double {
    val clamped = lat.coerceIn(-85.05112878, 85.05112878)
    val rad = Math.toRadians(clamped)
    val mercator = ln(tan(rad) + 1.0 / cos(rad))
    return (1.0 - mercator / PI) / 2.0 * TILE_SIZE * 2.0.pow(zoom.toDouble())
}

private fun worldXToLon(x: Double, zoom: Float): Double =
    x / (TILE_SIZE * 2.0.pow(zoom.toDouble())) * 360.0 - 180.0

private fun worldYToLat(y: Double, zoom: Float): Double {
    val n = PI - 2.0 * PI * y / (TILE_SIZE * 2.0.pow(zoom.toDouble()))
    return Math.toDegrees(atan(sinh(n)))
}

private suspend fun fetchBitmap(url: String): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 8_000
        connection.readTimeout = 12_000
        connection.setRequestProperty("User-Agent", "Mozilla/5.0")
        connection.inputStream.use { stream -> BitmapFactory.decodeStream(stream)?.asImageBitmap() }
    }.getOrNull()
}

private fun visibleTilesFor(center: LatLon, zoom: Float, size: IntSize): List<MapTile> {
    if (size.width == 0 || size.height == 0) return emptyList()
    val tileZoom = zoom.roundToInt().coerceIn(3, 17)
    val tileCount = 1 shl tileZoom
    val tilePx = TILE_SIZE * 2.0.pow((zoom - tileZoom).toDouble())
    val centerX = lonToWorldX(center.lon, zoom)
    val centerY = latToWorldY(center.lat, zoom)
    val minX = floor((centerX - size.width / 2.0) / tilePx).toInt()
    val maxX = floor((centerX + size.width / 2.0) / tilePx).toInt()
    val minY = floor((centerY - size.height / 2.0) / tilePx).toInt()
    val maxY = floor((centerY + size.height / 2.0) / tilePx).toInt()
    val result = ArrayList<MapTile>()
    for (tx in minX..maxX) {
        for (ty in minY..maxY) {
            if (ty < 0 || ty >= tileCount) continue
            val wrappedX = ((tx % tileCount) + tileCount) % tileCount
            val sub = (wrappedX + ty) % 4 + 1
            val url = "https://wprd0$sub.is.autonavi.com/appmaptile" +
                "?lang=zh_cn&size=1&style=$MAP_TILE_STYLE&x=$wrappedX&y=$ty&z=$tileZoom"
            result += MapTile(key = "$tileZoom/$wrappedX/$ty", x = tx, y = ty, url = url)
        }
    }
    return result
}

/**
 * 高德瓦片底图 + 彩云雷达帧叠加 + 定位圆点。支持单指拖动、双指缩放。
 * 底图瓦片与雷达帧都在 IO 线程下载并缓存，绘制阶段直接 drawImage。
 */
@Composable
internal fun RadarMapView(
    centerLat: Double,
    centerLon: Double,
    radar: RadarOverlay?,
    frame: RadarFrame?,
    resetTick: Int,
    modifier: Modifier = Modifier,
) {
    var mapCenter by remember { mutableStateOf(LatLon(centerLat, centerLon)) }
    var mapZoom by remember { mutableStateOf(DEFAULT_ZOOM) }
    var mapSize by remember { mutableStateOf(IntSize.Zero) }
    val tileCache = remember { LruCache<String, ImageBitmap>(96) }
    val tiles = remember { mutableStateMapOf<String, ImageBitmap>() }
    val frameCache = remember { LruCache<String, ImageBitmap>(24) }
    val frameBitmaps = remember { mutableStateMapOf<String, ImageBitmap>() }

    LaunchedEffect(centerLat, centerLon, resetTick) {
        mapCenter = LatLon(centerLat, centerLon)
        mapZoom = DEFAULT_ZOOM
    }

    LaunchedEffect(radar) {
        val frames = radar?.frames.orEmpty()
        coroutineScope {
            frames.map { radarFrame ->
                async {
                    val cached = frameCache.get(radarFrame.url)
                    if (cached != null) {
                        frameBitmaps[radarFrame.url] = cached
                    } else {
                        fetchBitmap(radarFrame.url)?.let { bitmap ->
                            frameCache.put(radarFrame.url, bitmap)
                            frameBitmaps[radarFrame.url] = bitmap
                        }
                    }
                }
            }.awaitAll()
        }
    }

    val visibleTiles = remember(mapCenter, mapZoom, mapSize) {
        visibleTilesFor(mapCenter, mapZoom, mapSize)
    }

    LaunchedEffect(visibleTiles) {
        val missing = visibleTiles.filter { tileCache.get(it.key) == null }
        coroutineScope {
            missing.chunked(6).forEach { chunk ->
                chunk.map { tile ->
                    async {
                        fetchBitmap(tile.url)?.let { bitmap ->
                            tileCache.put(tile.key, bitmap)
                            tiles[tile.key] = bitmap
                        }
                    }
                }.awaitAll()
            }
        }
    }

    LaunchedEffect(visibleTiles) {
        if (tiles.size > 160) {
            val keep = visibleTiles.map { it.key }.toSet()
            tiles.keys.toList().filter { it !in keep }.forEach { tiles.remove(it) }
        }
    }

    val overlayBitmap = frame?.let { frameBitmaps[it.url] }
    Canvas(
        modifier = modifier
            .onSizeChanged { mapSize = it }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoomChange, _ ->
                    val oldZoom = mapZoom
                    val newZoom = (oldZoom * zoomChange).coerceIn(6f, 12.5f)
                    val oldCenterX = lonToWorldX(mapCenter.lon, oldZoom)
                    val oldCenterY = latToWorldY(mapCenter.lat, oldZoom)
                    val halfW = mapSize.width / 2.0
                    val halfH = mapSize.height / 2.0
                    val pannedX = oldCenterX - pan.x
                    val pannedY = oldCenterY - pan.y
                    val factor = 2.0.pow((newZoom - oldZoom).toDouble())
                    val newCenterX = halfW + (pannedX - halfW) * factor
                    val newCenterY = halfH + (pannedY - halfH) * factor
                    mapZoom = newZoom
                    mapCenter = LatLon(
                        lat = worldYToLat(newCenterY, newZoom),
                        lon = worldXToLon(newCenterX, newZoom),
                    )
                }
            },
    ) {
        if (mapSize.width == 0 || mapSize.height == 0) return@Canvas
        val centerX = lonToWorldX(mapCenter.lon, mapZoom)
        val centerY = latToWorldY(mapCenter.lat, mapZoom)
        val viewW = size.width.toDouble()
        val viewH = size.height.toDouble()
        val tileZoom = mapZoom.roundToInt().coerceIn(3, 17)
        val tilePx = TILE_SIZE * 2.0.pow((mapZoom - tileZoom).toDouble())
        visibleTiles.forEach { tile ->
            val bitmap = tiles[tile.key] ?: return@forEach
            val left = tile.x * tilePx - centerX + viewW / 2.0
            val top = tile.y * tilePx - centerY + viewH / 2.0
            drawImage(
                image = bitmap,
                dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                dstSize = IntSize(tilePx.roundToInt() + 1, tilePx.roundToInt() + 1),
                filterQuality = FilterQuality.Low,
            )
        }
        if (frame != null && overlayBitmap != null) {
            val left = lonToWorldX(frame.west, mapZoom) - centerX + viewW / 2.0
            val right = lonToWorldX(frame.east, mapZoom) - centerX + viewW / 2.0
            val top = latToWorldY(frame.north, mapZoom) - centerY + viewH / 2.0
            val bottom = latToWorldY(frame.south, mapZoom) - centerY + viewH / 2.0
            drawImage(
                image = overlayBitmap,
                dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                dstSize = IntSize(
                    (right - left).roundToInt().coerceAtLeast(1),
                    (bottom - top).roundToInt().coerceAtLeast(1),
                ),
                alpha = 0.9f,
                filterQuality = FilterQuality.Low,
            )
        }
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawCircle(color = Color(0x331E88E5), radius = 22.dp.toPx(), center = Offset(cx, cy))
        drawCircle(color = Color.White, radius = 9.dp.toPx(), center = Offset(cx, cy))
        drawCircle(color = Color(0xFF1E88E5), radius = 6.dp.toPx(), center = Offset(cx, cy))
    }
}

private val radarDateFormatter = DateTimeFormatter.ofPattern("M 月 d 日 E HH:mm", Locale.CHINA)
private val radarTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.CHINA)

private fun radarAxisLabels(frames: List<RadarFrame>): List<String> {
    if (frames.isEmpty()) return emptyList()
    val zone = ZoneId.systemDefault()
    fun labelAt(index: Int): String =
        Instant.ofEpochSecond(frames[index].timestamp).atZone(zone).format(radarTimeFormatter)
    val last = frames.lastIndex
    val endLabel = if (frames[last].timestamp * 1000L >= System.currentTimeMillis() - 25 * 60_000L) {
        "现在"
    } else {
        labelAt(last)
    }
    return listOf(labelAt(0), labelAt(last / 3), labelAt(last * 2 / 3), endLabel)
}

/**
 * 降水的“降水图”页：全屏高德底图 + 彩云雷达帧叠加 + 图例/图层工具条/定位按钮，
 * 底部为降水趋势时间轴卡片（播放、拖动、日期时间、2h/48h）与天气提示卡片，布局对照官方降水图。
 */
@Composable
internal fun PrecipitationMapPage(
    weather: WeatherSnapshot,
    centerLon: Double,
    centerLat: Double,
    modifier: Modifier = Modifier,
) {
    val radar = weather.radar
    val frames = radar?.frames.orEmpty()
    val hourly = weather.hourly.take(48)
    var range by remember { mutableIntStateOf(0) }
    var frameIndex by remember(frames) { mutableIntStateOf(if (frames.isEmpty()) 0 else frames.lastIndex) }
    var hourIndex by remember(hourly) { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    var resetTick by remember { mutableIntStateOf(0) }
    var notice by remember { mutableStateOf<String?>(null) }

    val usingHourly = range == 1 && hourly.isNotEmpty()
    val count = if (usingHourly) hourly.size else frames.size
    val currentIndex = if (count == 0) {
        0
    } else if (usingHourly) {
        hourIndex.coerceIn(0, count - 1)
    } else {
        frameIndex.coerceIn(0, count - 1)
    }

    LaunchedEffect(playing, count, usingHourly) {
        if (!playing || count <= 1) return@LaunchedEffect
        while (true) {
            delay(380)
            if (usingHourly) {
                hourIndex = (hourIndex + 1) % count
            } else {
                frameIndex = (frameIndex + 1) % count
            }
        }
    }

    val mapFrame = if (usingHourly) frames.lastOrNull() else frames.getOrNull(currentIndex)
    val zone = ZoneId.systemDefault()
    val selectedDate = when {
        usingHourly -> {
            val item = hourly.getOrNull(currentIndex)
            val millis = item?.timestampMillis
            if (millis != null) {
                Instant.ofEpochMilli(millis).atZone(zone).format(radarDateFormatter)
            } else {
                item?.timeLabel ?: "暂无降水数据"
            }
        }
        mapFrame != null -> Instant.ofEpochSecond(mapFrame.timestamp).atZone(zone).format(radarDateFormatter)
        else -> "暂无雷达数据"
    }
    val title = if (usingHourly) "48 小时降水趋势" else "2 小时降水趋势"
    val labels = remember(frames, hourly, usingHourly) {
        if (usingHourly) {
            if (hourly.isEmpty()) {
                emptyList()
            } else {
                listOf(
                    "现在",
                    hourly[hourly.size / 3].timeLabel,
                    hourly[hourly.size * 2 / 3].timeLabel,
                    hourly.last().timeLabel,
                )
            }
        } else {
            radarAxisLabels(frames)
        }
    }

    Box(modifier.fillMaxSize()) {
        RadarMapView(
            centerLat = centerLat,
            centerLon = centerLon,
            radar = radar,
            frame = mapFrame,
            resetTick = resetTick,
            modifier = Modifier.fillMaxSize(),
        )
        Surface(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 10.dp, top = 8.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.82f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("小雨", style = MaterialTheme.typography.labelSmall, color = Color(0xFF37474F))
                Spacer(Modifier.width(4.dp))
                Box(
                    Modifier
                        .width(56.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF4FC3F7), Color(0xFF43A047), Color(0xFFFBC02D), Color(0xFFE53935)),
                            ),
                        ),
                )
                Spacer(Modifier.width(4.dp))
                Text("暴雨", style = MaterialTheme.typography.labelSmall, color = Color(0xFF37474F))
            }
        }
        Row(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = WeatherIcons.Cloud,
                contentDescription = null,
                tint = Color(0xFF37474F),
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "彩云天气",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF37474F),
            )
        }
        Column(
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 8.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.96f),
                shadowElevation = 4.dp,
            ) {
                Column(Modifier.padding(horizontal = 4.dp, vertical = 6.dp)) {
                    LayerButton("降雨", WeatherIcons.WaterDrop, selected = true, showDot = false) { }
                    LayerButton("空气", WeatherIcons.Eco, selected = false, showDot = false) { notice = "空气图层暂未开放" }
                    LayerButton("地球", WeatherIcons.Public, selected = false, showDot = false) { notice = "地球图层暂未开放" }
                    LayerButton("更多", WeatherIcons.Add, selected = false, showDot = true) { notice = "更多图层暂未开放" }
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.96f),
                shadowElevation = 4.dp,
            ) {
                LayerButton("反馈", WeatherIcons.NearMe, selected = false, showDot = false) { notice = "反馈功能暂未开放" }
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { resetTick += 1 },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = WeatherIcons.MyLocation,
                            contentDescription = "回到当前位置",
                            tint = Color(0xFF009E6A),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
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
                                    tint = Color(0xFF009E6A),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = selectedDate,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RangeChip("2h", selected = range == 0, showDot = false) {
                                range = 0
                                playing = false
                            }
                            RangeChip("48h", selected = range == 1, showDot = true) {
                                if (hourly.isEmpty()) {
                                    notice = "暂无 48 小时降水数据"
                                } else {
                                    range = 1
                                    playing = false
                                }
                            }
                        }
                    }
                    if (count > 1) {
                        Spacer(Modifier.height(2.dp))
                        Slider(
                            value = currentIndex.toFloat(),
                            onValueChange = { value ->
                                val index = value.roundToInt().coerceIn(0, count - 1)
                                if (usingHourly) {
                                    hourIndex = index
                                } else {
                                    frameIndex = index
                                }
                                playing = false
                            },
                            valueRange = 0f..(count - 1).toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF009E6A),
                                activeTrackColor = Color(0xFF009E6A),
                                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            ),
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            labels.forEach { label ->
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = weather.minutely?.description ?: "暂无雷达图数据",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            val keypoint = weather.keypoint ?: weather.minutely?.description
            if (!keypoint.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                KeypointCard(keypoint)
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
private fun RangeChip(
    label: String,
    selected: Boolean,
    showDot: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = if (selected) Color(0xFFD9F4E8) else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = if (selected) Color(0xFF00794F) else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.clip(CircleShape).clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            if (showDot) {
                Spacer(Modifier.width(4.dp))
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF5252)),
                )
            }
        }
    }
}

@Composable
private fun LayerButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    showDot: Boolean,
    onClick: () -> Unit,
) {
    val tint = if (selected) Color(0xFF009E6A) else Color(0xFF546E7A)
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = Modifier
            .width(46.dp)
            .clip(shape)
            .background(if (selected) Color(0xFFE3F6EC) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
            if (showDot) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF5252)),
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}
