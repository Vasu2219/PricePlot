package com.example.price_plot

import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.price_plot.data.model.SearchHistoryItem
import com.example.price_plot.data.model.WishlistItemApi
import com.example.price_plot.ui.theme.DeepBlue
import com.example.price_plot.ui.theme.GreenButton
import com.example.price_plot.ui.theme.OrangeAccent
import com.example.price_plot.viewmodel.PriceViewModel

// Palette
private val ContentBg  = Color(0xFFF2F4F8)
private val CardWhite  = Color(0xFFFFFFFF)
private val TextDark   = Color(0xFF111827)
private val TextMedium = Color(0xFF4B5563)
private val TextLight  = Color(0xFF9CA3AF)
private val DealRed    = Color(0xFFEF4444)
private val NavBlue    = Color(0xFF1642C4)
private val RsGreen    = Color(0xFF10B981)
private val RsOrange   = Color(0xFFEA580C)

// Product type kept for ProductDetailScreen.kt compatibility
enum class PriceBadge { WAIT, MONITOR, BUY_NOW, NONE }

data class Product(
    val brand: String,
    val name: String,
    val imageColor: Color,
    val imageEmoji: String,
    val rating: Double,
    val ratingCount: String,
    val price: Int,
    val originalPrice: Int,
    val predictedPrice: Int,
    val discountPct: Int,
    val badge: PriceBadge
)

