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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FamilyMemberEntity
import com.example.data.JournalEntryEntity
import com.example.domain.MoodType
import com.example.ui.AilemUiState
import com.example.ui.components.ActiveMemberSwitcherRow
import com.example.ui.components.FriendlyEmptyStateCard
import com.example.ui.components.ValuePill
import com.example.ui.theme.LavenderAccent
import com.example.ui.theme.LavenderContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun JournalScreen(
    uiState: AilemUiState,
    preselectedMood: MoodType?,
    onClearPreselectedMood: () -> Unit,
    onSelectMember: (Long) -> Unit,
    onSaveEntry: (JournalEntryEntity) -> Unit,
    onDeleteEntry: (JournalEntryEntity) -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0 = Özel Defterim, 1 = Aile Paylaşım Alanı
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<JournalEntryEntity?>(null) }
    var initialMoodForNew by remember { mutableStateOf(MoodType.MUTLU) }

    LaunchedEffect(preselectedMood) {
        if (preselectedMood != null) {
            editingEntry = null
            initialMoodForNew = preselectedMood
            showEditorSheet = true
            onClearPreselectedMood()
        }
    }

    val activeMember = uiState.activeMember

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Warm Journal Header Illustration
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_family_journal_header_1795804836626),
                        contentDescription = "Duygu ve düşünce defteri illüstrasyonu",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF2E241F).copy(alpha = 0.15f),
                                        Color(0xFF2E241F).copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Duygu ve Düşünce Defteri",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = "${activeMember?.name ?: "Üye"} için güvenli yazma alanı",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        Button(
                            onClick = {
                                editingEntry = null
                                initialMoodForNew = MoodType.MUTLU
                                showEditorSheet = true
                            },
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("journal_new_entry_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Yeni Kayıt", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Member Switcher to verify strict per-member privacy isolation
        item {
            ActiveMemberSwitcherRow(
                members = uiState.members,
                activeMemberId = uiState.activeMemberId,
                onSelectMember = onSelectMember,
                label = "Kimin Defteri Açık?"
            )
        }

        // Strict Privacy & Non-Diagnostic Reassurance Note
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = LavenderContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Gizlilik güvencesi",
                        tint = LavenderAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Özel kayıtlar yalnızca seçili bireyin kendi defterinde görünür; diğer aile üyelerine kesinlikle gösterilmez. Psikolojik tanı veya kişilik analizi yapılmaz.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF392F57)
                    )
                }
            }
        }

        // Private vs Family Shared Tab Switcher
        item {
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Özel Defterim (${uiState.activeMemberJournal.size})") },
                    modifier = Modifier.testTag("journal_tab_private")
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Aile Paylaşımları (${uiState.sharedFamilyJournal.size})") },
                    modifier = Modifier.testTag("journal_tab_shared")
                )
            }
        }

        val entriesToDisplay = if (selectedTabIndex == 0) {
            uiState.activeMemberJournal
        } else {
            uiState.sharedFamilyJournal
        }

        if (entriesToDisplay.isEmpty()) {
            item {
                FriendlyEmptyStateCard(
                    icon = if (selectedTabIndex == 0) Icons.Filled.Lock else Icons.Filled.Favorite,
                    title = if (selectedTabIndex == 0) {
                        "${activeMember?.name ?: "Senin"} özel defterinde henüz kayıt yok"
                    } else {
                        "Henüz aileyle paylaşılan bir kayıt yok"
                    },
                    description = if (selectedTabIndex == 0) {
                        "'Yeni Kayıt' düğmesine dokunarak bugünkü duygularını yalnızca kendine özel veya ailenle paylaşarak yazabilirsin."
                    } else {
                        "Bir kayıt oluştururken 'Ailemle paylaş' seçeneğini açtığında o yazı burada görünür."
                    }
                )
            }
        } else {
            items(entriesToDisplay, key = { it.id }) { entry ->
                val isOwner = entry.memberId == activeMember?.id
                JournalEntryCard(
                    entry = entry,
                    canEditOrDelete = isOwner,
                    onEdit = {
                        editingEntry = entry
                        showEditorSheet = true
                    },
                    onDelete = { onDeleteEntry(entry) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showEditorSheet && activeMember != null) {
        JournalEditorBottomSheet(
            member = activeMember,
            existingEntry = editingEntry,
            initialMood = initialMoodForNew,
            onDismiss = { showEditorSheet = false },
            onSave = { savedEntry ->
                onSaveEntry(savedEntry)
                showEditorSheet = false
            }
        )
    }
}

@Composable
private fun JournalEntryCard(
    entry: JournalEntryEntity,
    canEditOrDelete: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val mood = MoodType.fromName(entry.mood)
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy • HH:mm", Locale("tr", "TR")) }
    val dateLabel = dateFormatter.format(Date(entry.createdAt))

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (entry.isSharedWithFamily) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
            } else {
                LavenderAccent.copy(alpha = 0.35f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("journal_entry_${entry.id}")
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = mood.emoji, fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${entry.memberName} • ${mood.label}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                ValuePill(
                    text = if (entry.isSharedWithFamily) "Aileyle Paylaşıldı" else "Özel",
                    containerColor = if (entry.isSharedWithFamily) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        LavenderContainer
                    },
                    contentColor = if (entry.isSharedWithFamily) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        LavenderAccent
                    }
                )
            }

            JournalQARow("Bugün nasıl hissediyorum?", entry.feelingToday)
            JournalQARow("Beni en çok ne mutlu etti?", entry.happyMoment)
            JournalQARow("Beni üzen bir şey oldu mu?", entry.sadMoment)
            JournalQARow("Ailemle paylaşmak istediğim düşünce", entry.familyThought)
            JournalQARow("Ailemden biri için ne yaptım?", entry.kindActForFamily)
            JournalQARow("Yarın ailemle ne yapmak isterim?", entry.tomorrowWish)
            JournalQARow("Notum", entry.freeNote)

            if (canEditOrDelete) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_journal_${entry.id}")) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Kaydı düzenle",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_journal_${entry.id}")) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Kaydı sil",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalQARow(question: String, answer: String) {
    if (answer.isBlank()) return
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = question,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = answer,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JournalEditorBottomSheet(
    member: FamilyMemberEntity,
    existingEntry: JournalEntryEntity?,
    initialMood: MoodType,
    onDismiss: () -> Unit,
    onSave: (JournalEntryEntity) -> Unit
) {
    var selectedMood by remember {
        mutableStateOf(
            if (existingEntry != null) MoodType.fromName(existingEntry.mood) else initialMood
        )
    }
    var feelingToday by remember { mutableStateOf(existingEntry?.feelingToday.orEmpty()) }
    var happyMoment by remember { mutableStateOf(existingEntry?.happyMoment.orEmpty()) }
    var sadMoment by remember { mutableStateOf(existingEntry?.sadMoment.orEmpty()) }
    var familyThought by remember { mutableStateOf(existingEntry?.familyThought.orEmpty()) }
    var kindAct by remember { mutableStateOf(existingEntry?.kindActForFamily.orEmpty()) }
    var tomorrowWish by remember { mutableStateOf(existingEntry?.tomorrowWish.orEmpty()) }
    var freeNote by remember { mutableStateOf(existingEntry?.freeNote.orEmpty()) }
    var isShared by remember { mutableStateOf(existingEntry?.isSharedWithFamily ?: false) }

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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (existingEntry == null) "${member.name} • Yeni Defter Kaydı" else "Kaydı Düzenle",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Text("Duygu Durumunu Seç:", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MoodType.entries.forEach { mood ->
                    val isSelected = selectedMood == mood
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedMood = mood }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = mood.emoji, fontSize = 24.sp)
                            Text(
                                text = mood.label.split(" ").first(),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = feelingToday,
                onValueChange = { feelingToday = it },
                label = { Text("Bugün kendimi nasıl hissediyorum?") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("journal_feeling_input")
            )
            OutlinedTextField(
                value = happyMoment,
                onValueChange = { happyMoment = it },
                label = { Text("Bugün beni en çok ne mutlu etti?") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = sadMoment,
                onValueChange = { sadMoment = it },
                label = { Text("Bugün beni üzen bir şey oldu mu?") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = familyThought,
                onValueChange = { familyThought = it },
                label = { Text("Ailemle ilgili paylaşmak istediğim bir düşüncem var mı?") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = kindAct,
                onValueChange = { kindAct = it },
                label = { Text("Bugün ailemden biri için ne yaptım?") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tomorrowWish,
                onValueChange = { tomorrowWish = it },
                label = { Text("Yarın ailemle ne yapmak isterim?") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = freeNote,
                onValueChange = { freeNote = it },
                label = { Text("Serbest yazılı notum") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Strict Privacy Toggle
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isShared) MaterialTheme.colorScheme.secondaryContainer else LavenderContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isShared) Icons.Filled.Public else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (isShared) MaterialTheme.colorScheme.secondary else LavenderAccent
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isShared) "Aile Paylaşım Alanı'nda Paylaş" else "Yalnızca Bana Özel (Gizli)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (isShared) "Tüm aile bireyleri bu kaydı okuyabilir."
                                else "Diğer aile bireyleri bu kaydı kesinlikle göremez.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = isShared,
                        onCheckedChange = { isShared = it },
                        modifier = Modifier.testTag("journal_share_switch")
                    )
                }
            }

            Button(
                onClick = {
                    val now = System.currentTimeMillis()
                    onSave(
                        JournalEntryEntity(
                            id = existingEntry?.id ?: 0L,
                            memberId = member.id,
                            memberName = member.name,
                            mood = selectedMood.name,
                            feelingToday = feelingToday.trim(),
                            happyMoment = happyMoment.trim(),
                            sadMoment = sadMoment.trim(),
                            familyThought = familyThought.trim(),
                            kindActForFamily = kindAct.trim(),
                            tomorrowWish = tomorrowWish.trim(),
                            freeNote = freeNote.trim(),
                            isSharedWithFamily = isShared,
                            createdAt = existingEntry?.createdAt ?: now,
                            updatedAt = now
                        )
                    )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("journal_save_button")
            ) {
                Text(if (existingEntry == null) "Deftere Kaydet" else "Değişiklikleri Kaydet")
            }
        }
    }
}
