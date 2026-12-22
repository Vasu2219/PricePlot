package com.example.price_plot

import com.example.price_plot.ui.theme.DeepBlue
import com.example.price_plot.ui.theme.PriceLensColors
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.price_plot.viewmodel.AuthViewModel
import com.example.price_plot.viewmodel.PriceViewModel
import androidx.core.content.ContextCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.price_plot.worker.NotificationHelper
import com.example.price_plot.worker.PriceCheckWorker
import java.util.concurrent.TimeUnit

// ── Route constants ───────────────────────────────────────────────────────────
object Routes {
    const val SPLASH          = "splash"
    const val ONBOARDING      = "onboarding1"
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
        enableEdgeToEdge(statusBarStyle = androidx.activity.SystemBarStyle.light(
            android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT
        ))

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
            androidx.compose.material3.MaterialTheme(colorScheme = PriceLensColors) {
                PriceLensApp(onLoggedIn = { schedulePriceCheckWorker() })
            }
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
fun PriceLensApp(onLoggedIn: () -> Unit = {}) {
    val activity = LocalContext.current as ComponentActivity
    val auth: AuthViewModel = viewModel(activity)
    val prices: PriceViewModel = viewModel(activity)
    val signedOut by auth.signedOut.collectAsState(initial = null)
    if (signedOut == null) return
    val navController = rememberNavController()

    LaunchedEffect(signedOut) {
        if (signedOut == true) {
            prices.clearAccountData()
            AppState.cartItems.clear()
            AppState.wishlistItems.clear()
            if (navController.currentDestination?.route !in listOf(Routes.HOME, Routes.PRODUCT_FETCHED)) return@LaunchedEffect
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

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
        composable(Routes.SPLASH) {
            SplashScreen {
                navController.navigate(Routes.ONBOARDING) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
        }

        composable(Routes.ONBOARDING) {
            val pager = rememberPagerState(pageCount = { 3 })
            val scope = rememberCoroutineScope()
            fun finishIntro() {
                if (navController.currentDestination?.route != Routes.ONBOARDING) return
                fun openLogin() {
                    if (navController.currentDestination?.route != Routes.ONBOARDING) return
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
                if (signedOut == true) openLogin()
                else auth.checkSession(
                    onLoggedIn = { if (navController.currentDestination?.route == Routes.ONBOARDING) goHome() },
                    onNotLoggedIn = ::openLogin
                )
            }
            BackHandler(enabled = pager.currentPage > 0) {
                scope.launch { pager.animateScrollToPage((pager.currentPage - 1).coerceAtLeast(0)) }
            }
            HorizontalPager(state = pager) { page ->
                val (emoji, title, description) = when (page) {
                    0 -> Triple("🤖", "AI Price Prediction", "Explore price trends to decide when to buy.")
                    1 -> Triple("📊", "Real-time Tracking", "Track prices across stores and get alerts when prices drop to your target.")
                    else -> Triple("💰", "Save More Money", "Compare stores and follow price drops\nwith PriceLens.")
                }
                OnboardingScreen(
                    totalSteps = pager.pageCount, currentStep = page,
                    emoji = emoji, title = title, description = description,
                    buttonColor = DeepBlue,
                    buttonText = if (page == pager.pageCount - 1) "Get Started 🚀" else "Next",
                    onNext = {
                        if (page == pager.pageCount - 1) finishIntro()
                        else scope.launch { pager.animateScrollToPage(page + 1) }
                    },
                    onSkip = ::finishIntro
                )
            }
        }

        // ── Login ─────────────────────────────────────────────────────────────
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { goHome() },
                onRegisterClick = { navController.navigate(Routes.REGISTER) },
                onBack = { if (navController.previousBackStackEntry == null) activity.finish() else navController.popBackStack() }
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
            if (signedOut == true) return@composable
            HomeScreen(
                onLogout = auth::logout,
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
            if (signedOut == true) return@composable
            val productId = backStackEntry.arguments?.getInt("productId") ?: 0
            ProductFetchedScreen(
                productId = productId,
                onBack    = { navController.popBackStack() }
            )
        }
    }
}
