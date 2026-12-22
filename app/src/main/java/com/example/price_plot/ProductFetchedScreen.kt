package com.example.price_plot

import com.example.price_plot.ui.theme.CardBg
import com.example.price_plot.ui.theme.ContentBg
import com.example.price_plot.ui.theme.DeepBlue
import com.example.price_plot.ui.theme.SunshineGradient
import com.example.price_plot.ui.theme.GreenButton
import com.example.price_plot.ui.theme.OrangeAccent
import com.example.price_plot.ui.theme.TextDark
import com.example.price_plot.ui.theme.TextMedium
import androidx.activity.ComponentActivity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.price_plot.data.model.FetchedProduct
import com.example.price_plot.data.model.PlatformPrice
import com.example.price_plot.viewmodel.PriceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFetchedScreen(
    productId: Int,
    onBack: () -> Unit,
    priceViewModel: PriceViewModel = viewModel(LocalContext.current as ComponentActivity)
) {
    val product by priceViewModel.lastFetchedProduct.collectAsState()
    val actionResult by priceViewModel.actionResult.collectAsState()
    val flashLoading by priceViewModel.flashLoading.collectAsState()
    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(actionResult) {
        actionResult?.let {
            snackbarHost.showSnackbar(it)
            priceViewModel.clearActionResult()
        }
    }

    DisposableEffect(Unit) {
        onDispose { priceViewModel.resetFetchState() }
    }

    Scaffold(
        containerColor = ContentBg,
        snackbarHost   = { SnackbarHost(snackbarHost) },
        topBar = {
            TopAppBar(
                modifier = Modifier.background(SunshineGradient),
                title = {
                    Text(
                        text       = "Price Analysis",
                        color      = DeepBlue,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = DeepBlue
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { innerPadding ->
        if (product == null) {
            Box(
                modifier         = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = OrangeAccent)
                    Spacer(Modifier.height(12.dp))
                    Text("Analysing prices across platforms...", color = TextMedium, textAlign = TextAlign.Center)
                }
            }
            return@Scaffold
        }

        val p = product!!
        LazyColumn(
            modifier            = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            // AI Score card
            item { AiScoreCard(p) }

            // PriceLens loading banner — shown while background scraper is still running
            if (flashLoading) {
                item { PriceLensLoadingBanner() }
            }

            // Savings banner
            val savings = p.flashSavings ?: p.bestPrice?.savings ?: 0.0
            if (savings > 0) {
                item { SavingsBanner(savings, p.bestPrice?.platform ?: "") }
            }

            // Product header
            item { ProductHeaderCard(p) }

            // Action buttons
            item {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick  = { priceViewModel.addToCart(p.productId) },
                        modifier = Modifier.weight(1f),
                        colors   = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                        shape    = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.ShoppingCart, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add to Cart", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick  = { priceViewModel.addToWishlist(p.productId) },
                        modifier = Modifier.weight(1f),
                        colors   = ButtonDefaults.buttonColors(containerColor = GreenButton),
                        shape    = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.Favorite, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Wishlist", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Prices header
            item {
                Text(
                    "${p.prices.size} Platform${if (p.prices.size != 1) "s" else ""} Compared",
                    color      = TextDark,
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Platform rows
            items(p.prices) { price ->
                PlatformPriceRow(
                    price     = price,
                    isBest    = price.platform == p.bestPrice?.platform,
                    bestPrice = p.bestPrice?.price ?: price.price
                )
            }

            // AI Recommendation
            if (!p.recommendation.isNullOrBlank()) {
                item { RecommendationCard(p.recommendation!!) }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

// ── PriceLens Loading Banner ────────────────────────────────────────────────

@Composable
private fun PriceLensLoadingBanner() {
    val infiniteTransition = rememberInfiniteTransition(label = "ppPulse")

    val alpha by infiniteTransition.animateFloat(
        initialValue  = 0.4f,
        targetValue   = 1.0f,
        animationSpec = infiniteRepeatable(
            animation  = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ppAlpha"
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue  = 0f,
        targetValue   = 360f,
        animationSpec = infiniteRepeatable(
            animation  = tween(durationMillis = 1400),
            repeatMode = RepeatMode.Restart
        ),
        label = "ppRotation"
    )

    var dotCount by remember { mutableStateOf(1) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(500)
            dotCount = (dotCount % 3) + 1
        }
    }
    val dots = ".".repeat(dotCount)

    val accentColor = OrangeAccent

    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = DeepBlue),
        shape     = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier          = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(40.dp)) {
                Canvas(modifier = Modifier.size(40.dp)) {
                    val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color      = accentColor.copy(alpha = 0.2f),
                        startAngle = 0f, sweepAngle = 360f,
                        useCenter  = false, style = stroke
                    )
                    drawArc(
                        color      = accentColor.copy(alpha = alpha),
                        startAngle = rotation,
                        sweepAngle = 240f,
                        useCenter  = false, style = stroke
                    )
                }
                Text("\uD83D\uDD0D", fontSize = 14.sp)
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = "PriceLens is scanning stores$dots",
                    color      = Color.White.copy(alpha = alpha.coerceIn(0.7f, 1f)),
                    fontWeight = FontWeight.Bold,
                    fontSize   = 14.sp
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text     = "Finding the best prices across all platforms",
                    color    = accentColor.copy(alpha = 0.9f),
                    fontSize = 11.sp
                )
            }

            Box(
                modifier         = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = 0.18f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = "LIVE",
                    color      = accentColor.copy(alpha = alpha),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize   = 10.sp
                )
            }
        }
    }
}

// ── AI Score Ring Card ──────────────────────────────────────────────────────

@Composable
private fun AiScoreCard(product: FetchedProduct) {
    val score     = product.aiScore ?: 70
    val label     = product.aiLabel ?: "Fair Deal"
    val ringColor = when {
        score >= 85 -> Color(0xFF4CAF50)
        score >= 75 -> Color(0xFF2196F3)
        else        -> Color(0xFFFF9800)
    }
    val trackColor = ringColor.copy(alpha = 0.18f)
    val animatedSweep by animateFloatAsState(
        targetValue   = score / 100f * 270f,
        animationSpec = tween(durationMillis = 1000),
        label         = "scoreArc"
    )

    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = CardBg),
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Score ring
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(90.dp)) {
                Canvas(modifier = Modifier.size(90.dp)) {
                    val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(color = trackColor, startAngle = 135f, sweepAngle = 270f,
                        useCenter = false, style = stroke)
                    drawArc(color = ringColor, startAngle = 135f, sweepAngle = animatedSweep,
                        useCenter = false, style = stroke)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text       = "$score",
                        color      = ringColor,
                        fontSize   = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 24.sp
                    )
                    Text(text = "/100", color = TextMedium, fontSize = 10.sp)
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ringColor.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text       = label,
                        color      = ringColor,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 12.sp
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text("AI Score", color = TextDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Based on ${product.prices.size} platform${if (product.prices.size != 1) "s" else ""}",
                    color    = TextMedium,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Avg: ₹${"%.0f".format(product.averagePrice)}",
                    color    = TextMedium,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// ── Savings Banner ──────────────────────────────────────────────────────────

@Composable
private fun SavingsBanner(savings: Double, bestPlatform: String) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = Color(0xFF1B5E20)),
        shape     = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier          = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFF81C784), modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "PriceLens saved you ₹${"%.0f".format(savings)}",
                    color      = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 15.sp
                )
                if (bestPlatform.isNotBlank()) {
                    Text(
                        "vs most expensive platform — buy on $bestPlatform",
                        color    = Color(0xFF81C784),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

// ── Product Header ──────────────────────────────────────────────────────────

@Composable
private fun ProductHeaderCard(product: FetchedProduct) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = CardBg),
        shape    = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            if (!product.productImage.isNullOrBlank()) {
                AsyncImage(
                    model              = product.productImage,
                    contentDescription = product.productName,
                    modifier           = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale       = ContentScale.Crop
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    product.productName,
                    color      = TextDark,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 15.sp,
                    maxLines   = 4,
                    overflow   = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Best: ₹${"%.0f".format(product.bestPrice?.price ?: product.averagePrice)}",
                    color      = GreenButton,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 14.sp
                )
                if (product.fromCache) {
                    Text("(cached result)", color = Color(0xFF9CA3AF), fontSize = 11.sp)
                }
            }
        }
    }
}