// Root screen managing bottom-nav tab state
@Composable
fun HomeScreen(
    onLogout: () -> Unit = {},
    onNavigateToFetched: (Int) -> Unit = {}
) {
    var selectedTab          by remember { mutableIntStateOf(0) }
    var showNotifications    by remember { mutableStateOf(false) }
    var profileSubScreen     by remember { mutableStateOf<String?>(null) }
    var showAddProductDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val vm: PriceViewModel = viewModel(LocalContext.current as ComponentActivity)
    val userName by vm.username.collectAsState(initial = "")

    LaunchedEffect(selectedTab) {
        if (selectedTab != 0) showNotifications = false
        if (selectedTab != 4) profileSubScreen = null
    }

    BackHandler {
        when {
            showNotifications        -> showNotifications = false
            profileSubScreen != null -> profileSubScreen  = null
            selectedTab != 0         -> selectedTab = 0
            else -> (context as? Activity)?.moveTaskToBack(true)
        }
    }

    if (showAddProductDialog) {
        AddProductDialog(
            onDismiss = { showAddProductDialog = false },
            onProductFetched = { productId ->
                showAddProductDialog = false
                onNavigateToFetched(productId)
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(ContentBg)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 65.dp)
        ) {
            when (selectedTab) {
                0 -> if (showNotifications) {
                    NotificationsScreen(onBack = { showNotifications = false })
                } else {
                    HomeContent(
                        userName             = userName ?: "",
                        onNotificationsClick = { showNotifications = true },
                        onProfileClick       = { selectedTab = 4 },
                        onAddProductClick    = { showAddProductDialog = true },
                        onViewCartClick      = { selectedTab = 1 },
                        onViewWishlistClick  = { selectedTab = 2 },
                        onViewSearchesClick  = { selectedTab = 3 }
                    )
                }
                1 -> CartScreen()
                2 -> WishlistScreen()
                3 -> RecentSearchesScreen()
                4 -> when (profileSubScreen) {
                    "ai"            -> AiAnalysisScreen(onBack = { profileSubScreen = null })
                    "settings"      -> SettingsScreen(onBack = { profileSubScreen = null })
                    "help"          -> HelpSupportScreen(onBack = { profileSubScreen = null })
                    "notifications" -> NotificationsScreen(onBack = { profileSubScreen = null })
                    else -> ProfileScreen(
                        onMyWishlist  = { selectedTab = 2 },
                        onPriceAlerts = { profileSubScreen = "notifications" },
                        onAiAnalysis  = { profileSubScreen = "ai" },
                        onSettings    = { profileSubScreen = "settings" },
                        onHelpSupport = { profileSubScreen = "help" },
                        onLogout      = onLogout
                    )
                }
            }
        }

        AppBottomNavBar(
            selectedTab = selectedTab,
            onTabSelected = { tab ->
                if (tab == selectedTab) {
                    when (tab) {
                        0 -> showNotifications = false
                        4 -> profileSubScreen  = null
                    }
                } else {
                    selectedTab = tab
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        FloatingActionButton(
            onClick        = { showAddProductDialog = true },
            modifier       = Modifier.align(Alignment.BottomCenter).padding(bottom = 76.dp),
            containerColor = OrangeAccent,
            contentColor   = Color.White,
            shape          = CircleShape
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Compare Prices")
        }
    }
}

// Home tab content — real data sections
@Composable
private fun HomeContent(
    userName: String = "",
    onNotificationsClick: () -> Unit = {},
    onProfileClick:       () -> Unit = {},
    onAddProductClick:    () -> Unit = {},
    onViewCartClick:      () -> Unit = {},
    onViewWishlistClick:  () -> Unit = {},
    onViewSearchesClick:  () -> Unit = {}
) {
    val vm: PriceViewModel = viewModel(LocalContext.current as ComponentActivity)
    val cart          by vm.cart.collectAsState()
    val wishlist      by vm.wishlist.collectAsState()
    val searchHistory by vm.searchHistory.collectAsState()
    val profilePicUri by vm.profilePicUri.collectAsState(initial = null)

    LaunchedEffect(Unit) {
        vm.loadCart()
        vm.loadWishlist()
        vm.loadSearchHistory()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // Header
        item {
            HomeHeader(
                userName             = userName,
                profilePicUri        = profilePicUri,
                onNotificationsClick = onNotificationsClick,
                onProfileClick       = onProfileClick
            )
        }

        // URL paste hero card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepBlue)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable { onAddProductClick() }
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Compare product prices",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Paste any Amazon, Flipkart or product link",
                                color = Color.White.copy(alpha = 0.80f),
                                fontSize = 12.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(OrangeAccent)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("Go \u2192", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Recent searches preview
        if (searchHistory.isNotEmpty()) {
            item {
                HomeSectionHeader(
                    title    = "Recent Searches",
                    subtitle = "${searchHistory.size} products",
                    onViewAll = onViewSearchesClick
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(searchHistory.take(5)) { histItem ->
                        LargeProductCard(item = histItem, onClick = onViewSearchesClick)
                    }
                }
            }
        }

        // Cart preview
        item {
            HomeSectionHeader(
                title     = "My Cart",
                subtitle  = if (cart.isNotEmpty()) "${cart.size} items" else null,
                onViewAll = onViewCartClick
            )
        }
        if (cart.isEmpty()) {
            item {
                Text(
                    "Your cart is empty. Add items using the button above.",
                    color = TextLight, fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }
        } else {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cart.take(4)) { cartItem ->
                        LargeCartCard(item = cartItem, onClick = onViewCartClick)
                    }
                }
            }
        }

        // Wishlist summary
        item {
            HomeSectionHeader(
                title     = "My Wishlist",
                subtitle  = if (wishlist.isNotEmpty()) "${wishlist.size} items" else null,
                onViewAll = onViewWishlistClick
            )
            if (wishlist.isEmpty()) {
                Text(
                    "No items in wishlist yet.",
                    color = TextLight, fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(wishlist.take(4)) { wItem ->
                        LargeWishlistCard(item = wItem, onClick = onViewWishlistClick)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// Section header with "View All" link
@Composable
private fun HomeSectionHeader(
    title: String,
    subtitle: String? = null,
    onViewAll: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark,
            modifier = Modifier.weight(1f))
        if (subtitle != null) {
            Text(subtitle, color = TextLight, fontSize = 11.sp)
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text("View All \u203A", color = DeepBlue, fontSize = 13.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable { onViewAll() })
    }
}

// Large card for recent search preview (horizontal scroll)
@Composable
private fun LargeProductCard(item: SearchHistoryItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardWhite)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(Color(0xFFF0F4FF)),
            contentAlignment = Alignment.Center
        ) {
            if (!item.productImageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.productImageUrl, contentDescription = null,
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit
                )
            } else {
                Text("\uD83D\uDECD\uFE0F", fontSize = 42.sp)
            }
        }
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                item.productName, color = TextDark, fontSize = 11.sp,
                fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis,
                lineHeight = 15.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (item.bestPrice != null && item.bestPrice > 0) {
                Text(
                    "\u20B9${String.format("%,.0f", item.bestPrice)}",
                    color = RsOrange, fontSize = 16.sp, fontWeight = FontWeight.Bold
                )
                Text(
                    "Best on ${item.bestPlatform ?: ""}",
                    color = RsGreen, fontSize = 10.sp, fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// Large card for wishlist preview (horizontal scroll)
@Composable
private fun LargeWishlistCard(item: WishlistItemApi, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardWhite)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(Color(0xFFF5F0FF)),
            contentAlignment = Alignment.Center
        ) {
            if (!item.productImageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.productImageUrl, contentDescription = null,
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit
                )
            } else {
                Icon(
                    Icons.Outlined.FavoriteBorder,
                    contentDescription = null,
                    tint = Color(0xFFD1D5DB),
                    modifier = Modifier.size(42.dp)
                )
            }
        }
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                item.productName, color = TextDark, fontSize = 11.sp,
                fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis,
                lineHeight = 15.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            val price = item.currentPrice ?: 0.0
            if (price > 0) {
                Text(
                    "\u20B9${String.format("%,.0f", price)}",
                    color = RsOrange, fontSize = 16.sp, fontWeight = FontWeight.Bold
                )
            }
            if (!item.platform.isNullOrBlank()) {
                Text(item.platform, color = TextMedium, fontSize = 10.sp)
            }
        }
    }
}

// Large card for cart preview (horizontal scroll)
@Composable
private fun LargeCartCard(item: CartItemApi, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardWhite)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .background(Color(0xFFF0F4FF)),
            contentAlignment = Alignment.Center
        ) {
            if (!item.productImageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.productImageUrl, contentDescription = null,
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit
                )
            } else {
                Text("\uD83D\uDED2", fontSize = 42.sp)
            }
        }
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                item.productName, color = TextDark, fontSize = 11.sp,
                fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis,
                lineHeight = 15.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            val price = item.currentPrice ?: 0.0
            if (price > 0) {
                Text(
                    "\u20B9${String.format("%,.0f", price)}",
                    color = RsOrange, fontSize = 16.sp, fontWeight = FontWeight.Bold
                )
                Text(
                    "Qty ${item.quantity}",
                    color = TextMedium, fontSize = 10.sp
                )
            }
        }
    }
}

