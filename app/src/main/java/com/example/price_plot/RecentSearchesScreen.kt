package com.example.price_plot

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.price_plot.data.model.SearchHistoryItem
import com.example.price_plot.data.model.SearchHistoryPrice
import com.example.price_plot.ui.theme.DeepBlue
import com.example.price_plot.ui.theme.GreenButton
import com.example.price_plot.ui.theme.OrangeAccent
import com.example.price_plot.viewmodel.PriceViewModel

private val RsBg       = Color(0xFFF2F4F8)
private val RsCard     = Color(0xFFFFFFFF)
private val RsTextDark = Color(0xFF111827)
private val RsTextGray = Color(0xFF6B7280)
private val RsBlue     = Color(0xFF1565C0)
private val RsGreen    = Color(0xFF10B981)
private val RsOrange   = Color(0xFFEA580C)

@Composable
fun RecentSearchesScreen(
    priceViewModel: PriceViewModel = viewModel(LocalContext.current as ComponentActivity)
) {
    val searchHistory by priceViewModel.searchHistory.collectAsState()
    var loading by remember { mutableStateOf(true) }
    var selectedItem by remember { mutableStateOf<SearchHistoryItem?>(null) }

    LaunchedEffect(Unit) {
        priceViewModel.loadSearchHistory()
        loading = false
    }

    // Show full detail when an item is tapped
    if (selectedItem != null) {
        SearchHistoryDetailScreen(
            item            = selectedItem!!,
            onBack          = { selectedItem = null },
            onAddToCart     = { priceViewModel.addToCart(selectedItem!!.productId) },
            onAddToWishlist = { priceViewModel.addToWishlist(selectedItem!!.productId) }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RsBg)
    ) {
        // Blue header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepBlue)
                .padding(horizontal = 20.dp)
                .padding(top = 36.dp, bottom = 18.dp)
        ) {
            Text("Recent Searches", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                "${searchHistory.size} product${if (searchHistory.size == 1) "" else "s"} searched",
                color = Color.White.copy(alpha = 0.72f), fontSize = 13.sp
            )
        }

        if (loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RsBlue)
            }
        } else if (searchHistory.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("\uD83D\uDD0D", fontSize = 72.sp)
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("No searches yet", color = RsTextDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Paste a product URL on the Home tab to start tracking prices",
                        color = RsTextGray, fontSize = 13.sp, textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 40.dp), lineHeight = 19.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(searchHistory, key = { it.historyId }) { item ->
                    SearchHistoryCard(item = item, onItemClick = { selectedItem = item })
                }
            }
        }
    }
}

// Single search history card (compact list view)
@Composable
private fun SearchHistoryCard(item: SearchHistoryItem, onItemClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(RsCard)
            .clickable { onItemClick() }
            .padding(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            // Product image
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFE5E7EB)),
                contentAlignment = Alignment.Center
            ) {
                if (!item.productImageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model              = item.productImageUrl,
                        contentDescription = item.productName,
                        modifier           = Modifier.fillMaxSize(),
                        contentScale       = ContentScale.Fit
                    )
                } else {
                    Text("\uD83D\uDECD\uFE0F", fontSize = 32.sp)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.productName, color = RsTextDark, fontSize = 13.sp,
                    fontWeight = FontWeight.Medium, maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Searched: ${formatDate(item.searchedAt)}",
                    color = RsTextGray, fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                if (item.bestPrice != null && item.bestPrice > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Best: \u20B9${String.format("%,.0f", item.bestPrice)}",
                            color = RsGreen, fontSize = 14.sp, fontWeight = FontWeight.Bold
                        )
                        if (!item.bestPlatform.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(RsBlue.copy(alpha = 0.12f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(item.bestPlatform, color = RsBlue, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${item.prices.size} platform${if (item.prices.size == 1) "" else "s"} \u2022 Tap for full comparison",
                    color = RsBlue, fontSize = 11.sp
                )
            }
        }
    }
}

// Full-screen detail view with all prices + action buttons
@Composable
fun SearchHistoryDetailScreen(
    item: SearchHistoryItem,
    onBack: () -> Unit,
    onAddToCart: () -> Unit,
    onAddToWishlist: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RsBg)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepBlue)
                .padding(horizontal = 16.dp)
                .padding(top = 36.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.20f))
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back",
                    tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text("Price Comparison", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // Product image + name card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepBlue)
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!item.productImageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model              = item.productImageUrl,
                                contentDescription = item.productName,
                                modifier           = Modifier.fillMaxSize(),
                                contentScale       = ContentScale.Fit
                            )
                        } else {
                            Text("\uD83D\uDECD\uFE0F", fontSize = 52.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        item.productName,
                        color = Color.White, fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }

            // Best price highlight
            if (item.bestPrice != null && item.bestPrice > 0) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 16.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(RsGreen)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cheapest Option", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                            Text(
                                "\u20B9${String.format("%,.0f", item.bestPrice)}",
                                color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold
                            )
                            if (!item.bestPlatform.isNullOrBlank()) {
                                Text("on ${item.bestPlatform}", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
                            }
                        }
                        Text("\uD83C\uDFC6", fontSize = 36.sp)
                    }
                }
            }

            // All platform prices
            if (item.prices.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(RsCard)
                            .padding(16.dp)
                    ) {
                        Text("All Prices", color = RsTextDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        item.prices.forEachIndexed { index, priceRow ->
                            val isBest = priceRow.price == item.bestPrice && priceRow.platform == item.bestPlatform
                            Detailed_PriceRow(priceRow = priceRow, isBest = isBest)
                            if (index < item.prices.size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    color = Color(0xFFE5E7EB),
                                    thickness = 0.5.dp
                                )
                            }
                        }
                    }
                }
            }

            // Searched date
            item {
                Text(
                    "Last searched: ${formatDate(item.searchedAt)}",
                    color = RsTextGray, fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            // Action buttons
            item {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Add to Wishlist
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(RsBlue)
                            .clickable { onAddToWishlist() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("\u2665 Wishlist", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                    // Add to Cart
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(OrangeAccent)
                            .clickable { onAddToCart() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("\uD83D\uDED2 Add to Cart", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun Detailed_PriceRow(priceRow: SearchHistoryPrice, isBest: Boolean) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isBest) RsGreen.copy(alpha = 0.08f) else Color.Transparent)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    priceRow.platform,
                    color = if (isBest) RsGreen else RsTextDark,
                    fontSize = 13.sp,
                    fontWeight = if (isBest) FontWeight.Bold else FontWeight.Medium
                )
                if (isBest) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(RsGreen)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text("Cheapest", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            val availColor = if (priceRow.availability.lowercase().contains("in stock") ||
                priceRow.availability.lowercase().contains("available")) RsGreen else RsTextGray
            Text(priceRow.availability, color = availColor, fontSize = 10.sp)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "\u20B9${String.format("%,.0f", priceRow.price)}",
                color = if (isBest) RsGreen else RsOrange,
                fontSize = 14.sp, fontWeight = FontWeight.Bold
            )
            if (!priceRow.productLink.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(DeepBlue)
                        .clickable {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(priceRow.productLink))
                            context.startActivity(intent)
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Visit", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private fun formatDate(rawDate: String): String {
    return try {
        val parts = rawDate.substringBefore(" ").split("-")
        if (parts.size == 3) {
            val months = listOf("", "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            val m = parts[1].toIntOrNull() ?: 0
            "${months.getOrElse(m) { parts[1] }} ${parts[2]}, ${parts[0]}"
        } else rawDate
    } catch (e: Exception) {
        rawDate
    }
}