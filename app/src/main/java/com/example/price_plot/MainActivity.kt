package com.example.price_plot

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.price_plot.ui.theme.GreenButton
import com.example.price_plot.ui.theme.OrangeAccent
import com.example.price_plot.worker.NotificationHelper
import com.example.price_plot.worker.PriceCheckWorker
import java.util.concurrent.TimeUnit

// ── Route constants ───────────────────────────────────────────────────────────
object Routes {
    const val SPLASH          = "splash"
    const val ONBOARDING_1    = "onboarding1"
    const val ONBOARDING_2    = "onboarding2"
    const val ONBOARDING_3    = "onboarding3"
    const val LOGIN           = "login"
    const val REGISTER        = "register"
    const val HOME            = "home"
    const val PRODUCT_FETCHED = "product_fetched/{productId}"

    fun productFetched(productId: Int) = "product_fetched/$productId"
}

class MainActivity : ComponentActivity() {

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* ignore result — app works without notifications */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create notification channel
        NotificationHelper.createChannel(this)

        // Request POST_NOTIFICATIONS on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            PriceSenseApp(onLoggedIn = { schedulePriceCheckWorker() })
        }
    }

    private fun schedulePriceCheckWorker() {
        val request = PeriodicWorkRequestBuilder<PriceCheckWorker>(1, TimeUnit.DAYS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "price_check",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}

@Composable
fun PriceSenseApp(onLoggedIn: () -> Unit = {}) {
    val navController = rememberNavController()

    fun goHome() {
        onLoggedIn()
        navController.navigate(Routes.HOME) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController  = navController,
        startDestination = Routes.SPLASH
    ) {
        // ── Splash — checks session, skips to Home if already logged in ───────
        composable(Routes.SPLASH) {
            SplashScreen(
                onSplashComplete = {
                    navController.navigate(Routes.ONBOARDING_1) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
                onAutoLogin = { goHome() }
            )
        }

        // ── Onboarding ────────────────────────────────────────────────────────
        composable(Routes.ONBOARDING_1) {
            OnboardingScreen(
                totalSteps  = 3, currentStep = 0,
                emoji       = "🤖", title = "AI Price Prediction",
                description = "Our AI predicts future prices so you buy at\nthe perfect moment and never overpay\nagain",
                buttonColor = OrangeAccent,
                onNext = { navController.navigate(Routes.ONBOARDING_2) },
                onSkip = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ONBOARDING_1) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ONBOARDING_2) {
            OnboardingScreen(
                totalSteps  = 3, currentStep = 1,
                emoji       = "📊", title = "Real-time Tracking",
                description = "Track prices across 50+ stores and get\ninstant alerts when prices drop to your\ntarget",
                buttonColor = GreenButton,
                onNext = { navController.navigate(Routes.ONBOARDING_3) },
                onSkip = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ONBOARDING_1) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.ONBOARDING_3) {
            OnboardingScreen(
                totalSteps  = 3, currentStep = 2,
                emoji       = "💰", title = "Save More Money",
                description = "Average PriceSense user saves ₹8,500 per\nyear. Smart shopping starts here!",
                buttonColor = OrangeAccent, buttonText = "Get Started 🚀",
                onNext = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ONBOARDING_1) { inclusive = true }
                    }
                },
                onSkip = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ONBOARDING_1) { inclusive = true }
                    }
                }
            )
        }

        // ── Login ─────────────────────────────────────────────────────────────
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { goHome() },
                onRegisterClick = { navController.navigate(Routes.REGISTER) },
                onBack = { navController.popBackStack() }
            )
        }

        // ── Register ──────────────────────────────────────────────────────────
        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = { goHome() },
                onBack = { navController.popBackStack() }
            )
        }

        // ── Home ──────────────────────────────────────────────────────────────
        composable(Routes.HOME) {
            HomeScreen(
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToFetched = { productId ->
                    navController.navigate(Routes.productFetched(productId))
                }
            )
        }

        // ── Product Fetched (result after pasting URL) ────────────────────────
        composable(
            route = Routes.PRODUCT_FETCHED,
            arguments = listOf(navArgument("productId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: 0
            ProductFetchedScreen(
                productId = productId,
                onBack    = { navController.popBackStack() }
            )
        }
    }
}
