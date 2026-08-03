package com.rumeysa.kapis.feature.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rumeysa.kapis.core.components.AvailabilityKey
import com.rumeysa.kapis.core.components.WeeklyAvailabilityPicker
import com.rumeysa.kapis.ui.theme.KapisUygulamaTheme
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import com.rumeysa.kapis.core.components.AiChatBox

@OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun CreateEventScreen(
        onBackClick: () -> Unit,
        onEventCreated: (String) -> Unit,
        viewModel: CreateEventViewModel = hiltViewModel()
    ) {
        var eventTitle by remember { mutableStateOf("") }
    var aiMessage by remember { mutableStateOf("") }
    var participantLimit by remember { mutableIntStateOf(10) }
    var isUnlimited by remember { mutableStateOf(false) }
    var selectedSlots by remember { mutableStateOf(setOf<AvailabilityKey>()) }

    var showErrorDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current


    LaunchedEffect(viewModel.createdEventId) {
        viewModel.createdEventId?.let { eventId ->
            val shareText = "Kapiş'te bir plan oluşturdum: \"$eventTitle\"\n" +
                    "Katılmak için: https://kapis-d850b.web.app/event/$eventId"

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Planı paylaş"))

            onEventCreated(eventId)
        }
    }

    LaunchedEffect(viewModel.errorMessage) {
        if (viewModel.errorMessage != null) {
            showErrorDialog = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Geri",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { onBackClick() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Kapiş",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Yeni Plan Oluştur",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Arkadaşlarını davet etmek için hızlıca bir plan taslağı hazırla.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(20.dp))

        CardSection {
            Text("Etkinlik Adı", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = eventTitle,
                onValueChange = { eventTitle = it },
                placeholder = { Text("Hafta Sonu Kahvaltısı") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    cursorColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        CardSection {
            Text("Müsaitlik Durumun", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(10.dp))
            WeeklyAvailabilityPicker(
                selectedSlots = selectedSlots,
                onSlotToggle = { key ->
                    selectedSlots = if (selectedSlots.contains(key)) {
                        selectedSlots - key
                    } else {
                        selectedSlots + key
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))



        CardSection {
            AiChatBox(
                onPreferenceReady = { summary ->
                    aiMessage = summary
                }
            )
        }


        Spacer(modifier = Modifier.height(16.dp))

        CardSection {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Katılımcı Sınırı", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = isUnlimited,
                        onClick = { isUnlimited = !isUnlimited },
                        label = { Text("Sınırsız") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    if (!isUnlimited) {
                        Text("$participantLimit Kişi", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                viewModel.createEvent(
                    title = eventTitle,
                    aiMessage = aiMessage,
                    participantLimit = participantLimit,
                    isUnlimited = isUnlimited,
                    selectedSlots = selectedSlots
                )
            },
            enabled = !viewModel.isLoading,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(
                    color = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Link Oluştur ve Paylaş", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showErrorDialog && viewModel.errorMessage != null) {
        AlertDialog(
            onDismissRequest = {
                showErrorDialog = false
                viewModel.clearError()
            },
            title = { Text("Hata") },
            text = { Text(viewModel.errorMessage ?: "") },
            confirmButton = {
                TextButton(onClick = {
                    showErrorDialog = false
                    viewModel.clearError()
                }) {
                    Text("Tamam")
                }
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
            .border(
                BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
        content = content
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CreateEventScreenPreview() {
    KapisUygulamaTheme {
        CreateEventScreen(onBackClick = {}, onEventCreated = {})
    }
}