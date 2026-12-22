package com.example.price_plot

import com.example.price_plot.ui.theme.priceLensHeader
import com.example.price_plot.ui.theme.ContentBg
import com.example.price_plot.ui.theme.DeepBlue
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AiBlue      = DeepBlue
private val AiBg        = ContentBg
private val AiCard      = Color.White
private val AiTextDark  = DeepBlue
private val AiTextGray  = Color(0xFF6B7280)
private val AiGreen     = Color(0xFF10B981)
private val AiRed       = Color(0xFFEF4444)
private val AiOrange    = Color(0xFFF59E0B)
private val AiPurple    = Color(0xFF6366F1)

private data class PricePredItem(
    val emoji: String, val name: String, val price: String,
    val change: String, val isUp: Boolean
)

private val predictions = listOf(
    PricePredItem("🍲", "Prestige Pressure Cooker 5L", "₹2,499", "+15%", true),
    PricePredItem("🌀", "Philips Air Fryer HD9200 Digital", "₹6,999", "-10%", false),
    PricePredItem("🧴", "Milton Thermosteel Flask 1L",     "₹899",  "-5%",  false),
    PricePredItem("⚙️", "Bajaj Mixer Grinder 750W Titan",  "₹3,299","-8%",  false),
    PricePredItem("🥘", "Hawkins Futura Non-Stick Fry...", "₹1,599","+8%",  true),
    PricePredItem("📡", "Samsung Microwave Oven 23L",      "₹7,999","-8%",  false),
)

private data class InsightItem(val color: Color, val bg: Color, val text: String)

private val insights = listOf(
    InsightItem(AiGreen, Color(0xFFECFDF5),
        "Kitchen Appliances prices typically drop 15-20% in October (Diwali season)"),
    InsightItem(AiOrange, Color(0xFFFFFBEB),
        "Cookware prices rising due to steel costs — consider buying now"),
    InsightItem(AiGreen, Color(0xFFECFDF5),
        "Mixer Grinders at 3-year low — excellent time to purchase"),
    InsightItem(AiBlue, Color(0xFFFFF3C9),
        "Air Fryer prices predicted to drop further in next 2 weeks"),
)

@Composable
fun AiAnalysisScreen(onBack: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(AiBg),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // ── Header ───────────────────────────────────────────────────────
        item {
            Column(
                modifier = Modifier.fillMaxWidth().priceLensHeader()
                    .padding(top = 14.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(34.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.36f)).clickable { onBack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back",
                            tint = DeepBlue, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("AI Analysis 🤖", color = DeepBlue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Savings intelligence card
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.36f))
                        .padding(16.dp)
                ) {
                    Column {
                        Text("YOUR SAVINGS INTELLIGENCE",
                            color = DeepBlue.copy(alpha = 0.8f), fontSize = 10.sp,
                            fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("₹12,450", color = DeepBlue, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("saved this year", color = DeepBlue.copy(alpha = 0.8f),
                                fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            AiStatMini("Best Deal",   "Pressure Cooker")
                            AiStatMini("Avg Savings", "₹1,037/order")
                            AiStatMini("AI Accuracy", "84.2%")
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                .background(AiGreen).padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("View Full Report", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ── Price Predictions ─────────────────────────────────────────────────
        item {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
                    .clip(RoundedCornerShape(14.dp)).background(AiCard).padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.BarChart, contentDescription = null,
                        tint = AiBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Price Predictions", color = AiTextDark, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
                predictions.forEach { p ->
                    PredictionRow(p)
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        // ── Market Insights ───────────────────────────────────────────────────
        item {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(14.dp)).background(AiCard).padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🌐", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Market Insights", color = AiTextDark, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
                insights.forEach { ins ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ins.bg)
                            .padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier.size(8.dp).offset(y = 4.dp)
                                .clip(CircleShape).background(ins.color)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(ins.text, color = AiTextDark, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }

        // ── Smart Shopper Score ───────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier.padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(14.dp)).background(AiBlue).padding(16.dp)
            ) {
                Column {
                    Text("Your Smart Shopper Score",
                        color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(50.dp).clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("87", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text("Excellent Saver! 🏆", color = Color.White,
                                fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Top 10% of PriceLens users",
                                color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { 0.87f },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = AiGreen,
                                trackColor = Color.White.copy(alpha = 0.25f),
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiStatMini(label: String, value: String) {
    Column {
        Text(label, color = DeepBlue.copy(alpha = 0.8f), fontSize = 9.sp)
        Text(value, color = DeepBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PredictionRow(p: PricePredItem) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFF3F4F6)),
            contentAlignment = Alignment.Center
        ) {
            Text(p.emoji, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(p.name, color = AiTextDark, fontSize = 12.sp,
                fontWeight = FontWeight.Medium, maxLines = 1)
            Text(p.price, color = AiTextGray, fontSize = 11.sp)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background((if (p.isUp) AiRed else AiGreen).copy(alpha = 0.12f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(p.change, color = if (p.isUp) AiRed else AiGreen,
                fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
