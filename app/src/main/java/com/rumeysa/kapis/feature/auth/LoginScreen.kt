package com.rumeysa.kapis.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.rumeysa.kapis.ui.theme.KapisUygulamaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val primaryRed = Color(0xFFB03038)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "KAPİŞ'e Hoş Geldin",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Planlamaya başlamak için giriş yap.",
            fontSize = 16.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(48.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("E-posta") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            // Material 3 Güncellemesi: OutlinedTextFieldDefaults kullanıldı
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = primaryRed,
                cursorColor = primaryRed,
                focusedLabelColor = primaryRed
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Şifre") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            // Material 3 Güncellemesi: OutlinedTextFieldDefaults kullanıldı
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = primaryRed,
                cursorColor = primaryRed,
                focusedLabelColor = primaryRed
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                onLoginSuccess()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryRed),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = "Giriş Yap", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}


@Preview(showBackground = true, showSystemUi = true, name = "Giriş Ekranı")
@Composable
private fun LoginScreenPreview() {
    KapisUygulamaTheme {
        // Preview ortamında çökmemesi için boş bir lambda ({}) gönderiyoruz
        LoginScreen(onLoginSuccess = {})
    }
}