// Header — shows real user name
@Composable
private fun HomeHeader(
    userName: String = "",
    profilePicUri: String? = null,
    onNotificationsClick: () -> Unit = {},
    onProfileClick:       () -> Unit = {}
) {
    val greeting = when (java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) {
        in 5..11  -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..20 -> "Good evening"
        else      -> "Hello"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DeepBlue)
            .padding(horizontal = 16.dp, vertical = 18.dp)
            .padding(top = 28.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text  = greeting,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
                if (userName.isNotBlank()) {
                    Text(
                        text  = ", ",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                    Text(
                        text  = "$userName \uD83E\uDDE1",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Text(
                        text  = " \uD83E\uDDE1",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                }
            }
        }
        // Notification bell
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f))
                .clickable { onNotificationsClick() },
            contentAlignment = Alignment.Center
        ) {
            Text("\uD83D\uDD14", fontSize = 17.sp)
        }
        Spacer(modifier = Modifier.width(10.dp))
        // Avatar — taps to Profile
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color(0xFF93C5FD))
                .clickable { onProfileClick() },
            contentAlignment = Alignment.Center
        ) {
            if (!profilePicUri.isNullOrBlank()) {
                AsyncImage(
                    model = profilePicUri,
                    contentDescription = "Profile",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text("\uD83D\uDC64", fontSize = 18.sp)
            }
        }
    }
}

// Bottom navigation bar
@Composable
fun AppBottomNavBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    data class NavItem(val label: String, val filledIcon: ImageVector, val outlinedIcon: ImageVector)

    val items = listOf(
        NavItem("Home",     Icons.Filled.Home,        Icons.Outlined.Home),
        NavItem("Cart",     Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart),
        NavItem("Wishlist", Icons.Filled.Favorite,     Icons.Outlined.FavoriteBorder),
        NavItem("Searches", Icons.Filled.Search,       Icons.Outlined.Search),
        NavItem("Profile",  Icons.Filled.Person,       Icons.Outlined.Person)
    )

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 0.5.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardWhite)
                .padding(top = 10.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val isActive = selectedTab == index
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTabSelected(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = if (isActive) item.filledIcon else item.outlinedIcon,
                        contentDescription = item.label,
                        tint = if (isActive) NavBlue else Color(0xFF9CA3AF),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                        color = if (isActive) NavBlue else Color(0xFF9CA3AF)
                    )
                }
            }
        }
    }
}