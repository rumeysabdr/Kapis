/*
package com.rumeysa.kapis.domain.usecase.plan

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.rumeysa.kapis.data.model.EventStatus
import com.rumeysa.kapis.data.model.VenueRecommendation
import com.rumeysa.kapis.domain.repository.ChatMessage
import com.rumeysa.kapis.domain.repository.EventRepository
import com.rumeysa.kapis.domain.repository.GeminiRepository
import javax.inject.Inject

data class GeminiVenueItem(
    @SerializedName("mekan_adi") val venueName: String = "",
    @SerializedName("uygunluk_skoru") val compatibilityScore: Int = 0,
    @SerializedName("gerekce") val reasoning: String = ""
)

class GenerateRecommendationUseCase @Inject constructor(
    private val eventRepository: EventRepository,
    private val geminiRepository: GeminiRepository,
    private val calculateCommonAvailabilityUseCase: CalculateCommonAvailabilityUseCase
) {
    suspend operator fun invoke(eventId: String): Result<List<VenueRecommendation>> {

        eventRepository.updateEventStatus(eventId, EventStatus.PROCESSING.name)

        val responsesResult = eventRepository.getPreferenceResponses(eventId)
        val responses = responsesResult.getOrElse {
            eventRepository.updateEventStatus(eventId, EventStatus.WAITING.name)
            return Result.failure(it)
        }

        if (responses.isEmpty()) {
            eventRepository.updateEventStatus(eventId, EventStatus.WAITING.name)
            return Result.failure(Exception("Henüz hiç yanıt yok."))
        }

        val allPreferencesText = responses.joinToString("\n") { "- ${it.aiSummary}" }

        val commonSlotResult = calculateCommonAvailabilityUseCase(eventId)
        val commonSlot = commonSlotResult.getOrNull()

        val timeSlotText = when (commonSlot?.timeSlot) {
            "MORNING" -> "Sabah"
            "AFTERNOON" -> "Öğle"
            "EVENING" -> "Akşam"
            else -> null
        }

        val commonTimeText = if (commonSlot != null && timeSlotText != null) {
            "Grubun ortak müsait olduğu zaman: ${commonSlot.date} - $timeSlotText (${commonSlot.matchCount}/${commonSlot.totalParticipants} kişi uygun). Bu zaman dilimine uygun bir mekan öner (örneğin akşamsa canlı/aktif bir yer, sabahsa kahvaltı/kahve mekanı gibi)."
        } else {
            ""
        }

        val prompt = """
            Sen "Kapiş" adlı arkadaş grubu buluşma planlama uygulamasının arkasındaki uzman algoritmik asistansın.
            Görevin, aşağıda verilen gruptaki tüm kişilerin tercihlerini, konumlarını ve kısıtlamalarını analiz ederek herkesin ortak zevkine en uygun 5 GERÇEK mekanı önermektir.

            KESİN KURALLAR:
            1. SADECE GERÇEK MEKANLAR: Asla mekan uydurma. Yalnızca gerçekten var olan, bilinen mekanları veya zincirleri öner.
            2. ÇEŞİTLİLİK: Önerdiğin 5 mekan, grubun tercihlerini farklı açılardan karşılayan (farklı konseptler veya lokasyon avantajları sunan) alternatifler olmalıdır.
            3. FORMAT: Çıktını SADECE ve SADECE aşağıdaki JSON formatında vermelisin. Kod bloğu (```json) kullanma, selamlama yapma, ekstra açıklama ekleme. Sadece saf JSON array'i döndür.

            Grup Tercihleri:
            $allPreferencesText

            $commonTimeText

            Beklenen Çıktı Formatı:
            [
              {
                "mekan_adi": "Mekan Adı",
                "uygunluk_skoru": 85,
                "gerekce": "Tüm grubun ortak talepleri bu mekanda nasıl karşılanıyor, 1-2 cümleyle açıkla."
              }
            ]
            (Toplam 5 mekan olacak şekilde doldur)
        """.trimIndent()

        val geminiResult = geminiRepository.sendMessage(listOf(ChatMessage(role = "user", text = prompt)))

        val rawResponse = geminiResult.getOrElse {
            eventRepository.updateEventStatus(eventId, EventStatus.WAITING.name)
            return Result.failure(it)
        }

        val recommendations = try {
            parseGeminiJsonResponse(eventId, rawResponse)
        } catch (e: Exception) {
            eventRepository.updateEventStatus(eventId, EventStatus.WAITING.name)
            return Result.failure(Exception("AI cevabı işlenemedi: ${e.message}"))
        }

        recommendations.forEach { rec ->
            eventRepository.saveVenueRecommendation(rec)
        }

        eventRepository.updateEventStatus(eventId, EventStatus.PROPOSED.name)

        return Result.success(recommendations)
    }

    private fun parseGeminiJsonResponse(eventId: String, rawText: String): List<VenueRecommendation> {
        val cleanedJson = rawText
            .replace("```json", "")
            .replace("```", "")
            .trim()

        val gson = Gson()
        val items = gson.fromJson(cleanedJson, Array<GeminiVenueItem>::class.java)

        return items.mapIndexed { index, item ->
            VenueRecommendation(
                id = "temp_$index",
                eventId = eventId,
                venueName = item.venueName,
                reasoning = item.reasoning,
                compatibilityPercent = item.compatibilityScore
            )
        }
    }
}
*/

