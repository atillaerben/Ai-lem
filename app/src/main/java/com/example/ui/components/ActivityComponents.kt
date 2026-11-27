package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ActivityItemEntity
import com.example.data.FamilyMemberEntity
import com.example.data.ScheduledActivityEntity
import com.example.domain.BadgeEngine
import com.example.domain.DayCommonTimeSummary
import com.example.domain.DayOfWeekTr
import com.example.domain.FamilyValue
import com.example.domain.TimeInterval

@Composable
fun ActivityCard(
    activity: ActivityItemEntity,
    onCardClick: () -> Unit,
    onAddToCalendarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (activity.isAiGenerated) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onCardClick)
            .testTag("activity_card_${activity.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (activity.isAiGenerated) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(activity.category),
                        contentDescription = activity.category,
                        tint = if (activity.isAiGenerated) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondary
                        }
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = activity.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (activity.isAiGenerated) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Yapay zekâ önerisi",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = activity.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ValuePill(
                    text = "${activity.durationMinutes} dk",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
                ValuePill(
                    text = "Değer: ${activity.targetValue}",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                ValuePill(
                    text = if (activity.isIndoor) "Evde" else "Dışarıda",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = activity.communicationBenefit,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Malzeme: ${activity.materials}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onAddToCalendarClick,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("add_calendar_btn_${activity.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Takvime Ekle", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityDetailBottomSheet(
    activity: ActivityItemEntity,
    onDismiss: () -> Unit,
    onScheduleClick: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(activity.category),
                        contentDescription = activity.category,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = activity.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = activity.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ValuePill(
                    text = "${activity.durationMinutes} dakika",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
                ValuePill(text = activity.targetValue)
                ValuePill(
                    text = if (activity.isIndoor) "Evde" else "Dışarıda",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val matchedValue = FamilyValue.fromLabel(activity.targetValue)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Değerler Eğitimi Odağı • ${activity.targetValue}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = matchedValue.educationFocus,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f)
                    )
                }
            }

            DetailInfoBlock(title = "Gerekli Malzemeler", body = activity.materials)
            DetailInfoBlock(title = "Nasıl Uygulanır? (Yaşayarak Öğrenme)", body = activity.howToDo)
            DetailInfoBlock(
                title = "Değerler Eğitimi Kazanımı ve Aile İletişimine Katkısı",
                body = activity.communicationBenefit
            )
            DetailInfoBlock(
                title = "Değer Üzerine Ailece Düşünme Sorusu",
                body = "\"${activity.reflectionPrompt}\""
            )

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onScheduleClick,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("detail_add_to_calendar_button")
            ) {
                Icon(imageVector = Icons.Filled.CalendarMonth, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Aile Takvimine Ekle")
            }
        }
    }
}

@Composable
private fun DetailInfoBlock(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddToCalendarDialog(
    activity: ActivityItemEntity,
    weeklyCommonSummary: Map<DayOfWeekTr, DayCommonTimeSummary>,
    initialDay: DayOfWeekTr,
    onDismiss: () -> Unit,
    onConfirm: (DayOfWeekTr, Int) -> Unit
) {
    var selectedDay by remember { mutableStateOf(initialDay) }
    val dayCommon = weeklyCommonSummary[selectedDay]
    val suggestedStart = dayCommon?.commonIntervals?.firstOrNull()?.startMinute ?: (19 * 60)
    var selectedStartMinute by remember(selectedDay) { mutableIntStateOf(suggestedStart) }

    val quickHours = listOf(10 * 60, 14 * 60 + 30, 17 * 60, 18 * 60 + 30, 19 * 60, 19 * 60 + 30, 20 * 60)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Aile Takvimine Ekle",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "${activity.title} (${activity.durationMinutes} dk)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Gün Seçin:",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DayOfWeekTr.entries.forEach { day ->
                        val hasCommon = weeklyCommonSummary[day]?.hasCommonTime == true
                        FilterChip(
                            selected = selectedDay == day,
                            onClick = { selectedDay = day },
                            label = {
                                Text(if (hasCommon) "${day.shortLabel} •" else day.shortLabel)
                            }
                        )
                    }
                }

                if (dayCommon?.hasCommonTime == true) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "Ortak boş zaman: ${
                                dayCommon.commonIntervals.joinToString(", ") { it.formatRange() }
                            }",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Text(
                    text = "Başlangıç Saati:",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val options = (listOfNotNull(dayCommon?.commonIntervals?.firstOrNull()?.startMinute) + quickHours)
                        .distinct()
                        .sorted()
                    options.forEach { minute ->
                        FilterChip(
                            selected = selectedStartMinute == minute,
                            onClick = { selectedStartMinute = minute },
                            label = { Text(TimeInterval.formatMinute(minute)) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedDay, selectedStartMinute) },
                modifier = Modifier.testTag("confirm_schedule_button")
            ) {
                Text("Planla")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Vazgeç")
            }
        }
    )
}

