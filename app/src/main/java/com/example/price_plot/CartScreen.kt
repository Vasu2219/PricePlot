package com.example.price_plot

import com.example.price_plot.ui.theme.priceLensHeader
import com.example.price_plot.ui.theme.ContentBg
import com.example.price_plot.ui.theme.DeepBlue
import com.example.price_plot.ui.theme.GreenButton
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import com.example.price_plot.data.model.CartItemApi
import com.example.price_plot.viewmodel.PriceViewModel

private val CartBg       = ContentBg
private val CartWhite    = Color(0xFFFFFFFF)
private val CartTextDark = DeepBlue
private val CartTextGray = Color(0xFF6B7280)
private val CartGreen    = Color(0xFF10B981)
private val CartRed      = Color(0xFFEF4444)
private val CartAiBlue   = DeepBlue

@Composable
fun CartScreen(
    priceViewModel: PriceViewModel = viewModel(LocalContext.current as ComponentActivity)
) {
    val cartItems by priceViewModel.cart.collectAsState()
    var loading by remember { mutableStateOf(true) }
    var selectedCartItem by remember { mutableStateOf<CartItemApi?>(null) }

    LaunchedEffect(Unit) {
        priceViewModel.loadCart()
        loading = false
    }

    // Show full detail when a cart item is tapped
    if (selectedCartItem != null) {
        CartItemDetailView(
            cartItem        = selectedCartItem!!,
            onBack          = { selectedCartItem = null },
            onAddToWishlist = {
                priceViewModel.addToWishlist(selectedCartItem!!.productId)
                selectedCartItem = null
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CartBg)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .priceLensHeader()
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "My Cart", color = DeepBlue, fontSize = 20.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.36f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    "${cartItems.size} Item${if (cartItems.size == 1) "" else "s"}",
                    color = DeepBlue, fontSize = 12.sp, fontWeight = FontWeight.Medium
                )
            }
        }

        if (loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = OrangeAccent)
            }
        } else if (cartItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("\uD83D\uDED2", fontSize = 72.sp)
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Your cart is empty", color = CartTextDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Add products to your cart to see them here",
                        color = CartTextGray, fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 40.dp)
                    )
                }
            }
        } else {
            val totalPrice = cartItems.sumOf { (it.currentPrice ?: 0.0) * it.quantity }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CartAiBlue)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("\uD83E\uDD16", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("AI Alert: Price Intelligence",
                                color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "${cartItems.size} item${if (cartItems.size == 1) "" else "s"} in your cart. Tap any item for details.",
                                color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, lineHeight = 16.sp
                            )
                        }
                    }
                }

                items(cartItems, key = { it.cartId }) { cartItem ->
                    CartItemCard(
                        cartItem = cartItem,
                        onRemove = { priceViewModel.removeFromCart(cartItem.productId) },
                        onClick  = { selectedCartItem = cartItem }
                    )
                }

                item {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CartWhite)
                            .padding(16.dp)
                    ) {
                        Text("Price Summary", color = CartTextDark, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        PriceSummaryRow("Items (${cartItems.size})", "\u20B9${String.format("%,.0f", totalPrice)}")
                        PriceSummaryRow("Delivery", "FREE", CartGreen)
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE5E7EB)))
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total", color = CartTextDark, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("\u20B9${String.format("%,.0f", totalPrice)}", color = CartAiBlue, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// Single cart item card
@Composable
private fun CartItemCard(cartItem: CartItemApi, onRemove: () -> Unit, onClick: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CartWhite)
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFE5E7EB)),
                contentAlignment = Alignment.Center
            ) {
                if (!cartItem.productImageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model              = cartItem.productImageUrl,
                        contentDescription = cartItem.productName,
                        modifier           = Modifier.fillMaxSize(),
                        contentScale       = ContentScale.Fit
                    )
                } else {
                    Text("\uD83D\uDECD\uFE0F", fontSize = 32.sp)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        cartItem.productName,
                        color = CartTextDark, fontSize = 13.sp,
                        fontWeight = FontWeight.Medium, maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEE2E2))
                            .clickable { onRemove() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Remove",
                            tint = CartRed, modifier = Modifier.size(15.dp))
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (!cartItem.platform.isNullOrBlank()) {
                    Text("via ${cartItem.platform}", color = CartAiBlue, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val price = cartItem.currentPrice ?: 0.0
                        Text("\u20B9${String.format("%,.0f", price * cartItem.quantity)}",
                            color = CartTextDark, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        if (cartItem.quantity > 1) {
                            Text("\u20B9${String.format("%,.0f", price)} x${cartItem.quantity}",
                                color = CartTextGray, fontSize = 11.sp)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CartGreen.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("Qty: ${cartItem.quantity}", color = CartGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

// Price summary helper row
@Composable
private fun PriceSummaryRow(label: String, value: String, valueColor: Color = CartTextDark) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = CartTextGray, fontSize = 13.sp)
        Text(value, color = valueColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

// Full-screen detail view for a single cart item
@Composable
fun CartItemDetailView(
    cartItem: CartItemApi,
    onBack: () -> Unit,
    onAddToWishlist: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CartBg)
    ) {
        // Header with back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .priceLensHeader()
                .padding(horizontal = 16.dp)
                .padding(top = 14.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.36f))
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back",
                    tint = DeepBlue, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text("Product Details", color = DeepBlue, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Image + name
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CartWhite)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFE5E7EB)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!cartItem.productImageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model              = cartItem.productImageUrl,
                                contentDescription = cartItem.productName,
                                modifier           = Modifier.fillMaxSize(),
                                contentScale       = ContentScale.Fit
                            )
                        } else {
                            Text("\uD83D\uDECD\uFE0F", fontSize = 64.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        cartItem.productName,
                        color = CartTextDark, fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Price info
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CartWhite)
                        .padding(16.dp)
                ) {
                    Text("Price Details", color = CartTextDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val price = cartItem.currentPrice ?: 0.0
                            Text(
                                "\u20B9${String.format("%,.0f", price)}",
                                color = CartTextDark, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold
                            )
                            if (!cartItem.platform.isNullOrBlank()) {
                                Text("on ${cartItem.platform}", color = CartAiBlue, fontSize = 12.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CartGreen.copy(alpha = 0.12f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("Qty: ${cartItem.quantity}", color = CartGreen, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = Color(0xFFE5E7EB))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Total: \u20B9${String.format("%,.0f", (cartItem.currentPrice ?: 0.0) * cartItem.quantity)}",
                        color = CartAiBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold
                    )
                }
            }

            // Add to wishlist button
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(GreenButton)
                        .clickable { onAddToWishlist() },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Outlined.FavoriteBorder, contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add to Wishlist", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}