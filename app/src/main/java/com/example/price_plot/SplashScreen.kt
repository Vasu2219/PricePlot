package com.example.price_plot

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.price_plot.ui.theme.DeepBlue
import com.example.price_plot.ui.theme.DeepBlueDark
import com.example.price_plot.ui.theme.DeepBlueLight
import com.example.price_plot.ui.theme.OrangeAccent
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.example.price_plot.data.local.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

@Composable
fun SplashScreen(
    onSplashComplete: () -> Unit,
    /** Called when an existing session is found — skip onboarding + login */
    onAutoLogin: () -> Unit = onSplashComplete
) {
    val context = LocalContext.current

    val currentOnSplashComplete by rememberUpdatedState(onSplashComplete)
    val currentOnAutoLogin       by rememberUpdatedState(onAutoLogin)

    LaunchedEffect(Unit) {
        delay(2000L)
        val token = SessionManager(context).authToken.first()
        if (!token.isNullOrBlank()) currentOnAutoLogin() else currentOnSplashComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlue)
    ) {
        // ── Background decorative circles ─────────────────────────────────────
        // Top-right pair
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.TopEnd)
                .padding(top = 0.dp)
                .clip(CircleShape)
                .background(DeepBlueLight.copy(alpha = 0.35f))
        )
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.TopEnd)
                .padding(top = 30.dp, end = 40.dp)
                .clip(CircleShape)
                .background(DeepBlueDark.copy(alpha = 0.45f))
        )

        // Bottom-left pair
        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.BottomStart)
                .clip(CircleShape)
                .background(DeepBlueDark.copy(alpha = 0.40f))
        )
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.BottomStart)
                .padding(start = 50.dp, bottom = 40.dp)
                .clip(CircleShape)
                .background(DeepBlueLight.copy(alpha = 0.30f))
        )

        // ── Centre content ────────────────────────────────────────────────────
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // App icon — rounded card with PricePlot logo
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .shadow(12.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground_pp),
                    contentDescription = "PricePlot logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "PricePlot",
                color = Color.White,
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "AI-Powered Price Intelligence",
                color = OrangeAccent,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.3.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Animated loading dots
            BouncingDots()

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "Version 2.4.1",
                color = Color.White.copy(alpha = 0.45f),
                fontSize = 12.sp
            )
        }
    }
}

// ── Three dots that bounce in sequence ───────────────────────────────────────
@Composable
private fun BouncingDots() {
    val infiniteTransition = rememberInfiniteTransition(label = "dots")
    val dotCount = 3
    val scales = (0 until dotCount).map { i ->
        val offset = i * 200
        val scale by infiniteTransition.animateFloat(
            initialValue = 0.6f,
            targetValue = 1.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 600,
                    delayMillis = offset,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dot$i"
        )
        scale
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        scales.forEach { scale ->
            Box(
                modifier = Modifier
                    .scale(scale)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.55f))
            )
        }
    }
}