package com.rumeysa.kapis.domain.usecase.plan

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.rumeysa.kapis.data.model.EventStatus
import com.rumeysa.kapis.data.model.VenueRecommendation
import com.rumeysa.kapis.domain.repository.ChatMessage
import com.rumeysa.kapis.domain.repository.EventRepository
import com.rumeysa.kapis.domain.repository.GeminiRepository
import com.rumeysa.kapis.domain.repository.UserRepository
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

data class GeminiVenueItem(
    @SerializedName("mekan_adi") val venueName: String = "",
    @SerializedName("uygunluk_skoru") val compatibilityScore: Int = 0,
    @SerializedName("gerekce") val reasoning: String = "",
    @SerializedName("kategori") val category: String = ""
)

class GenerateRecommendationUseCase @Inject constructor(
    private val eventRepository: EventRepository,
    private val geminiRepository: GeminiRepository,
    private val calculateCommonAvailabilityUseCase: CalculateCommonAvailabilityUseCase,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(eventId: String): Result<List<VenueRecommendation>> {

        eventRepository.updateEventStatus(eventId, EventStatus.PROCESSING.name)

        val responsesResult = eventRepository.getPreferenceResponses(eventId)
        val responses = responsesResult.getOrElse {
            eventRepository.updateEventStatus(eventId, EventStatus.WAITING.name)
            return Result.failure(it)
        }

        if (responses.isEmpty()) {
            eventRepository.updateEventStatus(eventId, EventStatus.WAITING.name)
            return Result.failure(Exception("Henüz hiç yanıt yok."))
        }

        val userIds = responses.map { it.userId }
        val usersResult = userRepository.getUsers(userIds)
        val users = usersResult.getOrElse { emptyList() }

        val allPreferencesText = responses.joinToString("\n") { response ->
            val userName = users.find { it.uid == response.userId }?.name ?: "Bilinmeyen"
            "- $userName: ${response.aiSummary}"
        }

        val commonAvailResult = calculateCommonAvailabilityUseCase(eventId)
        val commonSlot = commonAvailResult.getOrNull()?.bestSlot

        val timeSlotText = when (commonSlot?.timeSlot) {
            "MORNING" -> "Sabah"
            "AFTERNOON" -> "Öğle"
            "EVENING" -> "Akşam"
            else -> null
        }

        val commonTimeText = if (commonSlot != null && timeSlotText != null) {
            "Grubun ortak müsait olduğu zaman: ${commonSlot.date} - $timeSlotText (${commonSlot.matchCount}/${commonSlot.totalParticipants} kişi uygun). Bu zaman dilimine uygun bir mekan öner (örneğin akşamsa canlı/aktif bir yer, sabahsa kahvaltı/kahve mekanı gibi)."
        } else {
            ""
        }

        val prompt = """
    Sen "Kapiş" adlı arkadaş grubu buluşma planlama uygulamasının arkasındaki uzman algoritmik asistansın.
    Görevin, aşağıda verilen gruptaki tüm kişilerin tercihlerini, konumlarını ve kısıtlamalarını analiz ederek herkesin ortak zevkine en uygun 5 GERÇEK öneri sunmaktır.
    Öneriler bir MEKAN (kafe, restoran, bar gibi) olabileceği gibi, bir ETKİNLİK/AKTİVİTE (konser, festival, workshop, sinema, spor etkinliği gibi) de olabilir — gruptaki tercihlere göre en uygun olanı seç.

    KESİN KURALLAR:
    1. SADECE GERÇEK ÖNERİLER: Asla mekan veya etkinlik uydurma. Yalnızca gerçekten var olan, bilinen mekanları, zincirleri veya güncel/genel etkinlik türlerini öner.
    2. ÇEŞİTLİLİK: Önerdiğin 5 seçenek, grubun tercihlerini farklı açılardan karşılayan (farklı konseptler, mekan/etkinlik türü veya lokasyon avantajları sunan) alternatifler olmalıdır.
    3. KİŞİYE ÖZEL GEREKÇE: Gerekçe yazarken MUTLAKA en az 2 kişinin ismine veya spesifik talebine doğrudan atıfta bulun.
       Örnek: "Ahmet'in istediği sessiz ortamı ve Zeynep'in aradığı otopark imkanını bir arada sunuyor."
       Genel/belirsiz cümlelerden kaçın (örn. "herkesin isteğine uygun" gibi ifadeler yasak).
    4. FORMAT: Çıktını SADECE ve SADECE aşağıdaki JSON formatında vermelisin. Kod bloğu (```json) kullanma, selamlama yapma, ekstra açıklama ekleme. Sadece saf JSON array'i döndür.

    Grup Tercihleri (isim: tercih):
    $allPreferencesText

    $commonTimeText

    Beklenen Çıktı Formatı:
    [
      {
        "mekan_adi": "Mekan veya Etkinlik Adı",
        "uygunluk_skoru": 85,
        "gerekce": "Kişi isimlerine referans vererek, kimin talebinin nasıl karşılandığını 1-2 cümleyle açıkla.",
        "kategori": "Kahve, Restoran, Müzik, Doğa veya Etkinlik kategorilerinden birini seç"
      }
    ]
    (Toplam 5 öneri olacak şekilde doldur)
""".trimIndent()

        val geminiResult = geminiRepository.sendMessage(listOf(ChatMessage(role = "user", text = prompt)))

        val rawResponse = geminiResult.getOrElse {
            eventRepository.updateEventStatus(eventId, EventStatus.WAITING.name)
            return Result.failure(it)
        }

        val recommendations = try {
            parseGeminiJsonResponse(eventId, rawResponse)
        } catch (e: Exception) {
            eventRepository.updateEventStatus(eventId, EventStatus.WAITING.name)
            return Result.failure(Exception("AI cevabı işlenemedi: ${e.message}"))
        }

        coroutineScope {
            recommendations.map { rec ->
                async { eventRepository.saveVenueRecommendation(rec) }
            }.awaitAll()
        }

        eventRepository.updateEventStatus(eventId, EventStatus.PROPOSED.name)

        return Result.success(recommendations)
    }

    private fun parseGeminiJsonResponse(eventId: String, rawText: String): List<VenueRecommendation> {
        val cleanedJson = rawText
            .replace("```json", "")
            .replace("```", "")
            .trim()

        val gson = Gson()
        val items = gson.fromJson(cleanedJson, Array<GeminiVenueItem>::class.java)

        return items.mapIndexed { index, item ->
            VenueRecommendation(
                id = "temp_$index",
                eventId = eventId,
                venueName = item.venueName,
                reasoning = item.reasoning,
                compatibilityPercent = item.compatibilityScore,
                category = item.category
            )
        }
    }
}