package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ActivityItemEntity
import com.example.data.ScheduledActivityEntity
import com.example.domain.DayOfWeekTr
import com.example.domain.MoodType
import com.example.domain.TimeInterval
import com.example.ui.AilemUiState
import com.example.ui.components.ActiveMemberSwitcherRow
import com.example.ui.components.ActivityCard
import com.example.ui.components.MemberAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.components.ValuePill
import com.example.ui.components.badgeIcon
import com.example.ui.navigation.AilemTab

@Composable
fun HomeScreen(
    uiState: AilemUiState,
    onSelectMember: (Long) -> Unit,
    onNavigateTab: (AilemTab) -> Unit,
    onOpenFamilyProfile: () -> Unit,
    onOpenActivityDetail: (ActivityItemEntity) -> Unit,
    onAddActivityToCalendar: (ActivityItemEntity) -> Unit,
    onRequestCompleteScheduled: (ScheduledActivityEntity) -> Unit,
    onQuickMoodSelected: (MoodType) -> Unit
) {
    val upcomingActivities = uiState.scheduledActivities.filter { !it.isCompleted }.take(3)
    val nextCommon = uiState.nextCommonTimeDay

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Warm Greeting Banner (Section 10)
        item {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_family_home_banner_1795804836888),
                        contentDescription = "Aile karşılama görseli",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF2E241F).copy(alpha = 0.28f),
                                        Color(0xFF2E241F).copy(alpha = 0.78f)
                                    )
                                )
                            )
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenFamilyProfile)
                            .testTag("home_open_family_profile_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ManageAccounts,
                                contentDescription = "Aile Profilini Yapılandır",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Aile Profili",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f)
                        ) {
                            Text(
                                text = uiState.family?.name ?: "Ailemiz",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Merhaba AİLEMİZ!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Birlikte geçirilen zaman, en güzel hatıradır.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        // Active Profile Switcher
        item {
            ActiveMemberSwitcherRow(
                members = uiState.members,
                activeMemberId = uiState.activeMemberId,
                onSelectMember = onSelectMember
            )
        }

        // 1. ORTAK ZAMANIMIZ
        item {
            SectionHeader(
                title = "1. Ortak Zamanımız",
                subtitle = "Tüm aile bireylerinin birlikte uygun olduğu saatler",
                actionLabel = "Takvim",
                onActionClick = { onNavigateTab(AilemTab.CALENDAR) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onNavigateTab(AilemTab.CALENDAR) }
                    .testTag("home_common_time_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = "Ortak zaman",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            if (nextCommon != null && nextCommon.commonIntervals.isNotEmpty()) {
                                val firstSlot = nextCommon.commonIntervals.first()
                                Text(
                                    text = "${nextCommon.dayOfWeek.label} • ${firstSlot.formatRange()}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Tüm aile (${uiState.members.size} kişi) ${firstSlot.durationMinutes} dakika boyunca uygun!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            } else {
                                Text(
                                    text = "Henüz ortak zaman bulunamadı",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "Takvimden boş saatlerinizi girin veya alternatif önerileri inceleyin.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        uiState.members.forEach { member ->
                            MemberAvatar(
                                name = member.name,
                                colorHex = member.avatarColorHex,
                                size = 30.dp
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        val commonDaysCount = uiState.weeklyCommonSummary.values.count { it.hasCommonTime }
                        ValuePill(
                            text = "Haftada $commonDaysCount ortak gün",
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            contentColor = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // 2. BUGÜNÜN ETKİNLİK ÖNERİLERİ (3 smart alternatives)
        item {
            SectionHeader(
                title = "2. Bugünün Etkinlik Önerileri",
                subtitle = "Ailenizin yaşlarına ve ortak süresine özel 3 alternatif",
                actionLabel = "Tümü & AI",
                onActionClick = { onNavigateTab(AilemTab.ACTIVITIES) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.topThreeRecommendations.forEach { activity ->
                    ActivityCard(
                        activity = activity,
                        onCardClick = { onOpenActivityDetail(activity) },
                        onAddToCalendarClick = { onAddActivityToCalendar(activity) }
                    )
                }
                OutlinedButton(
                    onClick = { onNavigateTab(AilemTab.ACTIVITIES) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_open_ai_assistant_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Yapay Zekâ Asistanından Özel Etkinlik İste")
                }
            }
        }

        // 3. AİLE TAKVİMİMİZ
        item {
            SectionHeader(
                title = "3. Aile Takvimimiz",
                subtitle = "Yaklaşan planlı aile etkinlikleri",
                actionLabel = "Takvime Git",
                onActionClick = { onNavigateTab(AilemTab.CALENDAR) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (upcomingActivities.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Yaklaşan planlı etkinlik yok. Yukarıdaki önerilerden birini tek dokunuşla takvime ekleyebilirsiniz.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    upcomingActivities.forEach { scheduled ->
                        val dayLabel = DayOfWeekTr.fromIndex(scheduled.dayOfWeek).label
                        val timeRange = TimeInterval(scheduled.startMinute, scheduled.endMinute).formatRange()
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.tertiaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = scheduled.activityTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$dayLabel • $timeRange (${scheduled.durationMinutes} dk)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = { onRequestCompleteScheduled(scheduled) },
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("home_complete_scheduled_${scheduled.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tamamla", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. DUYGU VE DÜŞÜNCE DEFTERİM
        item {
            val activeName = uiState.activeMember?.name ?: "Üye"
            SectionHeader(
                title = "4. Duygu ve Düşünce Defterim",
                subtitle = "$activeName için güvenli ve kişisel alan",
                actionLabel = "Deftere Git",
                onActionClick = { onNavigateTab(AilemTab.JOURNAL) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Özel defter",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Bugün kendini nasıl hissediyorsun, $activeName?",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MoodType.entries.forEach { mood ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onQuickMoodSelected(mood) }
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                                    .testTag("home_mood_${mood.name}")
                            ) {
                                Text(text = mood.emoji, fontSize = 26.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = mood.label.split(" ").first(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. ROZETLERİMİZ
        item {
            val unlockedCount = uiState.badges.count { it.isUnlocked }
            SectionHeader(
                title = "5. Rozetlerimiz",
                subtitle = "$unlockedCount/${uiState.badges.size} aile rozeti • ${uiState.weeklyReport.totalFamilyPoints} ortak aile puanı",
                actionLabel = "Tümü",
                onActionClick = { onNavigateTab(AilemTab.FAMILY) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(uiState.badges, key = { it.id }) { badge ->
                    val accent = Color(badge.accentHex)
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (badge.isUnlocked) {
                                accent.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (badge.isUnlocked) accent.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .width(126.dp)
                            .clickable { onNavigateTab(AilemTab.FAMILY) }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (badge.isUnlocked) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = badgeIcon(badge.id),
                                    contentDescription = badge.title,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = badge.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (badge.isUnlocked) "Kazanıldı" else "${badge.currentProgress}/${badge.targetProgress}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (badge.isUnlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 6. AİLE GELİŞİM RAPORUMUZ
        item {
            SectionHeader(
                title = "6. Aile Gelişim Raporumuz",
                subtitle = "Rekabetsiz, ailece ortak başarı özeti",
                actionLabel = "Raporu Aç",
                onActionClick = { onNavigateTab(AilemTab.FAMILY) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onNavigateTab(AilemTab.FAMILY) }
                    .testTag("home_weekly_report_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.tertiary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Insights,
                                contentDescription = "Haftalık Gelişim Raporu",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${uiState.weeklyReport.completedCount} Etkinlik • ${uiState.weeklyReport.totalMinutesTogether} Dakika",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            val topValues = uiState.weeklyReport.valueCounts.keys.take(3).joinToString(", ")
                            Text(
                                text = if (topValues.isNotBlank()) "Deneyimlenen değerler: $topValues"
                                else "İlk etkinliğinizi tamamlayarak haftalık raporunuzu başlatın.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                                maxLines = 2
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
