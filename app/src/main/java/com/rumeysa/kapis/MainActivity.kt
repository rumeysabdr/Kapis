package com.rumeysa.kapis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rumeysa.kapis.core.components.AppBottomBar
import com.rumeysa.kapis.core.navigation.Onboarding
import com.rumeysa.kapis.core.navigation.Splash
import com.rumeysa.kapis.feature.auth.LoginScreen
import com.rumeysa.kapis.feature.auth.RegisterScreen
import com.rumeysa.kapis.feature.onboarding.OnboardingScreen
import com.rumeysa.kapis.feature.splash.SplashScreen
import com.rumeysa.kapis.ui.theme.KapisUygulamaTheme
import com.rumeysa.kapis.feature.home.HomeScreen
import com.rumeysa.kapis.core.navigation.Home
import com.rumeysa.kapis.core.navigation.Login
import com.rumeysa.kapis.core.navigation.Profile
import com.rumeysa.kapis.core.navigation.Register
import com.rumeysa.kapis.feature.profile.ProfileScreen
import com.rumeysa.kapis.core.navigation.CreateEvent
import com.rumeysa.kapis.feature.plan.CreateEventScreen
import androidx.navigation.toRoute
import com.rumeysa.kapis.core.navigation.AnswersRoute
import com.rumeysa.kapis.feature.plan.JoinEventScreen
import com.rumeysa.kapis.core.navigation.JoinEvent
import com.rumeysa.kapis.core.navigation.RoomRoute
import com.rumeysa.kapis.feature.plan.RoomScreen
import com.rumeysa.kapis.feature.plan.AnswersScreen
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val deepLinkEventId = intent?.data?.lastPathSegment
        android.util.Log.d("KAPIS_DEEPLINK", "intent.data = ${intent?.data}")
        android.util.Log.d("KAPIS_DEEPLINK", "lastPathSegment = ${intent?.data?.lastPathSegment}")
        android.util.Log.d("KAPIS_DEEPLINK", "host = ${intent?.data?.host}")
        android.util.Log.d("KAPIS_DEEPLINK2", "deepLinkEventId = $deepLinkEventId")

        setContent {
            KapisUygulamaTheme {
                Surface(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {

                    val navController = rememberNavController()

                    val currentBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = currentBackStackEntry?.destination

                    val showBottomBar = currentRoute?.hierarchy?.any {
                        it.hasRoute(Home::class) || it.hasRoute(Profile::class)
                    } == true

                    Scaffold(
                        bottomBar = {
                            if (showBottomBar) {
                                AppBottomBar(navController = navController)
                            }
                        }
                    ) { innerPadding ->

                        NavHost(
                            navController = navController,
                            startDestination = Splash,
                            modifier = Modifier.padding(innerPadding)
                        ) {

                            composable<Splash> {
                                SplashScreen(
                                    onGoToOnboarding = {
                                        navController.navigate(Onboarding) {
                                            popUpTo(Splash) { inclusive = true }
                                        }
                                    },
                                    onGoToLogin = {
                                        navController.navigate(Login) {
                                            popUpTo(Splash) { inclusive = true }
                                        }
                                    },
                                    onGoToHome = {
                                        if (deepLinkEventId != null) {
                                            navController.navigate(JoinEvent(deepLinkEventId)) {
                                                popUpTo(Splash) { inclusive = true }
                                            }
                                        } else {
                                            navController.navigate(Home) {
                                                popUpTo(Splash) { inclusive = true }
                                            }
                                        }
                                    }
                                )
                            }

                            composable<Onboarding> {
                                OnboardingScreen(
                                    onFinished = {
                                        navController.navigate(Login) {
                                            popUpTo(Onboarding) {
                                                inclusive = false
                                            }
                                        }
                                    }
                                )
                            }

                            composable<Login> {
                                LoginScreen(
                                    onLoginSuccess = {
                                        navController.navigate(Home) {
                                            popUpTo(Login) {
                                                inclusive = true
                                            }
                                        }
                                    },
                                    onBackClick = {
                                        navController.popBackStack()
                                    },
                                    onSignUpClick = {
                                        navController.navigate(Register)
                                    }
                                )
                            }


                            composable<Register> {
                                RegisterScreen(
                                    onRegisterSuccess = {
                                        navController.navigate(Login) {
                                            popUpTo(Register) {
                                                inclusive = true
                                            }
                                        }
                                    },
                                    onBackClick = {
                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable<Home> {
                                HomeScreen(
                                    onCreateEventClick = { navController.navigate(CreateEvent) },
                                    onProfileClick = { navController.navigate(Profile) },
                                    onEventClick = { eventId -> navController.navigate(RoomRoute(eventId)) }
                                )
                            }

                            composable<RoomRoute> {
                                RoomScreen(
                                    onBackClick = { navController.popBackStack() },
                                    onRequestSuggestion = { eventId ->}
                                )
                            }

                            composable<Profile> {
                                ProfileScreen(
                                    onSignOut = {
                                        navController.navigate(Login) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable<CreateEvent> {
                                CreateEventScreen(
                                    onBackClick = { navController.popBackStack() },
                                    onEventCreated = { eventId ->
                                        navController.popBackStack()}
                                )
                            }

                            composable<JoinEvent> { backStackEntry ->
                                val route: JoinEvent = backStackEntry.toRoute()
                                JoinEventScreen(
                                    eventId = route.eventId,
                                    onJoined = {
                                        navController.navigate(Home) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable<RoomRoute> {
                                RoomScreen(
                                    onBackClick = { navController.popBackStack() },
                                    onRequestSuggestion = { eventId ->
                                        navController.navigate(AnswersRoute(eventId))
                                    }
                                )
                            }

                            composable<AnswersRoute> { backStackEntry ->
                                val route: AnswersRoute = backStackEntry.toRoute()
                                AnswersScreen(
                                    eventId = route.eventId,
                                    onBackClick = { navController.popBackStack() }
                                )
                            }

                        }

                    }
                }
            }
        }
    }
}