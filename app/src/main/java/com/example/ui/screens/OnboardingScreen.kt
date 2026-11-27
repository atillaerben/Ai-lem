package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FamilyMemberEntity
import com.example.domain.ActivityCategory
import com.example.domain.AgeGroup
import com.example.domain.DefaultInterestOptions
import com.example.domain.FamilyAvatarColors
import com.example.ui.components.MemberAvatar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    onUseSampleFamily: () -> Unit,
    onCreateCustomFamily: (String, List<FamilyMemberEntity>) -> Unit
) {
    var showCreateForm by remember { mutableStateOf(false) }
    var familyName by remember { mutableStateOf("") }

    var memberName by remember { mutableStateOf("") }
    var memberRole by remember { mutableStateOf("Anne") }
    var selectedAgeGroup by remember { mutableStateOf(AgeGroup.AGE_18_PLUS) }
    val selectedInterests = remember { mutableStateListOf("Sohbet ve hikâye", "Kutu oyunları") }
    val selectedCategories = remember { mutableStateListOf(ActivityCategory.SOHBET.label, ActivityCategory.OYUN.label) }
    val addedMembers = remember { mutableStateListOf<FamilyMemberEntity>() }

    val roleOptions = listOf("Anne", "Baba", "Çocuk", "Genç", "Büyükanne/Büyükbaba")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cozy Welcome Hero Banner
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_family_home_banner_1795804836888),
                            contentDescription = "Ailece kaliteli zaman illüstrasyonu",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.05f),
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Ai-LEM",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Boş Zaman Değerlendirme Asistanı",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Birlikte geçirilen zaman, en güzel hatıradır. Ortak boş zamanlarınızı bulun, yaşlara uygun etkinliklerle sevgi ve empati bağlarınızı güçlendirin.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            if (!showCreateForm) {
                // Quick Sample Family Option (Section 12) + Custom Creation Option (Section 2)
                Button(
                    onClick = onUseSampleFamily,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("onboarding_sample_family_button")
                ) {
                    Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Örnek Aile ile Hemen Keşfet (Yılmaz Ailesi)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = { showCreateForm = true },
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("onboarding_create_custom_button")
                ) {
                    Icon(imageVector = Icons.Filled.FamilyRestroom, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Kendi Aile Profilimizi Oluştur",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Örnek Ailede Neler Hazır?",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "• Anne, Baba, 10 yaş ve 13 yaş çocuk profilleri\n• Gerçek ortak boş zaman hesaplaması (19.00-20.00)\n• 24 farklı değer odaklı aile etkinliği ve Gemini AI Asistanı\n• Kişiye özel gizli Duygu Defteri ve Haftalık Rapor",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // Interactive Custom Family Profile Builder (Section 2)
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "1. Aile Adını Belirleyin",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedTextField(
                            value = familyName,
                            onValueChange = { familyName = it },
                            label = { Text("Aile Adı (örn. Güneş Ailesi)") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_family_name_input")
                        )

                        Text(
                            text = "2. Aile Bireyi Ekleyin",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Gizlilik için çocuklarda yalnızca ad veya takma ad yeterlidir.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = memberName,
                            onValueChange = { memberName = it },
                            label = { Text("Ad veya Takma Ad") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_member_name_input")
                        )

                        Text("Rol:", style = MaterialTheme.typography.labelLarge)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            roleOptions.forEach { role ->
                                FilterChip(
                                    selected = memberRole == role,
                                    onClick = { memberRole = role },
                                    label = { Text(role) }
                                )
                            }
                        }

                        Text("Yaş Grubu:", style = MaterialTheme.typography.labelLarge)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AgeGroup.entries.forEach { group ->
                                FilterChip(
                                    selected = selectedAgeGroup == group,
                                    onClick = { selectedAgeGroup = group },
                                    label = { Text(group.label) }
                                )
                            }
                        }

                        Text("İlgi Alanları:", style = MaterialTheme.typography.labelLarge)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DefaultInterestOptions.take(8).forEach { interest ->
                                val isPicked = interest in selectedInterests
                                FilterChip(
                                    selected = isPicked,
                                    onClick = {
                                        if (isPicked) selectedInterests.remove(interest)
                                        else selectedInterests.add(interest)
                                    },
                                    label = { Text(interest) }
                                )
                            }
                        }

                        Text("Sevilen Etkinlik Türleri:", style = MaterialTheme.typography.labelLarge)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ActivityCategory.entries.forEach { cat ->
                                val isPicked = cat.label in selectedCategories
                                FilterChip(
                                    selected = isPicked,
                                    onClick = {
                                        if (isPicked) selectedCategories.remove(cat.label)
                                        else selectedCategories.add(cat.label)
                                    },
                                    label = { Text(cat.shortLabel) }
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                if (memberName.isNotBlank()) {
                                    val color = FamilyAvatarColors[addedMembers.size % FamilyAvatarColors.size]
                                    addedMembers.add(
                                        FamilyMemberEntity(
                                            name = memberName.trim(),
                                            roleLabel = memberRole,
                                            ageGroup = selectedAgeGroup.label,
                                            avatarColorHex = color,
                                            interestsCsv = selectedInterests.joinToString(","),
                                            preferredCategoriesCsv = selectedCategories.joinToString(",")
                                        )
                                    )
                                    memberName = ""
                                }
                            },
                            enabled = memberName.isNotBlank(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_add_member_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bireyi Listeye Ekle")
                        }

                        if (addedMembers.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Eklenen Bireyler (${addedMembers.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            addedMembers.forEachIndexed { idx, m ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        MemberAvatar(name = m.name, colorHex = m.avatarColorHex, size = 34.dp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${m.name} • ${m.roleLabel}",
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                text = m.ageGroup,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { addedMembers.removeAt(idx) }) {
                                            Icon(Icons.Filled.Close, contentDescription = "Kaldır")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showCreateForm = false },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Text("Geri")
                    }
                    Button(
                        onClick = {
                            onCreateCustomFamily(
                                familyName.ifBlank { "Ailemiz" },
                                addedMembers.toList()
                            )
                        },
                        enabled = addedMembers.isNotEmpty(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1.6f)
                            .height(52.dp)
                            .testTag("onboarding_finish_create_button")
                    ) {
                        Text("Ailemizi Oluştur")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