@Composable
fun CompleteActivityConfirmDialog(
    scheduled: ScheduledActivityEntity,
    members: List<FamilyMemberEntity>,
    onDismiss: () -> Unit,
    onConfirmComplete: (List<Long>) -> Unit
) {
    val selectedIds = remember(members) {
        mutableStateListOf<Long>().apply { addAll(members.map { it.id }) }
    }
    val rewardPoints = BadgeEngine.calculatePointsForActivity(scheduled.durationMinutes)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Etkinliği Birlikte Tamamla", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = scheduled.activityTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Katılan aile bireylerini onaylayın. Ortak aile puanı (+$rewardPoints puan) yalnızca bir kez eklenir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                members.forEach { member ->
                    val checked = member.id in selectedIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                if (checked && selectedIds.size > 1) {
                                    selectedIds.remove(member.id)
                                } else if (!checked) {
                                    selectedIds.add(member.id)
                                }
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isNowChecked ->
                                if (isNowChecked && member.id !in selectedIds) {
                                    selectedIds.add(member.id)
                                } else if (!isNowChecked && selectedIds.size > 1) {
                                    selectedIds.remove(member.id)
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        MemberAvatar(
                            name = member.name,
                            colorHex = member.avatarColorHex,
                            size = 28.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${member.name} (${member.roleLabel})",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmComplete(selectedIds.toList()) },
                modifier = Modifier.testTag("confirm_complete_activity_button")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tamamlandı Olarak Onayla")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostActivityReflectionBottomSheet(
    scheduled: ScheduledActivityEntity,
    activeMember: FamilyMemberEntity?,
    members: List<FamilyMemberEntity>,
    onSelectMember: (Long) -> Unit,
    onDismiss: () -> Unit,
    onSave: (FamilyMemberEntity, String, String, String, String) -> Unit
) {
    var favoritePart by remember { mutableStateOf("") }
    var howItFelt by remember { mutableStateOf("") }
    var learnedNew by remember { mutableStateOf("") }
    var nextWish by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Aile İletişimi Günlüğü",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "'${scheduled.activityTitle}' sonrası kısa değerlendirme",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Ailece Düşünme Sorusu",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = scheduled.reflectionPrompt,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            ActiveMemberSwitcherRow(
                members = members,
                activeMemberId = activeMember?.id ?: 0L,
                onSelectMember = onSelectMember,
                label = "Değerlendirmeyi Paylaşan:"
            )

            OutlinedTextField(
                value = favoritePart,
                onValueChange = { favoritePart = it },
                label = { Text("Bugünkü etkinlikte en çok ne hoşuna gitti?") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = howItFelt,
                onValueChange = { howItFelt = it },
                label = { Text("Ailenle birlikte olmak sana nasıl hissettirdi?") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = learnedNew,
                onValueChange = { learnedNew = it },
                label = { Text("Bugün ailenden yeni öğrendiğin bir şey oldu mu?") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
            OutlinedTextField(
                value = nextWish,
                onValueChange = { nextWish = it },
                label = { Text("Bir sonraki etkinlikte ne yapmak istersin?") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Sonra")
                }
                Button(
                    onClick = {
                        val member = activeMember ?: return@Button
                        if (favoritePart.isNotBlank() || howItFelt.isNotBlank() || learnedNew.isNotBlank() || nextWish.isNotBlank()) {
                            onSave(member, favoritePart, howItFelt, learnedNew, nextWish)
                        } else {
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("save_reflection_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Günlüğe Kaydet")
                }
            }
        }
    }
}