// ── Platform Price Row ──────────────────────────────────────────────────────

@Composable
private fun PlatformPriceRow(
    price: PlatformPrice,
    isBest: Boolean = false,
    bestPrice: Double = price.price
) {
    val priceDiff = if (price.price > bestPrice) price.price - bestPrice else 0.0
    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(
            containerColor = if (isBest) Color(0xFFE8F5E9) else CardBg
        ),
        shape     = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(if (isBest) 3.dp else 1.dp)
    ) {
        Row(
            modifier              = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        price.platform,
                        color      = TextDark,
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 14.sp
                    )
                    if (isBest) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(GreenButton)
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "BEST",
                                color      = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize   = 9.sp
                            )
                        }
                    }
                }
                Text(
                    price.availability,
                    color    = if (price.availability.equals("In Stock", ignoreCase = true))
                        GreenButton else Color(0xFFEF4444),
                    fontSize = 11.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "₹${"%.0f".format(price.price)}",
                    color      = if (isBest) GreenButton else OrangeAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 17.sp
                )
                if (priceDiff > 0) {
                    Text(
                        "+₹${"%.0f".format(priceDiff)} more",
                        color    = Color(0xFF9CA3AF),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// ── AI Recommendation Card ──────────────────────────────────────────────────

@Composable
private fun RecommendationCard(recommendation: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = Color(0xFFFFE9A3)),
        shape    = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier          = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Filled.Star,
                contentDescription = null,
                tint     = Color(0xFF1565C0),
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "AI Recommendation",
                    color      = Color(0xFF1565C0),
                    fontWeight = FontWeight.Bold,
                    fontSize   = 13.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    recommendation,
                    color    = Color(0xFF1E3A5F),
                    fontSize = 13.sp
                )
            }
        }
    }
}
