package com.example.ai

import android.util.Log
import com.example.data.ActivityItemEntity
import com.example.data.FamilyMemberEntity
import com.example.domain.ActivityCategory
import com.example.domain.AgeGroup
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiActivityAssistant"

sealed interface AiGenerationResult {
    data class Success(val activities: List<ActivityItemEntity>) : AiGenerationResult
    data class Error(val message: String) : AiGenerationResult
}

class GeminiActivityAssistant {

    private val activitySchema = Schema.obj(
        properties = mapOf(
            "activities" to Schema.array(
                description = "Aileye uygun, düşük maliyetli ve herkesi kapsayan 1 ile 3 arası etkinlik listesi",
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Etkinliğin sıcak ve anlaşılır Türkçe adı"),
                        "category" to Schema.enumeration(
                            values = ActivityCategory.entries.map { it.label },
                            description = "Etkinlik kategorisi"
                        ),
                        "durationMinutes" to Schema.integer(description = "Dakika cinsinden süre (10 ile 120 arası)"),
                        "targetValue" to Schema.string(description = "Değerler eğitimi kapsamında hedeflenen temel değerler (örn: Empati ve Saygı, Adalet, Dürüstlük, Özdenetim, Sorumluluk, Sabır, Hoşgörü, Yardımlaşma, Sevgi, Şükür)"),
                        "isIndoor" to Schema.boolean(description = "Evde yapılabilirse true, dışarıda yapılırsa false"),
                        "materials" to Schema.string(description = "Evde kolayca bulunabilen düşük maliyetli malzemeler veya Gerekmiyor"),
                        "howToDo" to Schema.string(description = "Yaşayarak öğrenmeye dayalı, adım adım numaralandırılmış kısa ve net uygulama yönergesi"),
                        "communicationBenefit" to Schema.string(description = "Değerler eğitimi kazanımı ve aile içi iletişime katkısı"),
                        "reflectionPrompt" to Schema.string(description = "Etkinlik sonunda hedeflenen değeri içselleştirmek için ailenin birlikte konuşacağı kısa düşünme sorusu")
                    )
                )
            )
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = activitySchema
                temperature = 0.7f
            }
        )
    }

    suspend fun generateFamilyActivities(
        familyName: String,
        members: List<FamilyMemberEntity>,
        durationMinutes: Int,
        desiredValue: String,
        userPrompt: String
    ): AiGenerationResult {
        val memberSummary = if (members.isEmpty()) {
            "Anne, Baba, 10 yaş ve 13 yaş çocuk"
        } else {
            members.joinToString("; ") { member ->
                "${member.roleLabel} (${member.ageGroup}, ilgi alanları: ${member.interestsCsv})"
            }
        }

        val fullPrompt = buildString {
            appendLine("Sen 'Ai-LEM' adlı, Değerler Eğitimi (sevgi, saygı, empati, adalet, dürüstlük, sorumluluk, sabır, hoşgörü, yardımlaşma, özdenetim, şükür ve iş birliği) temelli sıcak bir Türkçe aile iletişim asistanısın.")
            appendLine("Görev: Aşağıdaki aile profiline ve özel isteğe uygun, doğrudan Değerler Eğitimi bağlamında yaşayarak öğrenmeyi destekleyen, uygulanabilir, düşük maliyetli, ailedeki hiçbir bireyi dışlamayan ve rekabet yerine dayanışmayı büyüten 2 farklı aile etkinliği tasarla.")
            appendLine("Aile adı: $familyName")
            appendLine("Aile bireyleri: $memberSummary")
            appendLine("Ayrılabilen ortak süre: $durationMinutes dakika")
            if (desiredValue.isNotBlank()) {
                appendLine("Değerler Eğitimi Odağı: $desiredValue")
            }
            if (userPrompt.isNotBlank()) {
                appendLine("Ailenin özel isteği: $userPrompt")
            }
            appendLine("Değerler Eğitimi İlkeleri:")
            appendLine("- Öğüt veya ders verir tonda değil; oyun, sohbet, üretim ve paylaşım yoluyla değeri yaşatarak öğret.")
            appendLine("- Tamamen doğal, sade ve sıcak Türkçe kullan.")
            appendLine("- Süre, istenen ortak süreye ($durationMinutes dk) uyumlu olsun.")
            appendLine("- Psikolojik tanı, yargı veya aile bireylerini kıyaslama kesinlikle yapma.")
            appendLine("- 'communicationBenefit' alanında etkinliğin değerler eğitimi kazanımını açıkça belirt.")
            appendLine("- Adım adım net uygulama yönergesi (1., 2., 3.) ve değer üzerine derinleştirici bir düşünme sorusu ver.")
        }

        return try {
            val response = withTimeout(60_000L) {
                model.generateContent(fullPrompt)
            }
            val rawJson = response.text
            if (rawJson.isNullOrBlank()) {
                return AiGenerationResult.Error("Yapay zekâ asistanından boş yanıt döndü. Lütfen tekrar deneyin.")
            }

            val parsed = parseStructuredJson(rawJson, members)
            if (parsed.isEmpty()) {
                AiGenerationResult.Error("Öneri oluşturulamadı. Lütfen isteğinizi biraz daha detaylandırıp tekrar deneyin.")
            } else {
                AiGenerationResult.Success(parsed)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini activity generation timed out", e)
            AiGenerationResult.Error(
                "Yapay zekâ yanıtı 60 saniyede tamamlanamadı. İnternet bağlantınızı kontrol edip tekrar deneyebilir veya aşağıdaki çevrimdışı önerileri kullanabilirsiniz."
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini activity generation failed", e)
            AiGenerationResult.Error(
                "Yapay zekâ asistanına şu an ulaşılamıyor (${e.localizedMessage ?: "bağlantı hatası"}). Çevrimdışı örnek etkinliklerle devam edebilirsiniz."
            )
        }
    }

    private fun parseStructuredJson(
        jsonString: String,
        members: List<FamilyMemberEntity>
    ): List<ActivityItemEntity> {
        val root = JSONObject(jsonString)
        val array = root.optJSONArray("activities") ?: return emptyList()
        val agesCsv = if (members.isNotEmpty()) {
            members.map { it.ageGroup }.distinct().joinToString(",")
        } else {
            AgeGroup.entries.joinToString(",") { it.label }
        }

        val result = mutableListOf<ActivityItemEntity>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val title = item.optString("title").trim()
            if (title.isBlank()) continue

            val category = ActivityCategory.fromLabel(item.optString("category")).label
            val duration = item.optInt("durationMinutes", 25).coerceIn(10, 120)
            val targetValue = item.optString("targetValue", "Empati ve Sevgi").trim()
            val isIndoor = item.optBoolean("isIndoor", true)
            val materials = item.optString("materials", "Gerekmiyor").trim()
            val howToDo = item.optString("howToDo").trim()
            val benefit = item.optString("communicationBenefit").trim()
            val reflection = item.optString(
                "reflectionPrompt",
                "Bugün birbirimizi daha iyi anlamak için ne yaptık?"
            ).trim()

            result.add(
                ActivityItemEntity(
                    title = title,
                    category = category,
                    durationMinutes = duration,
                    targetValue = targetValue,
                    isIndoor = isIndoor,
                    materials = materials.ifBlank { "Gerekmiyor" },
                    howToDo = howToDo,
                    communicationBenefit = benefit,
                    ageGroupsCsv = agesCsv,
                    isAiGenerated = true,
                    reflectionPrompt = reflection
                )
            )
        }
        return result
    }
}
