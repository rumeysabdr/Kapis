package com.rumeysa.kapis.domain.usecase.plan

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.rumeysa.kapis.data.model.ParticipantWithDistance
import com.rumeysa.kapis.domain.repository.ChatMessage
import com.rumeysa.kapis.domain.repository.EventRepository
import com.rumeysa.kapis.domain.repository.GeminiRepository
import com.rumeysa.kapis.domain.repository.UserRepository
import javax.inject.Inject

data class DistanceItem(
    @SerializedName("isim") val name: String = "",
    @SerializedName("sure_dakika") val durationMinutes: Int = 0
)

class GetParticipantsDistanceUseCase @Inject constructor(
    private val eventRepository: EventRepository,
    private val userRepository: UserRepository,
    private val geminiRepository: GeminiRepository
) {
    suspend operator fun invoke(eventId: String, venueName: String): Result<List<ParticipantWithDistance>> {

        android.util.Log.d("KAPIS_DISTANCE", "BASLADI eventId=$eventId, venueName=$venueName")

        val eventResult = eventRepository.getEventById(eventId)
        val event = eventResult.getOrElse {
            android.util.Log.d("KAPIS_DISTANCE", "event hatasi: $it")
            return Result.failure(it)
        }

        val usersResult = userRepository.getUsers(event.participantIds)
        val users = usersResult.getOrElse {
            android.util.Log.d("KAPIS_DISTANCE", "users hatasi: $it")
            return Result.failure(it)
        }

        android.util.Log.d("KAPIS_DISTANCE", "users sayisi: ${users.size}")

        if (users.isEmpty()) {
            return Result.success(emptyList())
        }

        val participantsText = users.joinToString("\n") { "- ${it.name}: ${it.district}, ${it.city}" }

        val prompt = """
            Aşağıda bir arkadaş grubunun isimleri ve yaşadıkları semtler var. 
            Grup, "$venueName" adlı mekanda buluşacak.
            
            Her kişi için, kendi semtinden bu mekana toplu taşıma veya araçla tahmini 
            ulaşım süresini dakika cinsinden tahmin et. Gerçekçi, makul tahminler yap.
            
            Katılımcılar:
            $participantsText
            
            Cevabını SADECE aşağıdaki JSON formatında ver, başka hiçbir şey ekleme:
            [
              {"isim": "Ahmet", "sure_dakika": 25}
            ]
            (Her katılımcı için bir satır olacak şekilde doldur)
        """.trimIndent()

        val geminiResult = geminiRepository.sendMessage(listOf(ChatMessage(role = "user", text = prompt)))
        val rawResponse = geminiResult.getOrElse {
            android.util.Log.d("KAPIS_DISTANCE", "gemini hatasi: $it")
            return Result.failure(it)
        }

        android.util.Log.d("KAPIS_DISTANCE", "gemini cevabi: $rawResponse")

        return try {
            val cleanedJson = rawResponse.replace("```json", "").replace("```", "").trim()
            val gson = Gson()
            val items = gson.fromJson(cleanedJson, Array<DistanceItem>::class.java)

            val result = users.map { user ->
                val matchedItem = items.find { it.name == user.name }
                val destination = java.net.URLEncoder.encode(venueName, "UTF-8")
                val origin = java.net.URLEncoder.encode("${user.district}, ${user.city}", "UTF-8")
                ParticipantWithDistance(
                    userId = user.uid,
                    name = user.name,
                    distanceText = if (matchedItem != null) "${matchedItem.durationMinutes} dk" else "Bilinmiyor",
                    mapsUrl = "https://www.google.com/maps/dir/?api=1&origin=$origin&destination=$destination"
                )
            }

            android.util.Log.d("KAPIS_DISTANCE", "SONUC: $result")

            Result.success(result)
        } catch (e: Exception) {
            android.util.Log.d("KAPIS_DISTANCE", "parse hatasi: ${e.message}")
            Result.failure(e)
        }
    }
}