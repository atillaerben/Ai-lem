package com.example.domain

enum class AgeGroup(val label: String) {
    AGE_6_9("6-9 yaş"),
    AGE_10_13("10-13 yaş"),
    AGE_14_17("14-17 yaş"),
    AGE_18_PLUS("18 ve üzeri");

    companion object {
        fun fromLabel(label: String): AgeGroup =
            entries.firstOrNull { it.label == label || it.name == label } ?: AGE_18_PLUS
    }
}

enum class ActivityCategory(val label: String, val shortLabel: String) {
    OYUN("Oyun ve eğlence", "Oyun"),
    KITAP_SANAT("Kitap ve sanat", "Sanat"),
    SPOR("Spor ve hareket", "Spor"),
    DOGA("Doğa ve keşif", "Doğa"),
    SOHBET("Sohbet ve paylaşım", "Sohbet"),
    MUTFAK("Mutfak etkinlikleri", "Mutfak"),
    BILIM("Bilim ve zekâ oyunları", "Bilim"),
    YARDIMLASMA("Yardımlaşma ve sosyal sorumluluk", "Yardımlaşma");

    companion object {
        fun fromLabel(label: String): ActivityCategory =
            entries.firstOrNull {
                it.label.equals(label, ignoreCase = true) ||
                    it.shortLabel.equals(label, ignoreCase = true) ||
                    it.name.equals(label, ignoreCase = true)
            } ?: SOHBET
    }
}

enum class FamilyValue(val label: String, val educationFocus: String) {
    EMPATI("Empati", "Başkasının duygusunu ve bakış açısını yargılamadan anlayabilme"),
    SEVGI("Sevgi", "Koşulsuz şefkat, bağlılık ve birbirine değer verme"),
    SAYGI("Saygı", "Farklı yaş, fikir ve sınırlara nezaketle yaklaşma"),
    YARDIMLASMA("Yardımlaşma", "İhtiyaç duyulduğunda gönüllü destek olma ve dayanışma"),
    SORUMLULUK("Sorumluluk", "Üstlendiği görevi severek ve zamanında yerine getirme"),
    SABIR("Sabır", "Zorluklarda sakin kalabilme ve sırasını bekleyebilme"),
    HOSGORU("Hoşgörü", "Hataları ve farklılıkları anlayışla karşılayabilme"),
    ADALET("Adalet", "Aile içinde hakkaniyetli, dengeli ve eşit davranma"),
    DURUSTLUK("Dürüstlük", "Açık sözlü, güvenilir ve tutarlı iletişim kurma"),
    OZDENETIM("Özdenetim", "Duygu ve tepkilerini fark edip sakince yönetebilme"),
    SUKUR("Şükür ve Paylaşma", "Sahip olduklarının kıymetini bilme ve paylaşma kültürü"),
    IS_BIRLIGI("İş Birliği", "Ortak bir amaç için birlikte plan yapma ve üretme"),
    DINLEME("Birbirini Dinleme", "Söz kesmeden, göz temasıyla ve ilgiyle dinleme");

    companion object {
        fun fromLabel(label: String): FamilyValue =
            entries.firstOrNull {
                it.label.equals(label, ignoreCase = true) ||
                    label.contains(it.label, ignoreCase = true)
            } ?: SEVGI
    }
}

enum class DayOfWeekTr(val index: Int, val label: String, val shortLabel: String) {
    PAZARTESI(0, "Pazartesi", "Pzt"),
    SALI(1, "Salı", "Sal"),
    CARSAMBA(2, "Çarşamba", "Çar"),
    PERSEMBE(3, "Perşembe", "Per"),
    CUMA(4, "Cuma", "Cum"),
    CUMARTESI(5, "Cumartesi", "Cmt"),
    PAZAR(6, "Pazar", "Paz");

    companion object {
        fun fromIndex(index: Int): DayOfWeekTr =
            entries.firstOrNull { it.index == index } ?: PAZARTESI
    }
}

enum class MoodType(val emoji: String, val label: String) {
    MUTLU("😊", "Mutlu"),
    UZGUN("😔", "Üzgün"),
    OFKELI("😡", "Öfkeli"),
    ENDISELI("😟", "Endişeli"),
    HUZURLU("😌", "Huzurlu"),
    SEVGI_DOLU("🥰", "Sevgi dolu");

    companion object {
        fun fromName(name: String): MoodType =
            entries.firstOrNull { it.name == name || it.label == name } ?: MUTLU
    }
}

data class TimeInterval(
    val startMinute: Int,
    val endMinute: Int
) {
    val durationMinutes: Int get() = (endMinute - startMinute).coerceAtLeast(0)

    fun formatRange(): String = "${formatMinute(startMinute)} - ${formatMinute(endMinute)}"

    companion object {
        fun formatMinute(totalMinutes: Int): String {
            val safe = totalMinutes.coerceIn(0, 24 * 60)
            val h = safe / 60
            val m = safe % 60
            return "%02d.%02d".format(h, m)
        }
    }
}

data class AlternativeTimeSuggestion(
    val dayOfWeek: DayOfWeekTr,
    val interval: TimeInterval,
    val availableMemberNames: List<String>,
    val missingMemberNames: List<String>,
    val suggestionNote: String
)

data class DayCommonTimeSummary(
    val dayOfWeek: DayOfWeekTr,
    val commonIntervals: List<TimeInterval>,
    val alternativeSuggestions: List<AlternativeTimeSuggestion>
) {
    val totalCommonMinutes: Int get() = commonIntervals.sumOf { it.durationMinutes }
    val hasCommonTime: Boolean get() = commonIntervals.isNotEmpty()
}

data class BadgeStatus(
    val id: String,
    val title: String,
    val description: String,
    val isUnlocked: Boolean,
    val currentProgress: Int,
    val targetProgress: Int,
    val accentHex: Long
)

data class WeeklyReportData(
    val completedCount: Int,
    val totalMinutesTogether: Int,
    val totalFamilyPoints: Int,
    val categoryCounts: Map<ActivityCategory, Int>,
    val valueCounts: Map<String, Int>,
    val dailyMinutes: Map<DayOfWeekTr, Int>,
    val unlockedBadgesCount: Int,
    val totalBadgesCount: Int
)

val DefaultInterestOptions = listOf(
    "Kutu oyunları",
    "Kitap okuma",
    "Resim ve el işi",
    "Doğa yürüyüşü",
    "Müzik",
    "Yemek ve pasta yapma",
    "Bilim deneyleri",
    "Bulmaca ve satranç",
    "Sohbet ve hikâye",
    "Spor ve bisiklet",
    "Bahçe ve bitki",
    "Gönüllülük"
)

val FamilyAvatarColors = listOf(
    "#D96846", // Terracotta
    "#4A8B7C", // Sage
    "#D4912A", // Honey
    "#7C6BA8", // Lavender
    "#5A8EC4", // Sky
    "#D96B84"  // Soft Rose
)
