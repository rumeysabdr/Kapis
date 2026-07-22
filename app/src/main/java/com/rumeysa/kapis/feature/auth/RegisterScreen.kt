package com.rumeysa.kapis.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rumeysa.kapis.core.data.TurkeyLocations
import com.rumeysa.kapis.ui.theme.KapisUygulamaTheme

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBackClick: () -> Unit = {},
    viewModel: AuthViewModel = hiltViewModel()
) {
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.errorMessage) {
        if (viewModel.errorMessage != null) {
            showDialog = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        RegisterTopBar(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(24.dp))
        RegisterHeader()

        Spacer(modifier = Modifier.height(32.dp))
        ProfilePhotoPicker()

        Spacer(modifier = Modifier.height(32.dp))
        RegisterForm(
            isLoading = viewModel.isLoading,
            onRegisterClick = { email, password, name, city, district ->
                viewModel.signUp(email, password, name, city, district) {
                    onRegisterSuccess()
                }
            }
        )
    }

    if (showDialog && viewModel.errorMessage != null) {
        RegisterErrorDialog(
            errorMessage = viewModel.errorMessage!!,
            onDismiss = {
                showDialog = false
                viewModel.clearError()
            }
        )
    }
}

@Composable
private fun RegisterTopBar(onBackClick: () -> Unit) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Geri",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(28.dp).clickable { onBackClick() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Kapiş AI",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.error, thickness = 2.dp, modifier = Modifier.width(100.dp))
    }
}

@Composable
private fun RegisterHeader() {
    Column {
        Text(
            text = "Profilini Oluştur",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Seni daha yakından tanıyalım, planlarını kolaylaştıralım.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun ProfilePhotoPicker() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(contentAlignment = Alignment.BottomEnd, modifier = Modifier.size(100.dp)) {
            Box(
                modifier = Modifier.fillMaxSize().clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(
                modifier = Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.error).clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text("PROFİL FOTOĞRAFI EKLE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegisterForm(
    isLoading: Boolean,
    onRegisterClick: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var expandedCity by remember { mutableStateOf(false) }
    var selectedCity by remember { mutableStateOf("") }
    var expandedDistrict by remember { mutableStateOf(false) }
    var selectedDistrict by remember { mutableStateOf("") }

    Column {

        CustomTextField(value = name, onValueChange = { name = it }, label = "Ad Soyad", placeholder = "Örn: Deniz Yılmaz", icon = Icons.Default.Person)

        Spacer(modifier = Modifier.height(16.dp))

        Text("İl", fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(4.dp))
        ExposedDropdownMenuBox(expanded = expandedCity, onExpandedChange = { expandedCity = !expandedCity }) {
            OutlinedTextField(
                value = selectedCity,
                onValueChange = {},
                readOnly = true,
                placeholder = { Text("İl seçin") },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCity) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            ExposedDropdownMenu(expanded = expandedCity, onDismissRequest = { expandedCity = false }) {
                TurkeyLocations.citiesWithDistricts.keys.forEach { city ->
                    DropdownMenuItem(
                        text = { Text(city) },
                        onClick = {
                            selectedCity = city
                            selectedDistrict = ""
                            expandedCity = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("İlçe", fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(4.dp))
        ExposedDropdownMenuBox(
            expanded = expandedDistrict,
            onExpandedChange = { if (selectedCity.isNotEmpty()) expandedDistrict = !expandedDistrict }
        ) {
            OutlinedTextField(
                value = selectedDistrict,
                onValueChange = {},
                readOnly = true,
                enabled = selectedCity.isNotEmpty(),
                placeholder = { Text(if (selectedCity.isEmpty()) "Önce il seçin" else "İlçe seçin") },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDistrict) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            ExposedDropdownMenu(expanded = expandedDistrict, onDismissRequest = { expandedDistrict = false }) {
                TurkeyLocations.citiesWithDistricts[selectedCity]?.forEach { district ->
                    DropdownMenuItem(text = { Text(district) }, onClick = { selectedDistrict = district; expandedDistrict = false })
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        CustomTextField(value = email, onValueChange = { email = it }, label = "E-posta", placeholder = "ornek@mail.com", icon = Icons.Default.Email)

        Spacer(modifier = Modifier.height(16.dp))

        Text("Şifre", fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = { Text("••••••••") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility
                IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(imageVector = image, contentDescription = null) }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text("Tercihlerini daha sonra etkinlik bazlı soracağız.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { onRegisterClick(email, password, name, selectedCity, selectedDistrict) },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Text("Profilimi Kaydet", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun CustomTextField(value: String, onValueChange: (String) -> Unit, label: String, placeholder: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Text(label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
    Spacer(modifier = Modifier.height(4.dp))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        singleLine = true
    )
}

@Composable
private fun RegisterErrorDialog(errorMessage: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kayıt Başarısız", fontWeight = FontWeight.Bold) },
        text = { Text(text = errorMessage) },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tamam", color = MaterialTheme.colorScheme.primary) } }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RegisterScreenPreview() {
    KapisUygulamaTheme {
        RegisterScreen(onRegisterSuccess = {})
    }
}