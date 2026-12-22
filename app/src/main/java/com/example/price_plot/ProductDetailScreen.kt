package com.example.price_plot

import com.example.price_plot.ui.theme.priceLensHeader
import com.example.price_plot.ui.theme.ContentBg
import com.example.price_plot.ui.theme.DeepBlue
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Deterministic chart data per product ─────────────────────────────────────
private fun generateChartData(product: Product): List<Float> {
    val high    = product.originalPrice.toFloat()
    val current = product.price.toFloat()
    val seed    = (product.brand + product.name).hashCode().toLong()
    val r       = java.util.Random(seed)
    val spread  = (high - current) * 0.55f
    val historical = (0 until 5).map { i ->
        (current + spread * (4 - i) / 4f + r.nextFloat() * spread * 0.3f - spread * 0.15f)
            .coerceIn(current * 0.95f, high)
    }
    return historical + listOf(current, product.predictedPrice.toFloat())
}

// ── Main detail screen ────────────────────────────────────────────────────────
@Composable
fun ProductDetailScreen(product: Product, onBack: () -> Unit) {
    val inWishlist = AppState.isInWishlist(product)
    var quantity  by remember { mutableIntStateOf(1) }
    var activeTab by remember { mutableIntStateOf(0) }
    val chartData = remember(product) { generateChartData(product) }

    // Badge colours / labels / copy
    val badgeColor = when (product.badge) {
        PriceBadge.WAIT    -> Color(0xFFEF4444)
        PriceBadge.MONITOR -> Color(0xFFF59E0B)
        PriceBadge.BUY_NOW -> Color(0xFF22C55E)
        PriceBadge.NONE    -> Color(0xFF6B7280)
    }
    val badgeLabel = when (product.badge) {
        PriceBadge.WAIT    -> "Wait"
        PriceBadge.MONITOR -> "Monitor"
        PriceBadge.BUY_NOW -> "Buy Now"
        PriceBadge.NONE    -> "—"
    }
    val badgeDesc = when (product.badge) {
        PriceBadge.WAIT    -> "Price likely to drop soon. Hold off for now."
        PriceBadge.MONITOR -> "Price may fluctuate. Keep watching for deals."
        PriceBadge.BUY_NOW -> "Great time to buy! Price is at a historic low."
        PriceBadge.NONE    -> "No specific recommendation at this time."
    }
    val badgeEmoji = when (product.badge) {
        PriceBadge.WAIT    -> "⏳"
        PriceBadge.MONITOR -> "👁"
        PriceBadge.BUY_NOW -> "✅"
        PriceBadge.NONE    -> "🤖"
    }

    Box(modifier = Modifier.fillMaxSize().background(ContentBg)) {

        LazyColumn(modifier = Modifier.fillMaxSize().padding(bottom = 72.dp)) {

            // ── Blue header ──────────────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .priceLensHeader()
                        .padding(top = 14.dp, bottom = 14.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Back button
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.36f))
                            .clickable { onBack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.ArrowBack, "Back",
                            tint = DeepBlue, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        product.name.replace("\n", " "),
                        color = DeepBlue,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        lineHeight = 20.sp
                    )
                    // Share icon
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.36f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Share, "Share",
                            tint = DeepBlue, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    // Wishlist heart
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.36f))
                            .clickable { AppState.toggleWishlist(product) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (inWishlist) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            "Wishlist",
                            tint = if (inWishlist) Color(0xFFB42338) else DeepBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // ── Product image ────────────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .background(product.imageColor.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(product.imageEmoji, fontSize = 100.sp)

                    // Discount badge
                    if (product.discountPct > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFEF4444))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("${product.discountPct}% OFF",
                                color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // ── Price + rating card ──────────────────────────────────────────
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(16.dp)
                ) {
                    Text(
                        product.brand.uppercase(),
                        color = Color(0xFF1565C0), fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        product.name.replace("\n", " "),
                        color = DeepBlue, fontSize = 17.sp,
                        fontWeight = FontWeight.Bold, lineHeight = 23.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    // Rating
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⭐", fontSize = 12.sp)
                        Spacer(Modifier.width(3.dp))
                        Text("${product.rating}",
                            color = Color(0xFFF59E0B), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(" (${product.ratingCount} reviews)",
                            color = Color(0xFF6B7280), fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    // Price row
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            "₹${"%,d".format(product.price)}",
                            color = DeepBlue, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "₹${"%,d".format(product.originalPrice)}",
                            color = Color(0xFF9CA3AF), fontSize = 15.sp,
                            textDecoration = TextDecoration.LineThrough,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFDCFCE7))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                                .align(Alignment.Bottom)
                        ) {
                            Text(
                                "Save ₹${"%,d".format(product.originalPrice - product.price)}",
                                color = Color(0xFF16A34A), fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    // AI prediction
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📉", fontSize = 13.sp)
                        Spacer(Modifier.width(4.dp))
                        Text("AI Predicted: ", color = Color(0xFF6B7280), fontSize = 12.sp)
                        Text(
                            "₹${"%,d".format(product.predictedPrice)}",
                            color = Color(0xFF16A34A), fontSize = 13.sp, fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (product.predictedPrice < product.price) " (is falling next 7 days)"
                            else " (stable next 7 days)",
                            color = Color(0xFF16A34A), fontSize = 11.sp
                        )
                    }
                }
            }

            // ── AI Recommendation banner ─────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(badgeColor)
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("~ AI Recommendation",
                                color = Color.White.copy(alpha = 0.80f), fontSize = 11.sp)
                            Spacer(Modifier.height(2.dp))
                            Text(badgeLabel,
                                color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(4.dp))
                            Text(badgeDesc,
                                color = Color.White.copy(alpha = 0.90f), fontSize = 12.sp, lineHeight = 17.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(badgeEmoji, fontSize = 26.sp)
                        }
                    }
                }
            }

            // ── 7-Day Price Forecast ─────────────────────────────────────────
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .padding(16.dp)
                ) {
                    Text("📊 7-Day Price Forecast",
                        color = DeepBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Historical price trend & AI prediction",
                        color = Color(0xFF9CA3AF), fontSize = 11.sp)

                    Spacer(Modifier.height(14.dp))

                    // Line chart canvas
                    PriceLineChart(
                        data          = chartData,
                        currentPrice  = product.price.toFloat(),
                        predictedPrice = product.predictedPrice.toFloat()
                    )

                    Spacer(Modifier.height(8.dp))

                    // Day labels
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su").forEach { day ->
                            Text(day, fontSize = 10.sp, color = Color(0xFF9CA3AF), fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Price legend chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        PriceLegendItem(
                            price = "₹${"%,d".format(product.price)}",
                            label = "Lowest",
                            color = Color(0xFF1565C0)
                        )
                        PriceLegendItem(
                            price = "₹${"%,d".format((product.price + product.originalPrice) / 2)}",
                            label = "Average",
                            color = Color(0xFF6B7280)
                        )
                        PriceLegendItem(
                            price = "₹${"%,d".format(product.originalPrice)}",
                            label = "Highest",
                            color = Color(0xFFEF4444)
                        )
                    }
                }
            }

            // ── Overview / Specifications tabs ────────────────────────────────
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                ) {
                    // Tab selector
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("Overview", "Specifications").forEachIndexed { idx, label ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { activeTab = idx }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        label,
                                        fontSize = 13.sp,
                                        fontWeight = if (activeTab == idx) FontWeight.Bold else FontWeight.Normal,
                                        color = if (activeTab == idx) Color(0xFF1565C0) else Color(0xFF9CA3AF)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    if (activeTab == idx) {
                                        Box(
                                            Modifier
                                                .fillMaxWidth(0.55f)
                                                .height(2.dp)
                                                .clip(RoundedCornerShape(1.dp))
                                                .background(Color(0xFF1565C0))
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Tab content
                    if (activeTab == 0) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(
                                getProductOverview(product),
                                fontSize = 12.sp, color = Color(0xFF4B5563), lineHeight = 18.sp
                            )
                            Spacer(Modifier.height(12.dp))
                            listOf(
                                "✅  1 Year Manufacturer Warranty",
                                "🚚  Free Delivery by Tomorrow, 4 PM",
                                "🔄  7 Days Easy Return Policy",
                                "🛡️  Genuine Product Guaranteed"
                            ).forEach { feature ->
                                Text(
                                    feature, fontSize = 12.sp, color = Color(0xFF374151),
                                    modifier = Modifier.padding(vertical = 3.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                    } else {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            getProductSpecs(product).forEachIndexed { i, (key, value) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(key, fontSize = 12.sp, color = Color(0xFF6B7280),
                                        modifier = Modifier.weight(1f))
                                    Text(value, fontSize = 12.sp, color = DeepBlue,
                                        fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                }
                                if (i < getProductSpecs(product).size - 1) {
                                    Box(Modifier.fillMaxWidth().height(0.5.dp).background(Color(0xFFF3F4F6)))
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }

        // ── Sticky bottom bar: quantity selector + Add to Cart ────────────────
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Quantity − / count / +
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFF3F4F6))
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { if (quantity > 1) quantity-- },
                    contentAlignment = Alignment.Center
                ) {
                    Text("−", fontSize = 18.sp, color = DeepBlue, fontWeight = FontWeight.Bold)
                }
                Text(
                    "$quantity",
                    fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DeepBlue,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { quantity++ },
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", fontSize = 18.sp, color = DeepBlue, fontWeight = FontWeight.Bold)
                }
            }

            // Add to Cart button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(23.dp))
                    .background(Color(0xFFF97316))
                    .clickable { AppState.addToCart(product) },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🛒", fontSize = 16.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Add · ₹${"%,d".format(product.price * quantity)}",
                        color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ── Price line chart ──────────────────────────────────────────────────────────
@Composable
private fun PriceLineChart(data: List<Float>, currentPrice: Float, predictedPrice: Float) {
    val lineColor = Color(0xFF1565C0)
    val predColor = Color(0xFFF97316)
    val fillColor = Color(0xFFFFE9A3)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        if (data.size < 2) return@Canvas
        val minVal   = data.min()
        val maxVal   = data.max()
        val range    = (maxVal - minVal).coerceAtLeast(1f)
        val w        = size.width
        val h        = size.height
        val pad      = 8f
        val usableH  = h - pad * 2
        val n        = data.size

        fun xOf(i: Int): Float = if (n == 1) w / 2f else i * (w / (n - 1).toFloat())
        fun yOf(v: Float): Float = pad + usableH - ((v - minVal) / range) * usableH

        // Shaded fill (historical portion only — indices 0..5)
        val fillPath = Path()
        fillPath.moveTo(xOf(0), h)
        fillPath.lineTo(xOf(0), yOf(data[0]))
        for (i in 1..5) fillPath.lineTo(xOf(i), yOf(data[i]))
        fillPath.lineTo(xOf(5), h)
        fillPath.close()
        drawPath(fillPath, fillColor)

        // Historical line segments + dots (indices 0..5)
        for (i in 0 until 5) {
            drawLine(lineColor, Offset(xOf(i), yOf(data[i])), Offset(xOf(i + 1), yOf(data[i + 1])), strokeWidth = 2.8f)
            drawCircle(lineColor, radius = 4.5f, center = Offset(xOf(i), yOf(data[i])))
        }
        drawCircle(lineColor, radius = 4.5f, center = Offset(xOf(5), yOf(data[5])))

        // AI-predicted line + dot (indices 5..6)
        drawLine(predColor, Offset(xOf(5), yOf(data[5])), Offset(xOf(6), yOf(data[6])), strokeWidth = 2.8f)
        drawCircle(predColor, radius = 6f, center = Offset(xOf(6), yOf(data[6])))
    }
}

// ── Legend chip ───────────────────────────────────────────────────────────────
@Composable
private fun PriceLegendItem(price: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(price, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, fontSize = 10.sp, color = Color(0xFF9CA3AF))
    }
}

// ── Product overview text ─────────────────────────────────────────────────────
private fun getProductOverview(product: Product): String = when {
    product.name.contains("Air Fryer", ignoreCase = true) ->
        "Digital air fryer with 7 preset programs and rapid air technology for crispy results. Uses up to 90% less fat than traditional deep frying, making it ideal for a healthier lifestyle."
    product.name.contains("Flask", ignoreCase = true) ->
        "Premium thermosteel flask that keeps beverages hot for 24 hours and cold for 12 hours. BPA-free food-grade stainless steel interior ensures pure taste every time."
    product.name.contains("Cooker", ignoreCase = true) ->
        "Heavy-duty stainless steel pressure cooker with multi-valve safety system. Perfect for dal, rice, and curries. Compatible with all stovetop types including induction."
    product.name.contains("Galaxy", ignoreCase = true) || product.name.contains("5G", ignoreCase = true) ->
        "Flagship smartphone with a powerful Octa-core processor, stunning AMOLED display, and all-day battery life. Ships with a 25W fast charger in the box."
    product.name.contains("Headphones", ignoreCase = true) || product.name.contains("AirPods", ignoreCase = true) ->
        "Industry-leading active noise cancellation with exceptional audio quality. Up to 30 hours of battery life and premium comfort for all-day listening."
    product.brand in listOf("James Clear", "Paulo Coelho", "Robert Kiyosaki", "Morgan Housel", "Yuval Harari") ->
        "Global bestseller with millions of copies sold worldwide. A thought-provoking read that has transformed the mindset of readers across every age group."
    else ->
        "Premium quality ${product.name.replace("\n", " ")} by ${product.brand}. Engineered for durability, performance, and everyday reliability. Trusted by thousands of customers across India."
}

// ── Product specifications ────────────────────────────────────────────────────
private fun getProductSpecs(product: Product): List<Pair<String, String>> = when {
    product.name.contains("Air Fryer", ignoreCase = true) -> listOf(
        "Brand" to product.brand, "Model" to "HD9200 Digital", "Capacity" to "4.1 Litres",
        "Wattage" to "1400 W", "Colour" to "Black", "Temperature Range" to "80°C – 200°C",
        "Warranty" to "1 Year", "Weight" to "2.1 kg"
    )
    product.name.contains("Flask", ignoreCase = true) -> listOf(
        "Brand" to product.brand, "Capacity" to "1 Litre", "Material" to "Stainless Steel",
        "Colour" to "Steel Silver", "Hot Duration" to "24 hrs", "Cold Duration" to "12 hrs",
        "Weight" to "380 g", "BPA Free" to "Yes"
    )
    product.name.contains("Galaxy", ignoreCase = true) || product.name.contains("5G", ignoreCase = true) -> listOf(
        "Brand" to product.brand, "RAM" to "8 GB", "Storage" to "256 GB",
        "Display" to "6.7\" Dynamic AMOLED", "Battery" to "4500 mAh",
        "Main Camera" to "50 MP AI", "Processor" to "Octa-core 3.36 GHz", "OS" to "Android 14"
    )
    product.name.contains("Headphones", ignoreCase = true) || product.name.contains("AirPods", ignoreCase = true) -> listOf(
        "Brand" to product.brand, "Type" to "Over-Ear / In-Ear", "ANC" to "Yes",
        "Battery Life" to "30 hrs", "Connectivity" to "Bluetooth 5.3",
        "Microphone" to "Built-in", "Weight" to "250 g", "Warranty" to "1 Year"
    )
    else -> listOf(
        "Brand" to product.brand, "Material" to "Premium Grade", "Colour" to "As Shown",
        "Warranty" to "1 Year", "Country of Origin" to "India", "In the Box" to "1 Unit",
        "Weight" to "500 g",
        "SKU" to (product.brand.take(3).uppercase() + product.price.toString().takeLast(4))
    )
}
