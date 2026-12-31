package cn.caiyun.weather

import android.icu.util.ChineseCalendar
import android.icu.util.TimeZone
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val lunarMonths = arrayOf(
    "正月", "二月", "三月", "四月", "五月", "六月",
    "七月", "八月", "九月", "十月", "冬月", "腊月",
)

private val lunarDays = arrayOf(
    "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
    "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
    "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十",
)

private val weekdayHeaders = listOf("一", "二", "三", "四", "五", "六", "日")
private val monthTitleFormatter = DateTimeFormatter.ofPattern("yyyy 年 M 月", Locale.CHINA)

private data class AlmanacDate(
    val lunarLabel: String,
    val festival: String?,
)

private fun almanacDate(date: LocalDate): AlmanacDate {
    val zone = ZoneId.systemDefault()
    val instant = date.atStartOfDay(zone).toInstant()
    val chinese = ChineseCalendar(TimeZone.getTimeZone(zone.id)).apply {
        timeInMillis = instant.toEpochMilli()
    }
    val monthIndex = chinese.get(ChineseCalendar.MONTH).coerceIn(0, lunarMonths.lastIndex)
    val dayIndex = (chinese.get(ChineseCalendar.DATE) - 1).coerceIn(0, lunarDays.lastIndex)
    val isLeapMonth = chinese.get(ChineseCalendar.IS_LEAP_MONTH) == 1
    val monthName = (if (isLeapMonth) "闰" else "") + lunarMonths[monthIndex]
    val lunarLabel = if (dayIndex == 0) monthName else lunarDays[dayIndex]
    val lunarFestival = when {
        isLeapMonth -> null
        monthIndex == 0 && dayIndex == 0 -> "春节"
        monthIndex == 0 && dayIndex == 14 -> "元宵"
        monthIndex == 4 && dayIndex == 4 -> "端午"
        monthIndex == 6 && dayIndex == 6 -> "七夕"
        monthIndex == 7 && dayIndex == 14 -> "中秋"
        monthIndex == 8 && dayIndex == 8 -> "重阳"
        monthIndex == 11 && dayIndex == 7 -> "腊八"
        monthIndex == 11 && dayIndex == 22 -> "小年"
        else -> null
    }
    val solarFestival = when (date.monthValue to date.dayOfMonth) {
        1 to 1 -> "元旦"
        2 to 14 -> "情人节"
        3 to 8 -> "妇女节"
        5 to 1 -> "劳动节"
        6 to 1 -> "儿童节"
        7 to 1 -> "建党节"
        8 to 1 -> "建军节"
        9 to 10 -> "教师节"
        10 to 1 -> "国庆节"
        12 to 25 -> "圣诞节"
        else -> null
    }
    return AlmanacDate(lunarLabel, solarFestival ?: lunarFestival)
}

@Composable
internal fun AlmanacCard(daily: List<DailyForecast>, modifier: Modifier = Modifier) {
    val today = remember { LocalDate.now() }
    var visibleMonth by rememberSaveable { mutableStateOf(YearMonth.from(today).toString()) }
    var selectedDate by rememberSaveable { mutableStateOf(today.toString()) }
    val month = remember(visibleMonth) { YearMonth.parse(visibleMonth) }
    val selected = remember(selectedDate) { LocalDate.parse(selectedDate) }
    val firstCell = remember(month) {
        month.atDay(1).minusDays((month.atDay(1).dayOfWeek.value - 1).toLong())
    }
    val cells = remember(month, firstCell) { (0L until 42L).map(firstCell::plusDays) }
    val selectedAlmanac = remember(selected) { almanacDate(selected) }
    val selectedDailyForecast = remember(selected, daily, today) {
        daily.getOrNull(java.time.temporal.ChronoUnit.DAYS.between(today, selected).toInt())
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "万年历",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = {
                        val previousMonth = month.minusMonths(1)
                        visibleMonth = previousMonth.toString()
                        selectedDate = previousMonth.atEndOfMonth().coerceAtMost(today).toString()
                    },
                ) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = "上个月")
                }
                Text(
                    text = month.format(monthTitleFormatter),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                )
                IconButton(
                    onClick = {
                        val nextMonth = month.plusMonths(1)
                        visibleMonth = nextMonth.toString()
                        selectedDate = nextMonth.atDay(1).toString()
                    },
                ) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = "下个月")
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth()) {
                weekdayHeaders.forEach { weekday ->
                    Text(
                        text = weekday,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            cells.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        val dateInfo = remember(date) { almanacDate(date) }
                        val inMonth = YearMonth.from(date) == month
                        val isSelected = date == selected
                        val isToday = date == today
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 2.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .background(
                                    when {
                                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                                        else -> androidx.compose.ui.graphics.Color.Transparent
                                    }
                                )
                                .clickable {
                                    selectedDate = date.toString()
                                    visibleMonth = YearMonth.from(date).toString()
                                }
                                .padding(vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = date.dayOfMonth.toString(),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isToday || isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = when {
                                    !inMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                    isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                    isToday -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                            )
                            Text(
                                text = dateInfo.festival ?: dateInfo.lunarLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (dateInfo.festival != null) FontWeight.Medium else FontWeight.Normal,
                                color = when {
                                    !inMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                    isSelected -> MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                                    dateInfo.festival != null -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = selected.format(DateTimeFormatter.ofPattern("yyyy 年 M 月 d 日 · E", Locale.CHINA)),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = listOfNotNull(
                            "农历${selectedAlmanac.lunarLabel}",
                            selectedAlmanac.festival,
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (selectedDailyForecast != null) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${formatTemperature(selectedDailyForecast.tempMin)} ~ ${formatTemperature(selectedDailyForecast.tempMax)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = WeatherBridge.describeSkycon(selectedDailyForecast.skycon),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (selected != today) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "返回今天",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            visibleMonth = YearMonth.from(today).toString()
                            selectedDate = today.toString()
                        }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                )
            }
        }
    }
}

