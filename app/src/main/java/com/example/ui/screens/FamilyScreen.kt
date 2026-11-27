package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FamilyMemberEntity
import com.example.domain.ActivityCategory
import com.example.domain.AgeGroup
import com.example.domain.DayOfWeekTr
import com.example.domain.DefaultInterestOptions
import com.example.domain.FamilyAvatarColors
import com.example.ui.AilemUiState
import com.example.ui.components.CategoryBreakdownBars
import com.example.ui.components.FriendlyEmptyStateCard
import com.example.ui.components.MemberAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.components.ValuePill
import com.example.ui.components.WeeklyMinutesBarChart
import com.example.ui.components.badgeIcon

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyScreen(
    uiState: AilemUiState,
    onOpenFamilyProfileConfig: () -> Unit,
    onUpdateFamilyName: (String) -> Unit,
    onSaveMember: (FamilyMemberEntity) -> Unit,
    onDeleteMember: (FamilyMemberEntity) -> Unit,
    onClearActiveMemberJournal: () -> Unit,
    onResetSampleFamily: () -> Unit,
    onClearAllData: () -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0: Rapor, 1: Rozetler, 2: Günlük, 3: Ailem & Gizlilik
    var showMemberDialog by remember { mutableStateOf(false) }
    var editingMember by remember { mutableStateOf<FamilyMemberEntity?>(null) }
    var showEditFamilyNameDialog by remember { mutableStateOf(false) }
    var showConfirmResetAllDialog by remember { mutableStateOf(false) }

    val subTabs = listOf("Gelişim Raporu", "Rozetler", "İletişim Günlüğü", "Aile & Gizlilik")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.family?.name ?: "Ailemiz",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onOpenFamilyProfileConfig,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("family_open_profile_config_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ManageAccounts,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Aile Profili", style = MaterialTheme.typography.labelMedium)
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subTabs.forEachIndexed { idx, label ->
                        FilterChip(
                            selected = selectedSubTab == idx,
                            onClick = { selectedSubTab = idx },
                            label = { Text(label) },
                            modifier = Modifier.testTag("family_subtab_$idx")
                        )
                    }
                }
            }
        }

        when (selectedSubTab) {
            // 0: HAFTALIK AİLE GELİŞİM RAPORU (Section 9)
            0 -> {
                item {
                    val report = uiState.weeklyReport
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Haftalık Aile Gelişim Raporu",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Başarıyı bireyler arasında kıyaslamadan, ailece birlikte değerlendiriyoruz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ReportMetricTile(
                                    value = "${report.completedCount}",
                                    label = "Etkinlik",
                                    modifier = Modifier.weight(1f)
                                )
                                ReportMetricTile(
                                    value = "${report.totalMinutesTogether} dk",
                                    label = "Ortak Süre",
                                    modifier = Modifier.weight(1f)
                                )
                                ReportMetricTile(
                                    value = "${report.totalFamilyPoints}",
                                    label = "Aile Puanı",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Günlere Göre Birlikte Geçirilen Süre",
                                style = MaterialTheme.typography.titleMedium
                            )
                            WeeklyMinutesBarChart(dailyMinutes = uiState.weeklyReport.dailyMinutes)
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "En Çok Gerçekleştirilen Etkinlik Türleri",
                                style = MaterialTheme.typography.titleMedium
                            )
                            CategoryBreakdownBars(categoryCounts = uiState.weeklyReport.categoryCounts)
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Üzerinde Çalışılan Değerler",
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (uiState.weeklyReport.valueCounts.isEmpty()) {
                                Text(
                                    text = "Etkinlik tamamladıkça deneyimlediğiniz değerler burada birikecek.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uiState.weeklyReport.valueCounts.entries
                                        .sortedByDescending { it.value }
                                        .forEach { (value, count) ->
                                            ValuePill(
                                                text = "$value ($count)",
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                }
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "Gönüllü Paylaşılan Aile Değerlendirmeleri",
                        subtitle = "${uiState.reflections.size} değerlendirme"
                    )
                }

                if (uiState.reflections.isEmpty()) {
                    item {
                        FriendlyEmptyStateCard(
                            icon = Icons.Filled.Forum,
                            title = "Henüz paylaşılan değerlendirme yok",
                            description = "Bir etkinliği tamamladıktan sonra açılan değerlendirme ekranında hislerinizi paylaşabilirsiniz."
                        )
                    }
                } else {
                    items(uiState.reflections.take(4), key = { it.id }) { log ->
                        ReflectionCard(
                            memberName = log.memberName,
                            activityTitle = log.activityTitle,
                            favoritePart = log.favoritePart,
                            howItFelt = log.howItFelt,
                            learnedNew = log.learnedNew,
                            nextWish = log.nextWish
                        )
                    }
                }
            }

            // 1: OYUNLAŞTIRMA VE ROZETLER (Section 6)
            1 -> {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.tertiary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = "Ortak Aile Puanı",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "${uiState.weeklyReport.totalFamilyPoints} Ortak Aile Puanı",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "${uiState.weeklyReport.unlockedBadgesCount}/${uiState.badges.size} rozet kazanıldı • Rekabetsiz, birlikte başarma!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                items(uiState.badges, key = { it.id }) { badge ->
                    val accent = Color(badge.accentHex)
                    val progress = if (badge.targetProgress > 0) {
                        (badge.currentProgress.toFloat() / badge.targetProgress.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (badge.isUnlocked) {
                                accent.copy(alpha = 0.12f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (badge.isUnlocked) accent.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                        ),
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
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (badge.isUnlocked) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = badgeIcon(badge.id),
                                    contentDescription = badge.title,
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = badge.title,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    ValuePill(
                                        text = if (badge.isUnlocked) "Kazanıldı" else "${badge.currentProgress}/${badge.targetProgress}",
                                        containerColor = if (badge.isUnlocked) accent else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (badge.isUnlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = badge.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = accent,
                                    trackColor = accent.copy(alpha = 0.2f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }

                // Completed History
                item {
                    val completedHistory = uiState.scheduledActivities.filter { it.isCompleted }
                    SectionHeader(
                        title = "Haftalık Etkinlik Geçmişi (${completedHistory.size})",
                        subtitle = "Ailece tamamlanan tüm etkinlikler"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (completedHistory.isEmpty()) {
                        FriendlyEmptyStateCard(
                            title = "Henüz tamamlanmış etkinlik yok",
                            description = "Takvimdeki etkinlikleri tamamladığınızda burada listelenecek."
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            completedHistory.forEach { item ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.activityTitle, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = "${DayOfWeekTr.fromIndex(item.dayOfWeek).label} • ${item.durationMinutes} dk • ${item.targetValue}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        ValuePill(text = "Tamamlandı")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2: AİLE İLETİŞİMİ GÜNLÜĞÜ (Section 8)
            2 -> {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Günün Aile Düşünme Sorusu",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "\"Bugün birbirimizi daha iyi anlamak için ne yaptık?\"",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                if (uiState.reflections.isEmpty()) {
                    item {
                        FriendlyEmptyStateCard(
                            icon = Icons.Filled.Forum,
                            title = "Aile İletişimi Günlüğü henüz boş",
                            description = "Bir etkinliği tamamladığınızda açılan değerlendirme ekranında aile üyeleri düşüncelerini paylaşabilir."
                        )
                    }
                } else {
                    items(uiState.reflections, key = { it.id }) { log ->
                        ReflectionCard(
                            memberName = log.memberName,
                            activityTitle = log.activityTitle,
                            favoritePart = log.favoritePart,
                            howItFelt = log.howItFelt,
                            learnedNew = log.learnedNew,
                            nextWish = log.nextWish
                        )
                    }
                }
            }

            // 3: AİLE PROFİLİ, SENKRONİZASYON VE GİZLİLİK (Sections 2 & 11)
            3 -> {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Aile Adı", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(uiState.family?.name ?: "Ailemiz", style = MaterialTheme.typography.titleLarge)
                            }
                            OutlinedButton(
                                onClick = { showEditFamilyNameDialog = true },
                                shape = RoundedCornerShape(50)
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Düzenle")
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "Aile Bireyleri (${uiState.members.size})",
                        subtitle = "Çocuklara ait yalnızca minimum profil bilgisi saklanır",
                        actionLabel = "+ Üye Ekle",
                        onActionClick = {
                            editingMember = null
                            showMemberDialog = true
                        }
                    )
                }

                items(uiState.members, key = { it.id }) { member ->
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
                            MemberAvatar(name = member.name, colorHex = member.avatarColorHex, size = 44.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${member.name} • ${member.roleLabel}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${member.ageGroup} • ${member.interestsCsv.split(",").take(3).joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                editingMember = member
                                showMemberDialog = true
                            }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Üyeyi düzenle")
                            }
                            if (uiState.members.size > 1) {
                                IconButton(onClick = { onDeleteMember(member) }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Üyeyi sil",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                // Cloud Sync Readiness & Privacy Controls (Section 11)
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CloudQueue, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Veri Saklama & Bulut Senkronizasyon Mimarisi", style = MaterialTheme.typography.titleSmall)
                            }
                            Text(
                                text = "Verileriniz cihazda yerel Room veritabanında güvenle saklanır ve uygulama kapatılsa da kaybolmaz. Soyut veri katmanı (AilemDataSource) gelecekte Firebase Firestore ile çoklu cihaz senkronizasyonuna hazırdır.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Gizlilik ve Veri Yönetimi", style = MaterialTheme.typography.titleMedium)
                            }
                            OutlinedButton(
                                onClick = onClearActiveMemberJournal,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${uiState.activeMember?.name ?: "Aktif Üye"} Defter Kayıtlarını Sil")
                            }
                            OutlinedButton(
                                onClick = onResetSampleFamily,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Örnek Aile Verilerini Yeniden Yükle")
                            }
                            Button(
                                onClick = { showConfirmResetAllDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("privacy_clear_all_button")
                            ) {
                                Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Tüm Verileri Sil ve Sıfırdan Başla")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showEditFamilyNameDialog) {
        var nameInput by remember { mutableStateOf(uiState.family?.name.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showEditFamilyNameDialog = false },
            title = { Text("Aile Adını Güncelle") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Aile Adı") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateFamilyName(nameInput)
                    showEditFamilyNameDialog = false
                }) { Text("Kaydet") }
            },
            dismissButton = {
                TextButton(onClick = { showEditFamilyNameDialog = false }) { Text("İptal") }
            }
        )
    }

    if (showMemberDialog) {
        MemberEditorDialog(
            existing = editingMember,
            defaultColorHex = FamilyAvatarColors[uiState.members.size % FamilyAvatarColors.size],
            onDismiss = { showMemberDialog = false },
            onSave = { member ->
                onSaveMember(member)
                showMemberDialog = false
            }
        )
    }

    if (showConfirmResetAllDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmResetAllDialog = false },
            title = { Text("Tüm Verileri Sil") },
            text = {
                Text("Aile profili, takvim, duygu defteri ve tüm yerel kayıtlar kalıcı olarak silinecek. Devam etmek istiyor musunuz?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmResetAllDialog = false
                        onClearAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Evet, Sil") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmResetAllDialog = false }) { Text("Vazgeç") }
            }
        )
    }
}

@Composable
private fun ReportMetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ReflectionCard(
    memberName: String,
    activityTitle: String,
    favoritePart: String,
    howItFelt: String,
    learnedNew: String,
    nextWish: String
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = memberName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                ValuePill(text = activityTitle)
            }
            if (favoritePart.isNotBlank()) {
                Text("En çok hoşuma giden: $favoritePart", style = MaterialTheme.typography.bodyMedium)
            }
            if (howItFelt.isNotBlank()) {
                Text("Hissettiklerim: $howItFelt", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (learnedNew.isNotBlank()) {
                Text("Yeni öğrendiğim: $learnedNew", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (nextWish.isNotBlank()) {
                Text("Sonraki dileğim: $nextWish", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemberEditorDialog(
    existing: FamilyMemberEntity?,
    defaultColorHex: String,
    onDismiss: () -> Unit,
    onSave: (FamilyMemberEntity) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var role by remember { mutableStateOf(existing?.roleLabel ?: "Çocuk") }
    var ageGroup by remember {
        mutableStateOf(
            if (existing != null) AgeGroup.fromLabel(existing.ageGroup) else AgeGroup.AGE_10_13
        )
    }
    val interests = remember {
        mutableStateListOf<String>().apply {
            if (existing != null) {
                addAll(existing.interestsCsv.split(",").map(String::trim).filter { it.isNotBlank() })
            } else {
                add("Kutu oyunları")
                add("Sohbet ve hikâye")
            }
        }
    }
    val categories = remember {
        mutableStateListOf<String>().apply {
            if (existing != null) {
                addAll(existing.preferredCategoriesCsv.split(",").map(String::trim).filter { it.isNotBlank() })
            } else {
                add(ActivityCategory.OYUN.label)
                add(ActivityCategory.SOHBET.label)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Yeni Aile Bireyi" else "Profili Düzenle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Ad veya Takma Ad") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Rol (Anne, Baba, Çocuk vb.)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Yaş Grubu:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AgeGroup.entries.forEach { group ->
                        FilterChip(
                            selected = ageGroup == group,
                            onClick = { ageGroup = group },
                            label = { Text(group.label) }
                        )
                    }
                }
                Text("İlgi Alanları:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DefaultInterestOptions.take(6).forEach { opt ->
                        val picked = opt in interests
                        FilterChip(
                            selected = picked,
                            onClick = { if (picked) interests.remove(opt) else interests.add(opt) },
                            label = { Text(opt) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            FamilyMemberEntity(
                                id = existing?.id ?: 0L,
                                name = name.trim(),
                                roleLabel = role.trim().ifBlank { "Aile Bireyi" },
                                ageGroup = ageGroup.label,
                                avatarColorHex = existing?.avatarColorHex ?: defaultColorHex,
                                interestsCsv = interests.joinToString(","),
                                preferredCategoriesCsv = categories.joinToString(",")
                            )
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) { Text("Kaydet") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal") }
        }
    )
}
