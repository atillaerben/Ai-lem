package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FamilyMemberEntity
import com.example.data.ScheduledActivityEntity
import com.example.domain.DayOfWeekTr
import com.example.domain.TimeInterval
import com.example.ui.AilemUiState
import com.example.ui.components.FriendlyEmptyStateCard
import com.example.ui.components.MemberAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.components.ValuePill
import com.example.ui.components.parseHexColor

@Composable
fun CalendarScreen(
    uiState: AilemUiState,
    onSelectDay: (DayOfWeekTr) -> Unit,
    onAddSlot: (Long, DayOfWeekTr, Int, Int) -> Unit,
    onDeleteSlot: (Long) -> Unit,
    onNavigateToActivities: () -> Unit,
    onRequestCompleteScheduled: (ScheduledActivityEntity) -> Unit,
    onOpenReflection: (ScheduledActivityEntity) -> Unit,
    onDeleteScheduled: (Long) -> Unit
) {
    var showAddSlotDialog by remember { mutableStateOf(false) }
    val selectedDay = uiState.selectedDay
    val daySummary = uiState.selectedDaySummary
    val daySlots = uiState.allSlots.filter { it.dayOfWeek == selectedDay.index }
    val dayScheduled = uiState.scheduledActivities.filter { it.dayOfWeek == selectedDay.index }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ortak Boş Zaman ve Takvim",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Aile bireylerinin uygunluklarını renklerle görün",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { showAddSlotDialog = true },
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("calendar_add_slot_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Saat Ekle", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Weekly Day Selector Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DayOfWeekTr.entries.forEach { day ->
                    val isSelected = day == selectedDay
                    val hasCommon = uiState.weeklyCommonSummary[day]?.hasCommonTime == true
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            hasCommon -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectDay(day) }
                            .testTag("calendar_day_${day.index}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = day.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            hasCommon && isSelected -> Color.White
                                            hasCommon -> MaterialTheme.colorScheme.secondary
                                            else -> Color.Transparent
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }

        // Calculated Common Time Result Card OR Alternative Suggestions Card
        item {
            if (daySummary.hasCommonTime) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("common_time_result_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${selectedDay.label} Ortak Boş Zamanı",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        daySummary.commonIntervals.forEach { interval ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = interval.formatRange(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    ValuePill(
                                        text = "${interval.durationMinutes} dk • Tüm Aile",
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = onNavigateToActivities,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calendar_suggest_for_slot_button")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Bu Ortak Zamana Uygun Etkinlik Öner")
                        }
                    }
                }
            } else {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("alternative_time_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${selectedDay.label} için Ortak Zaman Bulunamadı",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        Text(
                            text = "Alternatif zaman önerileri:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        if (daySummary.alternativeSuggestions.isNotEmpty()) {
                            daySummary.alternativeSuggestions.forEach { alt ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "${alt.interval.formatRange()} (${alt.interval.durationMinutes} dk)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = alt.suggestionNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            val bestOtherDay = uiState.weeklyCommonSummary.values.firstOrNull { it.hasCommonTime }
                            Text(
                                text = if (bestOtherDay != null) {
                                    "Bu gün için uygunluk saatlerini güncelleyebilir veya ortak zamanın bulunduğu ${bestOtherDay.dayOfWeek.label} (${bestOtherDay.commonIntervals.first().formatRange()}) gününü değerlendirebilirsiniz."
                                } else {
                                    "Yukarıdaki 'Saat Ekle' düğmesiyle her aile bireyinin uygun saatlerini girin."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }
        }

        // Visual Color-Coded Availability Timeline (08.00 - 23.00)
        item {
            SectionHeader(
                title = "Renkli Uygunluk Çizelgesi",
                subtitle = "${selectedDay.label} • 08.00 - 23.00 arası aile uygunluğu"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Hour markers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("08.00", "12.00", "16.00", "20.00", "23.00").forEach { hr ->
                            Text(
                                text = hr,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val timelineStart = 8 * 60
                    val timelineEnd = 23 * 60
                    val totalSpan = (timelineEnd - timelineStart).toFloat()

                    uiState.members.forEach { member ->
                        val memberSlots = daySlots.filter { it.memberId == member.id }
                        val memberColor = parseHexColor(member.avatarColorHex)

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    MemberAvatar(
                                        name = member.name,
                                        colorHex = member.avatarColorHex,
                                        size = 24.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${member.name} (${member.roleLabel})",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                Text(
                                    text = if (memberSlots.isEmpty()) "Saat girilmedi"
                                    else memberSlots.joinToString(", ") {
                                        TimeInterval(it.startMinute, it.endMinute).formatRange()
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = memberColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(20.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                val trackWidth = maxWidth

                                // Common time highlight band behind
                                daySummary.commonIntervals.forEach { common ->
                                    val s = ((common.startMinute.coerceIn(timelineStart, timelineEnd) - timelineStart) / totalSpan)
                                    val e = ((common.endMinute.coerceIn(timelineStart, timelineEnd) - timelineStart) / totalSpan)
                                    val frac = (e - s).coerceAtLeast(0f)
                                    if (frac > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .offset(x = trackWidth * s)
                                                .width(trackWidth * frac)
                                                .fillMaxHeight()
                                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f))
                                        )
                                    }
                                }

                                // Member slots
                                memberSlots.forEach { slot ->
                                    val s = ((slot.startMinute.coerceIn(timelineStart, timelineEnd) - timelineStart) / totalSpan)
                                    val e = ((slot.endMinute.coerceIn(timelineStart, timelineEnd) - timelineStart) / totalSpan)
                                    val frac = (e - s).coerceAtLeast(0.02f)
                                    Box(
                                        modifier = Modifier
                                            .offset(x = trackWidth * s)
                                            .width(trackWidth * frac)
                                            .fillMaxHeight()
                                            .padding(vertical = 3.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(memberColor)
                                    )
                                }
                            }

                            // Slot delete chips
                            if (memberSlots.isNotEmpty()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    memberSlots.forEach { slot ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = memberColor.copy(alpha = 0.12f)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
                                            ) {
                                                Text(
                                                    text = TimeInterval(slot.startMinute, slot.endMinute).formatRange(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = memberColor
                                                )
                                                Icon(
                                                    imageVector = Icons.Filled.Delete,
                                                    contentDescription = "Aralığı sil",
                                                    tint = memberColor,
                                                    modifier = Modifier
                                                        .size(18.dp)
                                                        .padding(start = 4.dp)
                                                        .clickable { onDeleteSlot(slot.id) }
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
        }

        // Scheduled Activities for Selected Day
        item {
            SectionHeader(
                title = "${selectedDay.label} Planlanan Etkinlikler",
                subtitle = "Tamamlanan etkinliklerden aile puanı ve rozet kazanın"
            )
        }

        if (dayScheduled.isEmpty()) {
            item {
                FriendlyEmptyStateCard(
                    title = "${selectedDay.label} için planlanmış etkinlik yok",
                    description = "Etkinlikler sekmesinden ailenize uygun bir etkinlik seçip bu güne ekleyebilirsiniz."
                )
            }
        } else {
            items(dayScheduled, key = { it.id }) { item ->
                val timeRange = TimeInterval(item.startMinute, item.endMinute).formatRange()
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.isCompleted) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.activityTitle,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "$timeRange • ${item.durationMinutes} dk • ${item.targetValue}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!item.isCompleted) {
                                IconButton(onClick = { onDeleteScheduled(item.id) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Etkinliği kaldır",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (item.isCompleted) {
                                ValuePill(
                                    text = "Tamamlandı • Puan Eklendi",
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = Color.White
                                )
                                OutlinedButton(
                                    onClick = { onOpenReflection(item) },
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Değerlendirme Yaz", style = MaterialTheme.typography.labelMedium)
                                }
                            } else {
                                Button(
                                    onClick = { onRequestCompleteScheduled(item) },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("calendar_complete_${item.id}")
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Tamamlandı Olarak Onayla")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSlotDialog && uiState.members.isNotEmpty()) {
        AddAvailabilitySlotDialog(
            members = uiState.members,
            initialMemberId = uiState.activeMember?.id ?: uiState.members.first().id,
            initialDay = selectedDay,
            onDismiss = { showAddSlotDialog = false },
            onConfirm = { memberId, day, start, end ->
                onAddSlot(memberId, day, start, end)
                showAddSlotDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddAvailabilitySlotDialog(
    members: List<FamilyMemberEntity>,
    initialMemberId: Long,
    initialDay: DayOfWeekTr,
    onDismiss: () -> Unit,
    onConfirm: (Long, DayOfWeekTr, Int, Int) -> Unit
) {
    var selectedMemberId by remember { mutableStateOf(initialMemberId) }
    var selectedDay by remember { mutableStateOf(initialDay) }
    var startHour by remember { mutableIntStateOf(18) }
    var startHalf by remember { mutableStateOf(false) }
    var endHour by remember { mutableIntStateOf(20) }
    var endHalf by remember { mutableStateOf(false) }

    val startMinute = startHour * 60 + if (startHalf) 30 else 0
    val endMinute = endHour * 60 + if (endHalf) 30 else 0
    val isValid = endMinute > startMinute

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Boş Zaman Aralığı Ekle", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Aile Bireyi:", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    members.forEach { member ->
                        FilterChip(
                            selected = selectedMemberId == member.id,
                            onClick = { selectedMemberId = member.id },
                            label = { Text(member.name) }
                        )
                    }
                }

                Text("Gün:", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DayOfWeekTr.entries.forEach { day ->
                        FilterChip(
                            selected = selectedDay == day,
                            onClick = { selectedDay = day },
                            label = { Text(day.shortLabel) }
                        )
                    }
                }

                // Start Time Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Başlangıç: ${TimeInterval.formatMinute(startMinute)}", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(
                            onClick = { if (startHour > 8) startHour-- },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) { Text("-") }
                        OutlinedButton(
                            onClick = { startHalf = !startHalf },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) { Text(if (startHalf) ":30" else ":00") }
                        OutlinedButton(
                            onClick = { if (startHour < 22) startHour++ },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) { Text("+") }
                    }
                }

                // End Time Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Bitiş: ${TimeInterval.formatMinute(endMinute)}", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(
                            onClick = { if (endHour > 9) endHour-- },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) { Text("-") }
                        OutlinedButton(
                            onClick = { endHalf = !endHalf },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) { Text(if (endHalf) ":30" else ":00") }
                        OutlinedButton(
                            onClick = { if (endHour < 23) endHour++ },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) { Text("+") }
                    }
                }

                if (!isValid) {
                    Text(
                        text = "Bitiş saati başlangıçtan sonra olmalıdır.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedMemberId, selectedDay, startMinute, endMinute) },
                enabled = isValid,
                modifier = Modifier.testTag("confirm_add_slot_button")
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}
