package com.example.citypulse.ui.navigation

import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.citypulse.ui.screens.auth.LoginScreen
import com.example.citypulse.ui.screens.auth.OnboardingScreen
import com.example.citypulse.ui.screens.auth.ResetPasswordScreen
import com.example.citypulse.ui.screens.auth.RegisterScreen
import com.example.citypulse.ui.screens.auth.SplashScreen
import com.example.citypulse.ui.screens.main.*
import com.example.citypulse.viewmodel.AuthViewModel

@SuppressLint("ContextCastToActivity")
@Composable
fun AppNavGraph(
    nav: NavHostController,
    vm: AuthViewModel,
    startDestination: String
) {
    val authState by vm.state.collectAsState()
    val session = authState.session
    val uid = session?.uid.orEmpty()

    // ✅ activity untuk Apple (kalau kamu pakai)
    val activity = (LocalContext.current as? Activity)

    NavHost(
        navController = nav,
        startDestination = startDestination
    ) {

        composable(Routes.SPLASH) {
            SplashScreen(
                isLoggedIn = session != null,
                onGoLogin = {
                    nav.navigate(Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onGoOnboarding = {
                    nav.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            // ✅ kalau session sudah terisi (login sukses), pindah ke onboarding
            LaunchedEffect(session) {
                if (session != null) {
                    nav.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            LoginScreen(
                onSignIn = { email, pass -> vm.signIn(email, pass) },
                onRegister = { nav.navigate(Routes.REGISTER) },
                onForgotPassword = { nav.navigate(Routes.FORGOT_PASSWORD) }

                // Kalau LoginScreen kamu punya tombol google/apple:
                 , onGoogleIdToken = { idToken -> vm.signInGoogle(idToken) }
                , onAppleClick = { if (activity != null) vm.signInApple(activity) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onCreateAccount = { fullName, email, password ->
                    vm.register(fullName, email, password)
                },
                onSignIn = { nav.popBackStack() }
            )
        }

        composable(Routes.FORGOT_PASSWORD) {
            ResetPasswordScreen(
                onBack = { nav.popBackStack() },
                onSendResetLink = { email -> vm.forgotPassword(email) },
                isLoading = authState.loading,
                error = authState.error,
                message = authState.message,
                onClearMessage = vm::clearMessage,
                onClearError = vm::clearError
            )
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onSkip = {
                    nav.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onFinish = {
                    nav.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ===== MAIN SCREENS =====
        composable(Routes.DASHBOARD) { DashboardScreen(nav = nav, uid = uid) }
        composable(Routes.HISTORY) { HistoryScreen(nav = nav, uid = uid) }
        composable(Routes.COMPLAINTS) { ComplaintsScreen(nav = nav, uid = uid) }
        composable(Routes.SUBMIT_SURVEY) { SubmitSurveyScreen(nav = nav, uid = uid) }
        composable(Routes.NEW_COMPLAINT) { NewComplaintScreen(nav = nav, uid = uid) }

        composable(Routes.PROFILE) {
            ProfileScreen(
                nav = nav,
                session = session,      // ✅ bukan uid lagi
                onLogout = {
                    vm.signOut()         // ✅ signOut + state.session=null
                    // navigasi balik login optional, MainActivity juga sudah handle
                    nav.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
