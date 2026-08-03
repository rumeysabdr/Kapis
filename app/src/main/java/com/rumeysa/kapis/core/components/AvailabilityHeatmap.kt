package com.rumeysa.kapis.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rumeysa.kapis.domain.usecase.plan.SlotHeatData
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun AvailabilityHeatmap(
    heatmapData: List<SlotHeatData>,
    totalParticipants: Int
) {
    val today = LocalDate.now()
    val weekDates = (0..6).map { today.plusDays(it.toLong()) }
    val timeSlots = listOf("MORNING" to "Sabah", "AFTERNOON" to "Öğle", "EVENING" to "Akşam")

    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.width(48.dp))
            weekDates.forEach { date ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("tr")),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                    Text(
                        text = date.dayOfMonth.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        timeSlots.forEach { (slotKey, slotLabel) ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = slotLabel,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    modifier = Modifier.width(48.dp)
                )
                weekDates.forEach { date ->
                    val dateStr = date.toString()
                    val matchedData = heatmapData.find { it.date == dateStr && it.timeSlot == slotKey }
                    val count = matchedData?.count ?: 0
                    val ratio = if (totalParticipants > 0) count.toFloat() / totalParticipants else 0f

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(2.dp)
                            .aspectRatio(1f)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(
                                when {
                                    ratio >= 1f -> MaterialTheme.colorScheme.primary
                                    ratio > 0f -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f + (ratio * 0.5f))
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Herkes uygun", fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Kısmen uygun", fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
        }
    }
}