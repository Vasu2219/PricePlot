package com.example.price_plot

import com.example.price_plot.ui.theme.priceLensHeader
import com.example.price_plot.ui.theme.ContentBg
import com.example.price_plot.ui.theme.DeepBlue
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val HelpBlue     = DeepBlue
private val HelpDarkBlue = DeepBlue
private val HelpBg       = ContentBg
private val HelpCard     = Color.White
private val HelpTextDark = DeepBlue
private val HelpTextGray = Color(0xFF6B7280)
private val HelpGreen    = Color(0xFF10B981)

private data class QuickAction(val icon: ImageVector, val label: String, val color: Color, val bg: Color)
private data class FaqItem(val question: String, val answer: String)

private val quickActions = listOf(
    QuickAction(Icons.Outlined.NotificationsNone, "Price Alert",    Color(0xFFF59E0B), Color(0xFFFFFBEB)),
    QuickAction(Icons.Outlined.CompareArrows,     "Compare Prices", Color(0xFF2563EB), Color(0xFFFFF3C9)),
    QuickAction(Icons.Outlined.FavoriteBorder,    "Wishlist Help",  Color(0xFF16A34A), Color(0xFFECFDF5)),
    QuickAction(Icons.Outlined.CreditCard,        "Account Issues", Color(0xFF9333EA), Color(0xFFF5F3FF)),
)

private val faqs = listOf(
    FaqItem("How does AI price prediction work?",
        "Our AI analyzes historical price data, seasonal trends, demand patterns, and competitor pricing to predict future price movements with up to 84% accuracy."),
    FaqItem("How do I set a price alert?",
        "Open any product, tap the bell icon, and set your target price. We'll notify you instantly when the price reaches your desired level."),
    FaqItem("Can I track prices from multiple websites?",
        "Yes. PriceLens compares matching listings from Amazon, Flipkart and other stores. The stores shown depend on the product and availability."),
    FaqItem("How do I remove an item from my wishlist?",
        "Open the Wishlist tab, long-press the item card, and select 'Remove'. You can also manage price alerts for each wishlist item individually."),
    FaqItem("Is my account information secure?",
        "Absolutely. We use 256-bit SSL encryption and never store sensitive data in plain text. Your privacy is our top priority."),
    FaqItem("How accurate are AI predictions?",
        "Our AI achieves an average accuracy of 84.2%, measured over 6 months of live predictions across 10,000+ products."),
)

@Composable
fun HelpSupportScreen(onBack: () -> Unit) {
    var expandedFaq by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(HelpBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // ── Header ────────────────────────────────────────────────────────────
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
                    Text("Help & Support", color = DeepBlue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Search bar
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp)).background(Color.White)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null,
                        tint = HelpTextGray, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("How can we help you?", color = HelpTextGray, fontSize = 13.sp)
                }
            }
        }

        // ── Quick Actions ─────────────────────────────────────────────────────
        item {
            Column(
                modifier = Modifier.padding(12.dp).clip(RoundedCornerShape(14.dp))
                    .background(HelpCard).padding(16.dp)
            ) {
                Text("Quick Actions", color = HelpTextDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    quickActions.forEach { qa ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                                    .background(qa.bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(qa.icon, contentDescription = qa.label,
                                    tint = qa.color, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(qa.label, color = HelpTextDark, fontSize = 10.sp,
                                fontWeight = FontWeight.Medium, maxLines = 2,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                }
            }
        }

        // ── FAQ ───────────────────────────────────────────────────────────────
        item {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(14.dp)).background(HelpCard).padding(16.dp)
            ) {
                Text("Frequently Asked Questions",
                    color = HelpTextDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                faqs.forEachIndexed { index, faq ->
                    FaqRow(
                        faq = faq,
                        expanded = expandedFaq == index,
                        onToggle = { expandedFaq = if (expandedFaq == index) null else index }
                    )
                    if (index < faqs.lastIndex) {
                        Box(Modifier.fillMaxWidth().height(0.5.dp).background(Color(0xFFF3F4F6)))
                    }
                }
            }
        }

        // ── Chat with AI Support ──────────────────────────────────────────────
        item {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(14.dp)).background(HelpDarkBlue).padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🤖", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Chat with AI Support", color = Color.White,
                                fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(HelpGreen))
                        }
                        Text("Available 24/7  ·  Avg response: 30 sec",
                            color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                    }
                }
            }
        }

        // ── Contact Cards ─────────────────────────────────────────────────────
        item {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ContactCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Phone,
                    iconColor = HelpBlue,
                    title = "Call Us",
                    subtitle = "1800-XXX-XXXX"
                )
                ContactCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Email,
                    iconColor = Color(0xFF9333EA),
                    title = "Email Us",
                    subtitle = "PriceLens support"
                )
            }
        }
    }
}

@Composable
private fun FaqRow(faq: FaqItem, expanded: Boolean, onToggle: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clickable { onToggle() }.padding(vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(faq.question, color = HelpTextDark, fontSize = 13.sp,
                fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Icon(
                if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = HelpTextGray,
                modifier = Modifier.size(20.dp)
            )
        }
        AnimatedVisibility(visible = expanded) {
            Text(
                text = faq.answer,
                color = HelpTextGray,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun ContactCard(
    modifier: Modifier,
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String
) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(14.dp)).background(HelpCard).padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(42.dp).clip(CircleShape)
                .background(iconColor.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, color = HelpTextDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = HelpTextGray, fontSize = 10.sp)
    }
}
