package com.rumeysa.kapis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rumeysa.kapis.feature.auth.LoginScreen
import com.rumeysa.kapis.feature.auth.RegisterScreen
import com.rumeysa.kapis.feature.onboarding.OnboardingScreen
import com.rumeysa.kapis.feature.splash.SplashScreen
import com.rumeysa.kapis.ui.theme.KapisUygulamaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KapisUygulamaTheme {
                Surface(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {

                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = "splash") {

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

                        composable("onboarding") {
                            OnboardingScreen(
                                onFinished = {
                                    navController.navigate("login") {
                                        popUpTo("onboarding") {
                                            inclusive = false
                                        }
                                    }
                                }
                            )
                        }

                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = {},
                                onBackClick = {
                                    navController.popBackStack()
                                },
                                onSignUpClick = {
                                    navController.navigate("register")
                                }
                            )
                        }


                        composable("register") {
                            RegisterScreen(
                                onRegisterSuccess = {},
                                onBackClick = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}