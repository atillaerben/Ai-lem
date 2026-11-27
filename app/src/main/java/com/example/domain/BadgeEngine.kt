package com.example.domain

import com.example.data.ScheduledActivityEntity

object BadgeEngine {

    const val POINTS_PER_ACTIVITY_BASE = 25
    const val POINTS_PER_15_MIN = 5

    fun calculatePointsForActivity(durationMinutes: Int): Int {
        return POINTS_PER_ACTIVITY_BASE + (durationMinutes / 15) * POINTS_PER_15_MIN
    }

    /**
     * Evaluates all 8 cooperative family badges purely from genuinely completed unique activities.
     * Each scheduled activity can only be marked completed once (enforced by DAO/Repository).
     */
    fun evaluateBadges(completedActivities: List<ScheduledActivityEntity>): List<BadgeStatus> {
        val completed = completedActivities.filter { it.isCompleted && it.pointsAwarded }
        val totalCompleted = completed.size
        val totalMinutes = completed.sumOf { it.durationMinutes }

        val empathyCount = completed.count {
            it.targetValue.contains("Empati", ignoreCase = true)
        }
        val listeningCount = completed.count {
            it.targetValue.contains("Dinleme", ignoreCase = true) ||
                it.category == ActivityCategory.SOHBET.label
        }
        val solidarityCount = completed.count {
            it.targetValue.contains("Yardımlaşma", ignoreCase = true) ||
                it.category == ActivityCategory.YARDIMLASMA.label
        }
        val natureCount = completed.count {
            it.category == ActivityCategory.DOGA.label
        }
        val creationCount = completed.count {
            it.category == ActivityCategory.KITAP_SANAT.label ||
                it.category == ActivityCategory.MUTFAK.label ||
                it.targetValue.contains("İş Birliği", ignoreCase = true) ||
                it.activityTitle.contains("Üret", ignoreCase = true)
        }
        val sharingCount = completed.count {
            it.targetValue.contains("Paylaş", ignoreCase = true) ||
                it.targetValue.contains("Şükür", ignoreCase = true) ||
                it.category == ActivityCategory.SOHBET.label
        }

        return listOf(
            BadgeStatus(
                id = "ilk_adim",
                title = "İlk Adım",
                description = "İlk aile etkinliğini birlikte tamamlama",
                isUnlocked = totalCompleted >= 1,
                currentProgress = totalCompleted.coerceAtMost(1),
                targetProgress = 1,
                accentHex = 0xFFD96846
            ),
            BadgeStatus(
                id = "birlikte_60_dk",
                title = "Birlikte 60 Dakika",
                description = "Toplam en az bir saatlik ortak etkinlik gerçekleştirme",
                isUnlocked = totalMinutes >= 60,
                currentProgress = totalMinutes.coerceAtMost(60),
                targetProgress = 60,
                accentHex = 0xFFD4912A
            ),
            BadgeStatus(
                id = "empati_elcisi",
                title = "Empati Elçisi",
                description = "Empati temalı üç aile etkinliği tamamlama",
                isUnlocked = empathyCount >= 3,
                currentProgress = empathyCount.coerceAtMost(3),
                targetProgress = 3,
                accentHex = 0xFFD96B84
            ),
            BadgeStatus(
                id = "dinleyen_kulaklar",
                title = "Dinleyen Kulaklar",
                description = "Birbirini dinleme ve sohbet etkinliklerine katılma",
                isUnlocked = listeningCount >= 2,
                currentProgress = listeningCount.coerceAtMost(2),
                targetProgress = 2,
                accentHex = 0xFF7C6BA8
            ),
            BadgeStatus(
                id = "dayanisma_takimi",
                title = "Dayanışma Takımı",
                description = "Yardımlaşma ve sosyal sorumluluk etkinliği tamamlama",
                isUnlocked = solidarityCount >= 1,
                currentProgress = solidarityCount.coerceAtMost(1),
                targetProgress = 1,
                accentHex = 0xFF4A8B7C
            ),
            BadgeStatus(
                id = "aile_kasifleri",
                title = "Aile Kaşifleri",
                description = "Doğa ve keşif etkinliğini birlikte tamamlama",
                isUnlocked = natureCount >= 1,
                currentProgress = natureCount.coerceAtMost(1),
                targetProgress = 1,
                accentHex = 0xFF5A8EC4
            ),
            BadgeStatus(
                id = "birlikte_uretiyoruz",
                title = "Birlikte Üretiyoruz",
                description = "Üretim, sanat veya mutfak odaklı etkinlik gerçekleştirme",
                isUnlocked = creationCount >= 1,
                currentProgress = creationCount.coerceAtMost(1),
                targetProgress = 1,
                accentHex = 0xFFE07A5F
            ),
            BadgeStatus(
                id = "paylasim_cemberi",
                title = "Paylaşım Çemberi",
                description = "Duygu ve düşünce paylaşımı etkinliği tamamlama",
                isUnlocked = sharingCount >= 1,
                currentProgress = sharingCount.coerceAtMost(1),
                targetProgress = 1,
                accentHex = 0xFF6B9080
            )
        )
    }

    fun calculateWeeklyReport(
        completedActivities: List<ScheduledActivityEntity>
    ): WeeklyReportData {
        val completed = completedActivities.filter { it.isCompleted && it.pointsAwarded }
        val badges = evaluateBadges(completed)

        val categoryCounts = mutableMapOf<ActivityCategory, Int>()
        val valueCounts = mutableMapOf<String, Int>()
        val dailyMinutes = DayOfWeekTr.entries.associateWith { 0 }.toMutableMap()

        for (item in completed) {
            val category = ActivityCategory.fromLabel(item.category)
            categoryCounts[category] = (categoryCounts[category] ?: 0) + 1

            item.targetValue.split(",", " ve ")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .forEach { valueName ->
                    val normalized = valueName.replaceFirstChar { it.uppercase() }
                    valueCounts[normalized] = (valueCounts[normalized] ?: 0) + 1
                }

            val day = DayOfWeekTr.fromIndex(item.dayOfWeek)
            dailyMinutes[day] = (dailyMinutes[day] ?: 0) + item.durationMinutes
        }

        val totalPoints = completed.sumOf { calculatePointsForActivity(it.durationMinutes) }

        return WeeklyReportData(
            completedCount = completed.size,
            totalMinutesTogether = completed.sumOf { it.durationMinutes },
            totalFamilyPoints = totalPoints,
            categoryCounts = categoryCounts,
            valueCounts = valueCounts,
            dailyMinutes = dailyMinutes,
            unlockedBadgesCount = badges.count { it.isUnlocked },
            totalBadgesCount = badges.size
        )
    }
}
