package com.example.infohub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.infohub.data.db.entity.TodoEntity
import java.util.*

@Composable
fun CalendarView(
    currentMonth: Calendar,
    selectedDate: Calendar,
    todosForMonth: List<TodoEntity>,
    onDateSelected: (Calendar) -> Unit,
    onMonthChanged: (Calendar) -> Unit
) {
    val today = Calendar.getInstance()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Month navigation
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                val cal = Calendar.getInstance().apply { time = currentMonth.time }
                cal.add(Calendar.MONTH, -1)
                onMonthChanged(cal)
            }) {
                Text("<", fontWeight = FontWeight.Bold)
            }

            Text(
                text = "${currentMonth.get(Calendar.YEAR)}年${currentMonth.get(Calendar.MONTH) + 1}月",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            IconButton(onClick = {
                val cal = Calendar.getInstance().apply { time = currentMonth.time }
                cal.add(Calendar.MONTH, 1)
                onMonthChanged(cal)
            }) {
                Text(">", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Weekday headers
        val weekdays = listOf("日", "一", "二", "三", "四", "五", "六")
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            weekdays.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.width(40.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Calendar grid
        val firstDayOfMonth = Calendar.getInstance().apply {
            set(Calendar.YEAR, currentMonth.get(Calendar.YEAR))
            set(Calendar.MONTH, currentMonth.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val startDayOfWeek = firstDayOfMonth.get(Calendar.DAY_OF_WEEK) - 1
        val daysInMonth = currentMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
        val prevMonthDays = Calendar.getInstance().apply {
            set(Calendar.YEAR, currentMonth.get(Calendar.YEAR))
            set(Calendar.MONTH, currentMonth.get(Calendar.MONTH) - 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Build dates with dots for todos
        val todoDates = todosForMonth
            .filter { it.dueDate != null }
            .map { Calendar.getInstance().apply { timeInMillis = it.dueDate!! } }
            .groupBy { "${it.get(Calendar.DAY_OF_MONTH)}" }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
        ) {
            var dayCounter = 0
            for (week in 0..5) {
                if (dayCounter >= daysInMonth && week > 0) break

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (dayOfWeek in 0..6) {
                        val dayNum = week * 7 + dayOfWeek - startDayOfWeek + 1
                        if (dayNum < 1 || dayNum > daysInMonth) {
                            // Empty cell or previous/next month
                            val displayDay = if (dayNum < 1) prevMonthDays + dayNum else dayNum - daysInMonth
                            Box(
                                modifier = Modifier.size(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (dayNum < 1) "$displayDay" else "$displayDay",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                            }
                        } else {
                            dayCounter = dayNum
                            val isToday = dayNum == today.get(Calendar.DAY_OF_MONTH) &&
                                    currentMonth.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                                    currentMonth.get(Calendar.YEAR) == today.get(Calendar.YEAR)
                            val isSelected = dayNum == selectedDate.get(Calendar.DAY_OF_MONTH) &&
                                    currentMonth.get(Calendar.MONTH) == selectedDate.get(Calendar.MONTH) &&
                                    currentMonth.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR)
                            val hasTodo = todoDates.containsKey("$dayNum")

                            Column(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        val cal = Calendar.getInstance().apply {
                                            set(Calendar.YEAR, currentMonth.get(Calendar.YEAR))
                                            set(Calendar.MONTH, currentMonth.get(Calendar.MONTH))
                                            set(Calendar.DAY_OF_MONTH, dayNum)
                                        }
                                        onDateSelected(cal)
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (isToday || isSelected) 32.dp else 28.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                isToday -> MaterialTheme.colorScheme.primaryContainer
                                                else -> Color.Transparent
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$dayNum",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                            isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                                if (hasTodo) {
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.error)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }
}
