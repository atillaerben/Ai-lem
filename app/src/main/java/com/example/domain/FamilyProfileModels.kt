package com.example.domain

import com.example.data.FamilyEntity
import com.example.data.FamilyMemberEntity

enum class FamilyRole(val label: String) {
    ANNE("Anne"),
    BABA("Baba"),
    COCUK("Çocuk"),
    GENC("Genç"),
    BUYUKANNE_BABA("Büyükanne / Büyükbaba"),
    DIGER("Aile Bireyi");

    companion object {
        fun fromLabel(label: String): FamilyRole {
            return entries.firstOrNull {
                it.label.equals(label, ignoreCase = true) ||
                    label.startsWith(it.label, ignoreCase = true)
            } ?: DIGER
        }
    }
}

data class FamilyMemberProfile(
    val id: Long = 0L,
    val name: String,
    val roleLabel: String,
    val ageGroup: AgeGroup,
    val avatarColorHex: String,
    val interests: List<String>,
    val preferredCategories: List<ActivityCategory>
) {
    fun toEntity(): FamilyMemberEntity = FamilyMemberEntity(
        id = id,
        name = name.trim(),
        roleLabel = roleLabel.trim().ifBlank { FamilyRole.DIGER.label },
        ageGroup = ageGroup.label,
        avatarColorHex = avatarColorHex,
        interestsCsv = interests.map { it.trim() }.filter { it.isNotBlank() }.distinct().joinToString(","),
        preferredCategoriesCsv = preferredCategories.distinct().joinToString(",") { it.label }
    )
}

data class FamilyProfile(
    val id: Long = 1L,
    val familyName: String,
    val members: List<FamilyMemberProfile>,
    val isConfigured: Boolean = false
) {
    /**
     * Interests shared by 2 or more family members (useful for smart activity recommendations).
     */
    fun sharedInterests(): List<String> {
        if (members.size < 2) return members.flatMap { it.interests }.distinct()
        return members
            .flatMap { it.interests.distinct() }
            .groupingBy { it }
            .eachCount()
            .filter { it.value >= 2 }
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
    }

    /**
     * All unique age groups represented in the family.
     */
    fun representedAgeGroups(): List<AgeGroup> =
        members.map { it.ageGroup }.distinct().sortedBy { it.ordinal }
}

fun FamilyMemberEntity.toProfile(): FamilyMemberProfile = FamilyMemberProfile(
    id = id,
    name = name,
    roleLabel = roleLabel,
    ageGroup = AgeGroup.fromLabel(ageGroup),
    avatarColorHex = avatarColorHex,
    interests = interestsCsv
        .split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct(),
    preferredCategories = preferredCategoriesCsv
        .split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .map { ActivityCategory.fromLabel(it) }
        .distinct()
)

fun buildFamilyProfile(
    family: FamilyEntity?,
    members: List<FamilyMemberEntity>
): FamilyProfile = FamilyProfile(
    id = family?.id ?: 1L,
    familyName = family?.name?.ifBlank { "Ailemiz" } ?: "Ailemiz",
    members = members.map { it.toProfile() },
    isConfigured = family?.isOnboardingComplete == true
)
