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
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.LocalShipping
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

private val OrdBlue      = DeepBlue
private val OrdBg        = ContentBg
private val OrdCard      = Color.White
private val OrdTextDark  = DeepBlue
private val OrdTextGray  = Color(0xFF6B7280)
private val OrdGreen     = Color(0xFF16A34A)
private val OrdRed       = Color(0xFFEF4444)
private val OrdOrange    = Color(0xFFF59E0B)
private val OrdDivider   = Color(0xFFE5E7EB)

private val orderTabs = listOf("All", "Active", "Delivered", "Cancelled")

data class OrderItem(
    val id: String,
    val itemCount: Int,
    val date: String,
    val amount: Int,
    val status: String   // "Delivered" | "Shipped" | "Processing" | "Cancelled"
)

private val allOrders = listOf(
    OrderItem("#PS202401234", 3, "15 Jan 2025", 6697,  "Delivered"),
    OrderItem("#PS202401189", 1, "08 Jan 2025", 2499,  "Shipped"),
    OrderItem("#PS202401058", 2, "28 Dec 2024", 4298,  "Processing"),
    OrderItem("#PS202400987", 1, "20 Dec 2024", 899,   "Delivered"),
    OrderItem("#PS202400876", 4, "10 Dec 2024", 12890, "Cancelled"),
)

@Composable
fun MyOrdersScreen(onBack: () -> Unit) {
    var activeTab by remember { mutableIntStateOf(0) }

    val displayed = remember(activeTab) {
        when (activeTab) {
            1 -> allOrders.filter { it.status == "Shipped" || it.status == "Processing" }
            2 -> allOrders.filter { it.status == "Delivered" }
            3 -> allOrders.filter { it.status == "Cancelled" }
            else -> allOrders
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OrdBg)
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
                    .padding(horizontal = 16.dp, vertical = 12.dp),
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
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back",
                        tint = DeepBlue, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("My Orders", color = DeepBlue,
                        fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("${allOrders.size} total orders",
                        color = DeepBlue.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }

            // Tab row
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                orderTabs.forEachIndexed { idx, label ->
                    val isActive = idx == activeTab
                    Column(
                        modifier = Modifier
                            .clickable { activeTab = idx }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            label,
                            color = if (isActive) DeepBlue else DeepBlue.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                        )
                        if (isActive) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(modifier = Modifier.width(24.dp).height(3.dp)
                                .clip(RoundedCornerShape(2.dp)).background(DeepBlue))
                        } else {
                            Spacer(modifier = Modifier.height(7.dp))
                        }
                    }
                }
            }
        }

        // ── Order list ────────────────────────────────────────────────────────
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(displayed, key = { it.id }) { order ->
                OrderCard(order = order)
            }
        }
    }
}

@Composable
private fun OrderCard(order: OrderItem) {
    Column(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(OrdCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFF3C9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.LocalShipping, contentDescription = null,
                    tint = OrdBlue, modifier = Modifier.size(22.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text("Order ${order.id}", color = OrdTextGray, fontSize = 11.sp)
                Text(
                    "${order.itemCount} item${if (order.itemCount > 1) "s" else ""}",
                    color = OrdTextDark, fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                )
                Text(order.date, color = OrdTextGray, fontSize = 11.sp)
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("₹${"%,d".format(order.amount)}",
                    color = OrdTextDark, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                StatusBadge(order.status)
            }
        }

        // Track Order row
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 72.dp, end = 16.dp, bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Track Order", color = OrdBlue, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Icon(Icons.Outlined.ChevronRight, contentDescription = null,
                    tint = OrdBlue, modifier = Modifier.size(16.dp))
            }
        }

        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(OrdDivider))
    }
}

@Composable
private fun StatusBadge(status: String) {
    val (color, icon) = when (status) {
        "Delivered"  -> OrdGreen  to "✓"
        "Shipped"    -> OrdBlue   to "🚚"
        "Processing" -> OrdOrange to "⏳"
        "Cancelled"  -> OrdRed    to "✕"
        else         -> OrdTextGray to "·"
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.10f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, fontSize = 9.sp, color = color)
        Spacer(modifier = Modifier.width(3.dp))
        Text(status, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
