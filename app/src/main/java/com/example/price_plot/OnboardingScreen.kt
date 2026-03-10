package com.example.price_plot

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.price_plot.ui.theme.DeepBlue
import com.example.price_plot.ui.theme.DeepBlueDark
import com.example.price_plot.ui.theme.DeepBlueLight
import com.example.price_plot.ui.theme.OrangeAccent
import com.example.price_plot.ui.theme.TextGray

/**
 * Generic onboarding page.
 *
 * @param totalSteps    Total number of onboarding steps (controls how many dots appear).
 * @param currentStep   0-based index of the currently active step.
 * @param emoji         Emoji string displayed inside the icon circle.
 * @param title         Page headline.
 * @param description   Body text.
 * @param buttonColor   Background colour of the Next button.
 * @param buttonText    Label shown on the button (default "Next").
 * @param onNext        Called when the user taps the button.
 * @param onSkip        Called when the user taps "Skip".
 */
@Composable
fun OnboardingScreen(
    totalSteps: Int,
    currentStep: Int,
    emoji: String,
    title: String,
    description: String,
    buttonColor: Color,
    buttonText: String = "Next",
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlue)
    ) {
        // ── Background decorative circles ─────────────────────────────────────
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(DeepBlueLight.copy(alpha = 0.25f))
        )
        Box(
            modifier = Modifier
                .size(220.dp)
                .align(Alignment.TopEnd)
                .padding(top = 50.dp, end = 50.dp)
                .clip(CircleShape)
                .background(DeepBlueDark.copy(alpha = 0.35f))
        )
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.BottomStart)
                .clip(CircleShape)
                .background(DeepBlueDark.copy(alpha = 0.35f))
        )
        Box(
            modifier = Modifier
                .size(220.dp)
                .align(Alignment.BottomStart)
                .padding(start = 60.dp, bottom = 50.dp)
                .clip(CircleShape)
                .background(DeepBlueLight.copy(alpha = 0.20f))
        )

        // ── Skip button ───────────────────────────────────────────────────────
        Text(
            text = "Skip",
            color = Color.White.copy(alpha = 0.75f),
            fontSize = 15.sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 52.dp, end = 24.dp)
                .clickable { onSkip() }
        )

        // ── Main content ──────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // Icon circle — two stacked circles for the "glow" ring effect
            Box(
                contentAlignment = Alignment.Center
            ) {
                // Outer faint ring
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                )
                // Inner circle
                Box(
                    modifier = Modifier
                        .size(155.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emoji,
                        fontSize = 70.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Title
            Text(
                text = title,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Description
            Text(
                text = description,
                color = TextGray,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                lineHeight = 23.sp
            )

            Spacer(modifier = Modifier.height(52.dp))

            // Step dots indicator
            StepDotsIndicator(
                totalSteps = totalSteps,
                currentStep = currentStep
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Next button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(buttonColor)
                    .clickable { onNext() },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = buttonText,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "›",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ── Step dots indicator ───────────────────────────────────────────────────────
@Composable
fun StepDotsIndicator(totalSteps: Int, currentStep: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalSteps) { index ->
            val isActive = index == currentStep
            Box(
                modifier = Modifier
                    .then(
                        if (isActive)
                            Modifier
                                .width(32.dp)
                                .height(10.dp)
                        else
                            Modifier.size(10.dp)
                    )
                    .clip(CircleShape)
                    .background(
                        if (isActive) OrangeAccent
                        else Color.White.copy(alpha = 0.40f)
                    )
            )
        }
    }
}
