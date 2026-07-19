package com.rumeysa.kapis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rumeysa.kapis.feature.auth.LoginScreen
import com.rumeysa.kapis.feature.onboarding.OnboardingScreen
import com.rumeysa.kapis.feature.splash.SplashScreen
import com.rumeysa.kapis.ui.theme.KapisUygulamaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KapisUygulamaTheme {
                Surface(modifier = Modifier.fillMaxSize()) {

                    // Navigasyon kontrolcümüzü oluşturuyoruz
                    val navController = rememberNavController()

                    // Uygulamanın sayfa rotalarını tanımlıyoruz
                    NavHost(navController = navController, startDestination = "splash") {

                        // 0. Rota: Splash Ekranı
                        composable("splash") {
                            SplashScreen(
                                onTimeout = {
                                    navController.navigate("onboarding") {
                                        popUpTo("splash") {
                                            inclusive = true
                                        }
                                    }
                                }
                            )
                        }

                        // 1. Rota: Onboarding Ekranı
                        composable("onboarding") {
                            OnboardingScreen(
                                onFinished = {
                                    navController.navigate("login") {
                                        popUpTo("onboarding") {
                                            inclusive = true
                                        }
                                    }
                                }
                            )
                        }

                        // 2. Rota: Login Ekranı
                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = {
                                    // TODO: İleride giriş başarılı olunca Home sayfasına yönlendirme eklenecek
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}