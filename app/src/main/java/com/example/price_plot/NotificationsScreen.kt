package com.example.price_plot

import com.example.price_plot.ui.theme.priceLensHeader
import com.example.price_plot.ui.theme.ContentBg
import com.example.price_plot.ui.theme.DeepBlue
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Palette ───────────────────────────────────────────────────────────────────
private val NtfBlue      = DeepBlue
private val NtfBg        = ContentBg
private val NtfCard      = Color.White
private val NtfTextDark  = DeepBlue
private val NtfTextGray  = Color(0xFF6B7280)
private val NtfUnreadDot = Color(0xFF3B82F6)
private val NtfUnreadBg  = Color(0xFFFFFBEB)
private val NtfGreen     = Color(0xFF22C55E)
private val NtfOrange    = Color(0xFFFF6B35)
private val NtfRed       = Color(0xFFEF4444)

// ── Data ──────────────────────────────────────────────────────────────────────
private val tabLabels = listOf("All", "Price Alerts", "Offers")

data class NotifItem(
    val icon: String,
    val iconBg: Color,
    val title: String,
    val description: String,
    val time: String,
    val isUnread: Boolean,
    val cardBg: Color = Color.White,
    val tag: String   = "all"   // "all" | "price" | "orders" | "offers"
)

private val allNotifications = listOf(
    NotifItem(
        icon = "🔔", iconBg = Color(0xFFFEF3C7),
        title = "Price Drop Alert!",
        description = "Philips Air Fryer price dropped by ₹800! Now ₹6,199",
        time = "2 min ago", isUnread = true,
        cardBg = Color(0xFFFFFBEB), tag = "price"
    ),
    NotifItem(
        icon = "🤖", iconBg = Color(0xFFFFF3C9),
        title = "AI Price Prediction",
        description = "Prestige Pressure Cooker price will rise 15% tomorrow. Buy now!",
        time = "1 hr ago", isUnread = true,
        cardBg = Color(0xFFF0F9FF), tag = "price"
    ),
    NotifItem(
        icon = "⚡", iconBg = Color(0xFFFFF7ED),
        title = "Flash Sale Starting!",
        description = "Flash Sale starts in 2 hours — 50+ Kitchen items up to 70% off",
        time = "5 hr ago", isUnread = false,
        cardBg = Color(0xFFFFF7ED), tag = "offers"
    ),
    NotifItem(
        icon = "💜", iconBg = Color(0xFFF3E8FF),
        title = "Wishlist Price Drop",
        description = "Wonderchef Cookware Set dropped to ₹5,499 — lowest in 6 months!",
        time = "1 day ago", isUnread = false,
        cardBg = Color(0xFFF0FDF4), tag = "price"
    ),
    NotifItem(
        icon = "🤖", iconBg = Color(0xFFFFF3C9),
        title = "Weekly AI Report",
        description = "Your AI tracked 12 products this week. Potential savings: ₹2,340",
        time = "2 days ago", isUnread = false,
        cardBg = NtfCard, tag = "all"
    ),
    NotifItem(
        icon = "📉", iconBg = Color(0xFFFEF2F2),
        title = "Price Alert: Samsung TV",
        description = "Samsung 43\" 4K TV dropped to ₹28,990 — save ₹6,000 today!",
        time = "4 days ago", isUnread = false,
        cardBg = NtfCard, tag = "price"
    ),
    NotifItem(
        icon = "🎁", iconBg = Color(0xFFFFF7ED),
        title = "Exclusive Offer for You",
        description = "Use code SAVE20 for extra 20% off on Electronics. Valid till midnight!",
        time = "5 days ago", isUnread = false,
        cardBg = NtfCard, tag = "offers"
    )
)

// ── Screen ────────────────────────────────────────────────────────────────────
@Composable
fun NotificationsScreen(onBack: () -> Unit) {
    var activeTab by remember { mutableIntStateOf(0) }
    val unreadCount = allNotifications.count { it.isUnread }

    val displayed = remember(activeTab) {
        when (activeTab) {
            0 -> allNotifications
            1 -> allNotifications.filter { it.tag == "price" }
            2 -> allNotifications.filter { it.tag == "offers" }
            else -> allNotifications
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NtfBg)
    ) {
        // ── Header ───────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .priceLensHeader()
                .padding(top = 4.dp, bottom = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.36f))
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.ArrowBack, contentDescription = "Back",
                        tint = DeepBlue, modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Notifications", color = DeepBlue,
                        fontSize = 20.sp, fontWeight = FontWeight.Bold
                    )
                    Text(
                        "$unreadCount unread",
                        color = DeepBlue.copy(alpha = 0.8f), fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.36f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable { }
                ) {
                    Text(
                        "Mark all read", color = DeepBlue,
                        fontSize = 12.sp, fontWeight = FontWeight.Medium
                    )
                }
            }

            // Tab row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabLabels.forEachIndexed { idx, label ->
                    val isActive = idx == activeTab
                    Column(
                        modifier = Modifier
                            .clickable { activeTab = idx }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = label,
                            color = if (isActive) DeepBlue else DeepBlue.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                        )
                        if (isActive) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(DeepBlue)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(7.dp))
                        }
                    }
                }
            }
        }

        // ── Notification list ─────────────────────────────────────────────────
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(displayed) { notif ->
                NotifCard(notif = notif)
            }
        }
    }
}

// ── Single notification card ──────────────────────────────────────────────────
@Composable
private fun NotifCard(notif: NotifItem) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(notif.cardBg)
            .clickable { }
            .padding(horizontal = 16.dp, vertical = 13.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            // Icon circle
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(notif.iconBg),
                contentAlignment = Alignment.Center
            ) {
                Text(notif.icon, fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        notif.title,
                        color = NtfTextDark, fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (notif.isUnread) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(NtfUnreadDot)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    notif.description,
                    color = NtfTextGray, fontSize = 12.sp, lineHeight = 17.sp
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(notif.time, color = NtfTextGray.copy(alpha = 0.65f), fontSize = 11.sp)
            }
        }

        // Bottom divider
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFFE5E7EB))
                .padding(start = 56.dp)
        )
    }
}
