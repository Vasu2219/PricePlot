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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SetBlue     = DeepBlue
private val SetBg       = ContentBg
private val SetCard     = Color.White
private val SetTextDark = DeepBlue
private val SetTextGray = Color(0xFF6B7280)
private val SetDivider  = Color(0xFFF3F4F6)

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    var priceAlerts     by remember { mutableStateOf(true) }
    var orderUpdates    by remember { mutableStateOf(true) }
    var flashSaleAlerts by remember { mutableStateOf(false) }
    var autoTrack       by remember { mutableStateOf(true) }
    var predAlerts      by remember { mutableStateOf(true) }
    var darkMode        by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(SetBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth().priceLensHeader()
                    .padding(top = 14.dp, start = 16.dp, end = 16.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(34.dp).clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.36f)).clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back",
                        tint = DeepBlue, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("Settings", color = DeepBlue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        // ── Notifications ─────────────────────────────────────────────────────
        item { SectionHeader("NOTIFICATIONS") }
        item {
            SettingsCard {
                ToggleRow("Price Alerts",    "Get notified when prices drop",     priceAlerts)     { priceAlerts = it }
                SetDividerLine()
                ToggleRow("Order Updates",   "Shipping and delivery notifications", orderUpdates)  { orderUpdates = it }
                SetDividerLine()
                ToggleRow("Flash Sale Alerts","Limited time deals",                flashSaleAlerts){ flashSaleAlerts = it }
            }
        }

        // ── AI Preferences ────────────────────────────────────────────────────
        item { SectionHeader("AI PREFERENCES") }
        item {
            SettingsCard {
                ToggleRow("Auto-track Wishlist","AI monitors all wishlist items",  autoTrack)      { autoTrack = it }
                SetDividerLine()
                ToggleRow("Prediction Alerts", "Get AI price forecasts",           predAlerts)     { predAlerts = it }
            }
        }

        // ── App ───────────────────────────────────────────────────────────────
        item { SectionHeader("APP") }
        item {
            SettingsCard {
                ToggleRow("Dark Mode", "Switch to dark theme", darkMode) { darkMode = it }
            }
        }

        // ── Account & App ─────────────────────────────────────────────────────
        item { SectionHeader("ACCOUNT & APP") }
        item {
            SettingsCard {
                ChevronRow("Language",        "English")
                SetDividerLine()
                ChevronRow("Currency",        "₹ INR")
                SetDividerLine()
                ChevronRow("Change Password", "")
                SetDividerLine()
                ChevronRow("Privacy Policy",  "")
                SetDividerLine()
                ChevronRow("Terms of Service","")
                SetDividerLine()
                ChevronRow("App Version",     "2.4.1")
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = SetTextGray,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 20.dp, top = 18.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SetCard)
            .padding(horizontal = 4.dp)
    ) { content() }
}

@Composable
private fun ToggleRow(
    title: String, subtitle: String, checked: Boolean, onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = SetTextDark, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, color = SetTextGray, fontSize = 11.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SetBlue,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFD1D5DB)
            )
        )
    }
}

@Composable
private fun ChevronRow(title: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = SetTextDark, fontSize = 14.sp,
            fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        if (value.isNotEmpty()) {
            Text(value, color = SetTextGray, fontSize = 13.sp)
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null,
            tint = Color(0xFFD1D5DB), modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SetDividerLine() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp)
            .height(0.5.dp).background(SetDivider)
    )
}
