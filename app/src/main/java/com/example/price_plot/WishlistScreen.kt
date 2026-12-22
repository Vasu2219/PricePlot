package com.example.price_plot

import com.example.price_plot.ui.theme.priceLensHeader
import com.example.price_plot.ui.theme.ContentBg
import com.example.price_plot.ui.theme.DeepBlue
import com.example.price_plot.ui.theme.OrangeAccent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.price_plot.data.model.WishlistItemApi
import com.example.price_plot.viewmodel.PriceViewModel

private val WlBg       = ContentBg
private val WlCard     = Color(0xFFFFFFFF)
private val WlTextDark = DeepBlue
private val WlTextGray = Color(0xFF6B7280)
private val WlBlue     = DeepBlue
private val WlGreen    = Color(0xFF10B981)
private val WlRed      = Color(0xFFEF4444)

@Composable
fun WishlistScreen(
    priceViewModel: PriceViewModel = viewModel(LocalContext.current as ComponentActivity)
) {
    val wishlistItems by priceViewModel.wishlist.collectAsState()
    val loading       by priceViewModel.wishlistLoading.collectAsState()

    LaunchedEffect(Unit) {
        priceViewModel.loadWishlist()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WlBg)
    ) {
        // â”€â”€ Header â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .priceLensHeader()
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 18.dp)
        ) {
            Text("My Wishlist", color = DeepBlue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                "${wishlistItems.size} saved item${if (wishlistItems.size == 1) "" else "s"}",
                color = DeepBlue.copy(alpha = 0.8f), fontSize = 13.sp
            )
        }

        if (loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = OrangeAccent)
            }
        } else if (wishlistItems.isEmpty()) {
            // â”€â”€ Empty state â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("â™¡", fontSize = 76.sp, color = Color(0xFFCBD5E1))
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Your wishlist is empty", color = WlTextDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Save products to track their prices",
                        color = WlTextGray, fontSize = 13.sp, textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 40.dp), lineHeight = 19.sp
                    )
                }
            }
        } else {
            // â”€â”€ Wishlist with items â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                // AI tracking banner
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(WlBlue)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("ðŸ¤–", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("AI Tracking Active",
                                color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Monitoring prices for all ${wishlistItems.size} wishlist item${if (wishlistItems.size == 1) "" else "s"}.",
                                color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Wishlist items
                items(wishlistItems, key = { it.wishlistId }) { item ->
                    WishlistItemCard(
                        item      = item,
                        onRemove  = { priceViewModel.removeFromWishlist(item.productId) },
                        onAddCart = { priceViewModel.addToCart(item.productId) }
                    )
                }
            }
        }
    }
}

// â”€â”€ Wishlist item card â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
@Composable
private fun WishlistItemCard(
    item: WishlistItemApi,
    onRemove: () -> Unit,
    onAddCart: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(WlCard)
            .padding(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {

            // Product image + heart overlay
            Box(
                modifier = Modifier
                    .size(90.dp)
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
                    Icon(
                        Icons.Outlined.ShoppingCart,
                        contentDescription = null,
                        tint = Color(0xFF9CA3AF),
                        modifier = Modifier.size(42.dp)
                    )
                }

                // Filled red heart (tap to remove)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { onRemove() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Favorite, contentDescription = "Remove from wishlist",
                        tint = WlRed, modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.productName, color = WlTextDark, fontSize = 13.sp,
                    fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                if (!item.platform.isNullOrBlank()) {
                    Text("via ${item.platform}", color = WlBlue, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                }

                val price = item.currentPrice ?: 0.0
                Text("\u20B9${String.format("%,.0f", price)}", color = WlTextDark,
                    fontSize = 15.sp, fontWeight = FontWeight.Bold)

                if (item.targetPrice != null && item.targetPrice > 0 && item.targetPrice < price) {
                    Text("Target: \u20B9${String.format("%,.0f", item.targetPrice)}", color = WlGreen, fontSize = 10.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Add to Cart button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(DeepBlue)
                        .clickable { onAddCart() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Outlined.ShoppingCart, contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Add to Cart", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

