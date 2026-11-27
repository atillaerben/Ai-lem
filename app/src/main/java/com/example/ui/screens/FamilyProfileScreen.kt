package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Interests
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.domain.ActivityCategory
import com.example.domain.AgeGroup
import com.example.domain.DefaultInterestOptions
import com.example.domain.FamilyAvatarColors
import com.example.domain.FamilyMemberProfile
import com.example.domain.FamilyProfile
import com.example.domain.FamilyRole
import com.example.ui.components.FriendlyEmptyStateCard
import com.example.ui.components.MemberAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.components.ValuePill
import com.example.ui.components.parseHexColor

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FamilyProfileScreen(
    familyProfile: FamilyProfile,
    onNavigateBack: () -> Unit,
    onSaveFamilyName: (String) -> Unit,
    onSaveMemberProfile: (FamilyMemberProfile) -> Unit,
    onDeleteMemberProfile: (FamilyMemberProfile) -> Unit
) {
    var familyNameInput by remember(familyProfile.familyName) {
        mutableStateOf(familyProfile.familyName)
    }
    var showMemberSheet by remember { mutableStateOf(false) }
    var editingMember by remember { mutableStateOf<FamilyMemberProfile?>(null) }

    val handleBack = {
        val trimmed = familyNameInput.trim()
        if (trimmed.isNotBlank() && trimmed != familyProfile.familyName) {
            onSaveFamilyName(trimmed)
        }
        onNavigateBack()
    }

    BackHandler(onBack = handleBack)

    val sharedInterests = remember(familyProfile) { familyProfile.sharedInterests() }
    val representedAges = remember(familyProfile) { familyProfile.representedAgeGroups() }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Aile Profili Yapılandırma",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${familyProfile.members.size} aile bireyi • ${representedAges.size} yaş grubu",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = handleBack,
                        modifier = Modifier.testTag("family_profile_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Geri dön"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingMember = null
                    showMemberSheet = true
                },
                icon = { Icon(Icons.Filled.PersonAdd, contentDescription = null) },
                text = { Text("Birey Ekle") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("family_profile_add_member_fab")
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Family Name & Overview Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.FamilyRestroom,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Aile Kimliği",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = familyNameInput,
                                onValueChange = { familyNameInput = it },
                                label = { Text("Aile Adı") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("family_profile_name_input")
                            )
                            Button(
                                onClick = { onSaveFamilyName(familyNameInput.trim()) },
                                enabled = familyNameInput.isNotBlank() && familyNameInput.trim() != familyProfile.familyName,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                                modifier = Modifier.testTag("family_profile_save_name_button")
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Kaydet")
                            }
                        }

                        if (representedAges.isNotEmpty()) {
                            Text(
                                text = "Ailedeki Yaş Grupları:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                representedAges.forEach { group ->
                                    ValuePill(
                                        text = group.label,
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        if (sharedInterests.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Interests,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Ortak İlgi Alanlarımız:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                sharedInterests.forEach { interest ->
                                    ValuePill(
                                        text = interest,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Members Section
            item {
                SectionHeader(
                    title = "Aile Bireyleri (${familyProfile.members.size})",
                    subtitle = "Her bireyin yaş grubu, ilgi alanları ve sevdiği etkinlik türleri"
                )
            }

            if (familyProfile.members.isEmpty()) {
                item {
                    FriendlyEmptyStateCard(
                        icon = Icons.Filled.PersonAdd,
                        title = "Henüz aile bireyi eklenmedi",
                        description = "Sağ alttaki 'Birey Ekle' düğmesiyle aile üyelerinizi tanımlayın."
                    )
                }
            } else {
                items(familyProfile.members, key = { it.id }) { member ->
                    FamilyMemberProfileCard(
                        member = member,
                        canDelete = familyProfile.members.size > 1,
                        onEdit = {
                            editingMember = member
                            showMemberSheet = true
                        },
                        onDelete = { onDeleteMemberProfile(member) }
                    )
                }

                item {
                    OutlinedButton(
                        onClick = {
                            editingMember = null
                            showMemberSheet = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("family_profile_inline_add_member_button")
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Yeni Aile Bireyi Ekle")
                    }
                }
            }
        }
    }

    if (showMemberSheet) {
        FamilyMemberProfileSheet(
            existing = editingMember,
            defaultColorHex = FamilyAvatarColors[familyProfile.members.size % FamilyAvatarColors.size],
            onDismiss = { showMemberSheet = false },
            onSave = { savedProfile ->
                onSaveMemberProfile(savedProfile)
                showMemberSheet = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FamilyMemberProfileCard(
    member: FamilyMemberProfile,
    canDelete: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val accentColor = parseHexColor(member.avatarColorHex)

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("family_profile_member_card_${member.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MemberAvatar(
                    name = member.name,
                    colorHex = member.avatarColorHex,
                    size = 48.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = member.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        ValuePill(
                            text = member.roleLabel,
                            containerColor = accentColor.copy(alpha = 0.14f),
                            contentColor = accentColor
                        )
                        ValuePill(
                            text = member.ageGroup.label,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("family_profile_edit_member_${member.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "${member.name} profilini düzenle",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                if (canDelete) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("family_profile_delete_member_${member.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "${member.name} profilini sil",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (member.interests.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "İlgi Alanları",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        member.interests.forEach { interest ->
                            ValuePill(
                                text = interest,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (member.preferredCategories.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Sevilen Etkinlik Türleri",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        member.preferredCategories.forEach { category ->
                            ValuePill(
                                text = category.shortLabel,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FamilyMemberProfileSheet(
    existing: FamilyMemberProfile?,
    defaultColorHex: String,
    onDismiss: () -> Unit,
    onSave: (FamilyMemberProfile) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var selectedRole by remember {
        mutableStateOf(
            if (existing != null) FamilyRole.fromLabel(existing.roleLabel) else FamilyRole.COCUK
        )
    }
    var customRoleLabel by remember {
        mutableStateOf(existing?.roleLabel ?: FamilyRole.COCUK.label)
    }
    var selectedAgeGroup by remember {
        mutableStateOf(existing?.ageGroup ?: AgeGroup.AGE_10_13)
    }
    var selectedColorHex by remember {
        mutableStateOf(existing?.avatarColorHex ?: defaultColorHex)
    }
    val selectedInterests = remember {
        mutableStateListOf<String>().apply {
            if (existing != null) {
                addAll(existing.interests)
            } else {
                add("Kutu oyunları")
                add("Sohbet ve hikâye")
            }
        }
    }
    var customInterestInput by remember { mutableStateOf("") }

    val selectedCategories = remember {
        mutableStateListOf<ActivityCategory>().apply {
            if (existing != null) {
                addAll(existing.preferredCategories)
            } else {
                add(ActivityCategory.OYUN)
                add(ActivityCategory.SOHBET)
            }
        }
    }

    val coreQuickInterests = listOf("Oyun", "Spor", "Sanat", "Kitap", "Doğa", "Müzik", "Mutfak", "Bilim")
    val allInterestOptions = remember(selectedInterests.size) {
        (coreQuickInterests + DefaultInterestOptions + selectedInterests).distinct()
    }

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
                text = if (existing == null) "Yeni Aile Bireyi Tanımla" else "${existing.name} Profilini Düzenle",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Çocuk gizliliği için yalnızca ad veya takma ad girmeniz yeterlidir.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Ad veya Takma Ad *") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("member_sheet_name_input")
            )

            // Avatar Color Selection
            Text("Profil Rengi:", style = MaterialTheme.typography.labelLarge)
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FamilyAvatarColors.forEach { hex ->
                    val color = parseHexColor(hex)
                    val isPicked = selectedColorHex.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isPicked) 3.dp else 0.dp,
                                color = if (isPicked) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { selectedColorHex = hex },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isPicked) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Seçili renk",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Role Selection
            Text("Ailedeki Rolü:", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FamilyRole.entries.forEach { role ->
                    FilterChip(
                        selected = selectedRole == role,
                        onClick = {
                            selectedRole = role
                            customRoleLabel = role.label
                            if (role == FamilyRole.ANNE || role == FamilyRole.BABA || role == FamilyRole.BUYUKANNE_BABA) {
                                selectedAgeGroup = AgeGroup.AGE_18_PLUS
                            }
                        },
                        label = { Text(role.label) }
                    )
                }
            }

            // Age Group Selection
            Text("Yaş Grubu:", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AgeGroup.entries.forEach { group ->
                    FilterChip(
                        selected = selectedAgeGroup == group,
                        onClick = { selectedAgeGroup = group },
                        label = { Text(group.label) },
                        modifier = Modifier.testTag("member_sheet_age_${group.name}")
                    )
                }
            }

            // Interests + Custom Interest Input
            Text("İlgi Alanları:", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                allInterestOptions.forEach { interest ->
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customInterestInput,
                    onValueChange = { customInterestInput = it },
                    label = { Text("Özel ilgi alanı ekle (örn. Origami)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("member_sheet_custom_interest_input")
                )
                OutlinedButton(
                    onClick = {
                        val trimmed = customInterestInput.trim()
                        if (trimmed.isNotBlank() && trimmed !in selectedInterests) {
                            selectedInterests.add(trimmed)
                            customInterestInput = ""
                        }
                    },
                    enabled = customInterestInput.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("member_sheet_add_interest_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "İlgi alanı ekle")
                }
            }

            // Preferred Activity Categories
            Text("Sevilen Etkinlik Türleri:", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ActivityCategory.entries.forEach { category ->
                    val isPicked = category in selectedCategories
                    FilterChip(
                        selected = isPicked,
                        onClick = {
                            if (isPicked) selectedCategories.remove(category)
                            else selectedCategories.add(category)
                        },
                        label = { Text(category.shortLabel) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            FamilyMemberProfile(
                                id = existing?.id ?: 0L,
                                name = name.trim(),
                                roleLabel = customRoleLabel.ifBlank { selectedRole.label },
                                ageGroup = selectedAgeGroup,
                                avatarColorHex = selectedColorHex,
                                interests = selectedInterests.toList(),
                                preferredCategories = selectedCategories.toList()
                            )
                        )
                    }
                },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("member_sheet_save_button")
            ) {
                Text(if (existing == null) "Aile Bireyini Kaydet" else "Profili Güncelle")
            }
        }
    }
}
