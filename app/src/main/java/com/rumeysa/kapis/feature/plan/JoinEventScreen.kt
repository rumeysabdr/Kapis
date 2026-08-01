package com.rumeysa.kapis.feature.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rumeysa.kapis.core.components.AiChatBox
import com.rumeysa.kapis.core.components.AvailabilityKey
import com.rumeysa.kapis.core.components.WeeklyAvailabilityPicker

@Composable
fun JoinEventScreen(
    eventId: String,
    onJoined: () -> Unit,
    viewModel: JoinEventViewModel = hiltViewModel()
) {
    var selectedSlots by remember { mutableStateOf(setOf<AvailabilityKey>()) }
    var aiPreference by remember { mutableStateOf("") }

    LaunchedEffect(eventId) {
        viewModel.loadEventInfo(eventId)
    }

    LaunchedEffect(viewModel.joinedSuccessfully) {
        if (viewModel.joinedSuccessfully) {
            onJoined()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Text(
            text = "Yeni Plan: \"${viewModel.eventTitle}\"",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "${viewModel.organizerName} seni bu plana davet etti!",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(20.dp))

        CardSection {
            Text("Müsaitlik Durumun", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(10.dp))
            WeeklyAvailabilityPicker(
                selectedSlots = selectedSlots,
                onSlotToggle = { key ->
                    selectedSlots = if (selectedSlots.contains(key)) selectedSlots - key else selectedSlots + key
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        CardSection {
            AiChatBox(
                onPreferenceReady = { summary -> aiPreference = summary }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                viewModel.joinEvent(
                    eventId = eventId,
                    aiPreference = aiPreference,
                    selectedSlots = selectedSlots
                )
            },
            enabled = !viewModel.isLoading && aiPreference.isNotBlank() && selectedSlots.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(color = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Text("Etkinliğe Katıl", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (viewModel.errorMessage != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Hata") },
            text = { Text(viewModel.errorMessage ?: "") },
            confirmButton = {
                TextButton(onClick = { viewModel.clearError() }) { Text("Tamam") }
            }
        )
    }
}

@Composable
private fun CardSection(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)), RoundedCornerShape(16.dp))
            .padding(16.dp),
        content = content
    )
}