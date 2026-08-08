package com.tang.prm.feature.events.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tang.prm.domain.model.Event
import com.tang.prm.domain.util.DateUtils
import com.tang.prm.feature.events.EventsViewModel
import com.tang.prm.ui.theme.SignalGreen
import com.tang.prm.ui.theme.SignalSky
import com.tang.prm.ui.theme.tokens.LocalMotionToken
import com.tang.prm.ui.theme.tokens.LocalShapeToken
import com.tang.prm.ui.theme.tokens.LocalTypographyToken
import java.util.Calendar

/**
 * 日历组件 - 月份网格。
 *
 * 从 EventsCalendarComponents.kt 拆分而来（PR3 #5）。
 */

private val weekdays = listOf("日", "一", "二", "三", "四", "五", "六")

private data class CalendarCell(
    val day: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isSelected: Boolean,
    val hasEvents: Boolean,
    val timestamp: Long
)

@Composable
internal fun CalendarHeader(
    monthOffset: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit
) {
    val typography = LocalTypographyToken.current
    val shapes = LocalShapeToken.current
    val monthStart = remember(monthOffset) {
        EventsViewModel.getMonthRange(monthOffset).first
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = DateUtils.formatYearMonthChinese(monthStart),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = typography.weightBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalendarNavButton(icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft, onClick = onPrevious)
            Surface(
                onClick = onToday,
                shape = shapes.entryBg,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "今天",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = typography.weightSemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            CalendarNavButton(icon = Icons.AutoMirrored.Filled.KeyboardArrowRight, onClick = onNext)
        }
    }
}

@Composable
private fun CalendarNavButton(
    icon: ImageVector,
    onClick: () -> Unit
) {
    val shapes = LocalShapeToken.current
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(shapes.entryBg)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
internal fun CalendarWeekdays() {
    val typography = LocalTypographyToken.current
    val motion = LocalMotionToken.current
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        weekdays.forEach { day ->
            Text(
                text = day,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = typography.weightSemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = motion.alphaVisible),
                textAlign = TextAlign.Center,
                fontSize = 13.sp // Phase3-Custom: 13sp 非标准字号档位
            )
        }
    }
}

@Composable
internal fun CalendarGrid(
    monthOffset: Int,
    selectedDate: Long,
    calendarEvents: List<Event>,
    onDateSelected: (Long) -> Unit
) {
    val cells = remember(monthOffset, selectedDate, calendarEvents) {
        computeCalendarCells(monthOffset, selectedDate, calendarEvents)
    }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        cells.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { cell ->
                    CalendarDayCell(
                        cell = cell,
                        onDateSelected = onDateSelected,
                        modifier = Modifier.weight(1f).aspectRatio(1f)
                    )
                }
            }
        }
    }
}

private fun computeCalendarCells(
    monthOffset: Int,
    selectedDate: Long,
    calendarEvents: List<Event>
): List<CalendarCell> {
    val cal = Calendar.getInstance()
    cal.add(Calendar.MONTH, monthOffset)
    cal.set(Calendar.DAY_OF_MONTH, 1)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)

    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH)

    // 1=Sunday, 7=Saturday → offset = firstDayOfWeek - 1
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val offset = firstDayOfWeek - 1

    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val prevCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
    val daysInPrevMonth = prevCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val nextCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }

    val todayCal = Calendar.getInstance()
    val isCurrentMonth = todayCal.get(Calendar.YEAR) == year && todayCal.get(Calendar.MONTH) == month
    val todayDay = if (isCurrentMonth) todayCal.get(Calendar.DAY_OF_MONTH) else -1

    val selectedCal = Calendar.getInstance().apply { timeInMillis = selectedDate }
    val isSelectedMonth = selectedCal.get(Calendar.YEAR) == year && selectedCal.get(Calendar.MONTH) == month
    val selectedDay = if (isSelectedMonth) selectedCal.get(Calendar.DAY_OF_MONTH) else -1

    val eventDays = calendarEvents.mapNotNullTo(mutableSetOf()) { event ->
        val eventCal = Calendar.getInstance().apply { timeInMillis = event.time }
        if (eventCal.get(Calendar.YEAR) == year && eventCal.get(Calendar.MONTH) == month) {
            eventCal.get(Calendar.DAY_OF_MONTH)
        } else null
    }

    val cells = mutableListOf<CalendarCell>()
    cells.addAll(computePreviousMonthTail(offset, daysInPrevMonth, prevCal))
    cells.addAll(computeCurrentMonthDays(cal, daysInMonth, todayDay, selectedDay, eventDays))
    cells.addAll(computeNextMonthHead(42 - cells.size, nextCal))
    return cells
}

/** 上月尾部填充日期（用于日历网格首行对齐）。 */
private fun computePreviousMonthTail(
    offset: Int,
    daysInPrevMonth: Int,
    prevCal: Calendar
): List<CalendarCell> {
    val cells = mutableListOf<CalendarCell>()
    for (i in 0 until offset) {
        val day = daysInPrevMonth - offset + i + 1
        val dayCal = (prevCal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }
        cells.add(
            CalendarCell(
                day = day,
                isCurrentMonth = false,
                isToday = false,
                isSelected = false,
                hasEvents = false,
                timestamp = dayCal.timeInMillis
            )
        )
    }
    return cells
}

/** 当月所有日期单元格。 */
private fun computeCurrentMonthDays(
    cal: Calendar,
    daysInMonth: Int,
    todayDay: Int,
    selectedDay: Int,
    eventDays: Set<Int>
): List<CalendarCell> {
    val cells = mutableListOf<CalendarCell>()
    for (day in 1..daysInMonth) {
        val dayCal = (cal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }
        cells.add(CalendarCell(
            day = day,
            isCurrentMonth = true,
            isToday = day == todayDay,
            isSelected = day == selectedDay,
            hasEvents = eventDays.contains(day),
            timestamp = dayCal.timeInMillis
        ))
    }
    return cells
}

/** 下月头部填充日期（补齐 6×7 网格）。 */
private fun computeNextMonthHead(remaining: Int, nextCal: Calendar): List<CalendarCell> {
    val cells = mutableListOf<CalendarCell>()
    for (day in 1..remaining) {
        val dayCal = (nextCal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, day) }
        cells.add(
            CalendarCell(
                day = day,
                isCurrentMonth = false,
                isToday = false,
                isSelected = false,
                hasEvents = false,
                timestamp = dayCal.timeInMillis
            )
        )
    }
    return cells
}

@Composable
private fun CalendarDayCell(
    cell: CalendarCell,
    onDateSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = LocalTypographyToken.current
    val bgColor = when {
        cell.isToday -> SignalGreen
        cell.isSelected -> SignalGreen.copy(alpha = 0.12f)
        else -> Color.Transparent
    }
    val textColor = when {
        cell.isToday -> Color.White
        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
        cell.isSelected -> SignalGreen
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .padding(3.dp)
            .clip(RoundedCornerShape(14.dp)) // Phase3-Custom: 14dp 非标准圆角档位
            .background(bgColor)
            .clickable(enabled = cell.isCurrentMonth) { onDateSelected(cell.timestamp) },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = cell.day.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (cell.isToday || cell.isSelected) typography.weightBold else typography.weightRegular,
                color = textColor,
                fontSize = 17.sp // Phase3-Custom: 17sp 非标准字号档位
            )
            if (cell.hasEvents) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(
                            if (cell.isToday) Color.White else SignalSky,
                            CircleShape
                        )
                )
            }
        }
    }
}
