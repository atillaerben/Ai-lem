package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.ActivityCategory
import com.example.domain.DayOfWeekTr

@Composable
fun WeeklyMinutesBarChart(
    dailyMinutes: Map<DayOfWeekTr, Int>,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    val maxVal = (dailyMinutes.values.maxOrNull() ?: 0).coerceAtLeast(30)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp)
        ) {
            val days = DayOfWeekTr.entries
            val count = days.size
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.48f).coerceAtLeast(14f)
            val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

            days.forEachIndexed { index, day ->
                val minutes = dailyMinutes[day] ?: 0
                val left = index * slotWidth + (slotWidth - barWidth) / 2f

                // Track background
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 8f),
                    size = Size(barWidth, size.height - 16f),
                    cornerRadius = radius
                )

                // Filled bar
                val ratio = (minutes.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val barHeight = ((size.height - 16f) * ratio).coerceAtLeast(if (minutes > 0) 14f else 0f)
                if (barHeight > 0f) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, size.height - 8f - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = radius
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            DayOfWeekTr.entries.forEach { day ->
                val mins = dailyMinutes[day] ?: 0
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = day.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (mins > 0) "${mins}d" else "-",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (mins > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryBreakdownBars(
    categoryCounts: Map<ActivityCategory, Int>,
    modifier: Modifier = Modifier
) {
    if (categoryCounts.isEmpty()) {
        Text(
            text = "Henüz tamamlanan etkinlik kategorisi bulunmuyor.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    val sorted = categoryCounts.entries.sortedByDescending { it.value }
    val maxCount = sorted.first().value.coerceAtLeast(1)
    val palette = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        Color(0xFF7C6BA8),
        Color(0xFF5A8EC4)
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        sorted.forEachIndexed { idx, (category, count) ->
            val accent = palette[idx % palette.size]
            val fraction = (count.toFloat() / maxCount.toFloat()).coerceIn(0.15f, 1f)
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$count etkinlik",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accent.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(accent)
                    )
                }
            }
        }
    }
}
