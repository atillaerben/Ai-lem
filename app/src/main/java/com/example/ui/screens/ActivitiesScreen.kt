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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ActivityItemEntity
import com.example.domain.ActivityCategory
import com.example.domain.FamilyValue
import com.example.ui.AiAssistantUiState
import com.example.ui.AilemUiState
import com.example.ui.components.ActivityCard
import com.example.ui.components.FriendlyEmptyStateCard
import com.example.ui.components.SectionHeader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActivitiesScreen(
    uiState: AilemUiState,
    aiState: AiAssistantUiState,
    onAskGemini: (String, Int, String) -> Unit,
    onOpenActivityDetail: (ActivityItemEntity) -> Unit,
    onAddActivityToCalendar: (ActivityItemEntity) -> Unit
) {
    var aiPrompt by remember { mutableStateOf("") }
    var aiDuration by remember { mutableIntStateOf(30) }
    var aiTargetValue by remember { mutableStateOf("Empati ve Birbirini Dinleme") }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedValue by remember { mutableStateOf<FamilyValue?>(null) }
    var indoorFilter by remember { mutableStateOf<Boolean?>(null) } // null = all, true = indoor, false = outdoor

    val presetPrompts = listOf(
        "Bu akşam 30 dakikamız var. Çocuklarımız 10 ve 13 yaşında. Empati ve birbirimizi dinleme üzerine değerler eğitimi odaklı bir etkinlik öner.",
        "Aile içinde adalet, eşit söz hakkı ve dürüstlük değerlerini oyunla pekiştiren 25 dakikalık bir etkinlik tasarla.",
        "Hafta sonu doğada yardımlaşma, sorumluluk ve şükür değerlerini yaşatarak öğreten 45 dakikalık bir etkinlik hazırla."
    )

    val filteredActivities = remember(uiState.activities, searchQuery, selectedCategory, selectedValue, indoorFilter) {
        uiState.activities.filter { activity ->
            val matchesQuery = searchQuery.isBlank() ||
                activity.title.contains(searchQuery, ignoreCase = true) ||
                activity.targetValue.contains(searchQuery, ignoreCase = true) ||
                activity.category.contains(searchQuery, ignoreCase = true)
            val matchesCat = selectedCategory == null || activity.category == selectedCategory
            val matchesValue = selectedValue == null ||
                activity.targetValue.contains(selectedValue!!.label, ignoreCase = true) ||
                (selectedValue == FamilyValue.SUKUR && activity.targetValue.contains("Şükür", ignoreCase = true)) ||
                (selectedValue == FamilyValue.DINLEME && activity.targetValue.contains("Dinleme", ignoreCase = true))
            val matchesIndoor = indoorFilter == null || activity.isIndoor == indoorFilter
            matchesQuery && matchesCat && matchesValue && matchesIndoor
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section 5: Gemini AI Activity Assistant
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Yapay Zekâ Asistanı",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Değerler Eğitimi AI Asistanı",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Ailenizin yaşlarına uygun, değerleri yaşayarak öğreten etkinlikler",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }

                    // Quick Prompt Presets
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(presetPrompts) { preset ->
                            FilterChip(
                                selected = aiPrompt == preset,
                                onClick = { aiPrompt = preset },
                                label = {
                                    Text(
                                        text = if (preset.length > 42) preset.take(42) + "..." else preset,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }

                    // Duration & Value quick chips
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(15, 30, 45, 60).forEach { mins ->
                            FilterChip(
                                selected = aiDuration == mins,
                                onClick = { aiDuration = mins },
                                label = { Text("$mins dk") }
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val values = listOf("Empati ve Birbirini Dinleme") + FamilyValue.entries.map { it.label }
                        items(values.distinct()) { value ->
                            FilterChip(
                                selected = aiTargetValue == value,
                                onClick = { aiTargetValue = value },
                                label = { Text(value, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = aiPrompt,
                        onValueChange = { aiPrompt = it },
                        label = { Text("Özel isteğinizi yazın (isteğe bağlı)") },
                        placeholder = { Text("Örn: Bu akşam 30 dakikamız var, empati üzerine bir oyun öner...") },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_prompt_input")
                    )

                    Button(
                        onClick = {
                            val finalPrompt = aiPrompt.ifBlank {
                                "Bu akşam $aiDuration dakikamız var. $aiTargetValue değerini güçlendiren, evdeki herkesin keyifle katılabileceği etkinlik öner."
                            }
                            onAskGemini(finalPrompt, aiDuration, aiTargetValue)
                        },
                        enabled = aiState !is AiAssistantUiState.Loading,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("ai_generate_button")
                    ) {
                        if (aiState is AiAssistantUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Aileniz için etkinlik tasarlanıyor...")
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Yapay Zekâ ile Etkinlik Üret")
                        }
                    }

                    // AI Result / Transparent Error + Offline Fallback
                    when (aiState) {
                        is AiAssistantUiState.Success -> {
                            Text(
                                text = "Yapay Zekâ Önerileri (Kataloğa eklendi):",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            aiState.generatedActivities.forEach { generated ->
                                ActivityCard(
                                    activity = generated,
                                    onCardClick = { onOpenActivityDetail(generated) },
                                    onAddToCalendarClick = { onAddActivityToCalendar(generated) }
                                )
                            }
                        }
                        is AiAssistantUiState.Error -> {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = aiState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                            if (aiState.fallbackSuggestions.isNotEmpty()) {
                                Text(
                                    text = "Çevrimdışı Örnek Etkinlik Önerileri:",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                aiState.fallbackSuggestions.take(2).forEach { fallback ->
                                    ActivityCard(
                                        activity = fallback,
                                        onCardClick = { onOpenActivityDetail(fallback) },
                                        onAddToCalendarClick = { onAddActivityToCalendar(fallback) }
                                    )
                                }
                            }
                        }
                        else -> Unit
                    }
                }
            }
        }

        // Smart Top 3 Alternatives based on Common Free Time
        item {
            val commonMinutes = uiState.nextCommonTimeDay?.commonIntervals?.maxOfOrNull { it.durationMinutes } ?: 60
            SectionHeader(
                title = "Ailemize Özel 3 Alternatif",
                subtitle = "$commonMinutes dk ortak zaman ve aile yaş gruplarına göre seçildi"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.topThreeRecommendations.forEach { activity ->
                    ActivityCard(
                        activity = activity,
                        onCardClick = { onOpenActivityDetail(activity) },
                        onAddToCalendarClick = { onAddActivityToCalendar(activity) }
                    )
                }
            }
        }

        // Full Catalog Search & Filters (27+ Values Education Activities)
        item {
            SectionHeader(
                title = "Değerler Eğitimi Kataloğu (${filteredActivities.size})",
                subtitle = "Hedef değere, kategoriye ve mekâna göre filtreleyin"
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("Etkinlik, değer (örn. Adalet, Empati) veya kategori ara...") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("activities_search_input")
            )
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Değerler Eğitimi Odağına Göre Seç:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = selectedValue == null,
                        onClick = { selectedValue = null },
                        label = { Text("Tüm Değerler") },
                        modifier = Modifier.testTag("value_filter_all")
                    )
                }
                items(FamilyValue.entries) { value ->
                    FilterChip(
                        selected = selectedValue == value,
                        onClick = {
                            selectedValue = if (selectedValue == value) null else value
                        },
                        label = { Text(value.label) },
                        modifier = Modifier.testTag("value_filter_${value.name}")
                    )
                }
            }

            selectedValue?.let { activeVal ->
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Değerler Eğitimi: ${activeVal.label}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = activeVal.educationFocus,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Indoor / Outdoor quick filter
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = indoorFilter == null,
                    onClick = { indoorFilter = null },
                    label = { Text("Tümü") }
                )
                FilterChip(
                    selected = indoorFilter == true,
                    onClick = { indoorFilter = true },
                    label = { Text("Evde") }
                )
                FilterChip(
                    selected = indoorFilter == false,
                    onClick = { indoorFilter = false },
                    label = { Text("Dışarıda") }
                )
            }
            Spacer(modifier = Modifier.height(4.dp))

            // 8 Category Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Tüm Kategoriler") }
                    )
                }
                items(ActivityCategory.entries) { category ->
                    FilterChip(
                        selected = selectedCategory == category.label,
                        onClick = {
                            selectedCategory = if (selectedCategory == category.label) null else category.label
                        },
                        label = { Text(category.shortLabel) }
                    )
                }
            }
        }

        if (filteredActivities.isEmpty()) {
            item {
                FriendlyEmptyStateCard(
                    title = "Aramanıza uygun etkinlik bulunamadı",
                    description = "Filtreleri temizleyebilir veya yukarıdaki Yapay Zekâ Asistanı ile yeni bir etkinlik tasarlayabilirsiniz."
                )
            }
        } else {
            items(filteredActivities, key = { it.id }) { activity ->
                ActivityCard(
                    activity = activity,
                    onCardClick = { onOpenActivityDetail(activity) },
                    onAddToCalendarClick = { onAddActivityToCalendar(activity) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
