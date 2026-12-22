package com.example.price_plot

import com.example.price_plot.ui.theme.priceLensHeader
import com.example.price_plot.ui.theme.DeepBlue
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text

// ── Colour palette ────────────────────────────────────────────────────────────
private val CdBlueDark   = Color(0xFF0B4F9E)
private val CdBlue       = DeepBlue
private val CdBlueLight  = Color(0xFF1E78DD)
private val CdBg         = Color(0xFFF5F6FA)
private val CdCard       = Color.White
private val CdTextDark   = Color(0xFF1A1A2E)
private val CdTextMid    = Color(0xFF6B7280)
private val CdTextLight  = Color(0xFF9CA3AF)
private val CdDealRed    = Color(0xFFEF4444)
private val CdOrange     = Color(0xFFFF6B35)
private val CdGreen      = Color(0xFF10B981)
private val CdStar       = Color(0xFFFFB800)
private val BadgeWait    = Color(0xFFFF9800)
private val BadgeMonitor = Color(0xFF3B82F6)
private val BadgeBuyNow  = Color(0xFF10B981)

// ── Per-category product catalogue ────────────────────────────────────────────
private val categoryProducts: Map<String, List<Product>> = mapOf(

    "Home & Kitchen" to listOf(
        Product("Prestige", "Pressure Cooker 5L Aluminium", Color(0xFF9E9E9E), "🍲", 4.4, "8,210", 2499, 3499, 2199, 29, PriceBadge.BUY_NOW),
        Product("Samsung", "Microwave Oven Convection 23L", Color(0xFF37474F), "📡", 4.3, "5,431", 7999, 12999, 7299, 38, PriceBadge.BUY_NOW),
        Product("Philips", "Air Fryer HD9200 1400W Black", Color(0xFF263238), "🌀", 4.5, "14,200", 6999, 9999, 6499, 30, PriceBadge.BUY_NOW),
        Product("Bajaj", "Mixer Grinder 750W 3 Jars", Color(0xFFBDBDBD), "⚙️", 4.2, "12,340", 3299, 4999, 3099, 34, PriceBadge.MONITOR),
        Product("Milton", "Thermosteel Flip Lid Flask 1L", Color(0xFF1565C0), "🧴", 4.6, "22,890", 899, 1299, 849, 31, PriceBadge.BUY_NOW),
        Product("Wonderchef", "Granite Non-Stick Cookware Set 5pc", Color(0xFF6D4C41), "🍳", 4.3, "3,210", 5999, 8999, 5499, 33, PriceBadge.MONITOR),
        Product("Hawkins", "Futura Hard Anodised Fry Pan 26cm", Color(0xFF424242), "🥘", 4.4, "6,700", 1599, 2299, 1499, 30, PriceBadge.BUY_NOW),
        Product("Pigeon", "Gas Stove 3 Burner Glass Top", Color(0xFF212121), "🔥", 4.1, "4,890", 4199, 5999, 3899, 30, PriceBadge.WAIT)
    ),

    "Electronics" to listOf(
        Product("Samsung", "Galaxy S24 5G 8GB/256GB", Color(0xFF1A237E), "📱", 4.5, "32,100", 54999, 74999, 52999, 27, PriceBadge.BUY_NOW),
        Product("Apple", "AirPods Pro 2nd Gen with MagSafe", Color(0xFF37474F), "🎧", 4.7, "18,450", 19999, 26900, 19499, 26, PriceBadge.MONITOR),
        Product("Sony", "WH-1000XM5 Over-Ear Headphones", Color(0xFF212121), "🎵", 4.6, "9,870", 24999, 34990, 23999, 29, PriceBadge.BUY_NOW),
        Product("OnePlus", "Nord CE 3 5G 8GB/128GB", Color(0xFF880E4F), "📲", 4.3, "7,200", 19499, 25999, 18999, 25, PriceBadge.MONITOR),
        Product("Logitech", "MX Master 3S Wireless Mouse", Color(0xFF3E2723), "🖱️", 4.5, "11,300", 6499, 9995, 6199, 35, PriceBadge.BUY_NOW),
        Product("Dell", "27 Inch 4K UHD IPS Monitor", Color(0xFF1B5E20), "🖥️", 4.4, "4,560", 18999, 27990, 17999, 32, PriceBadge.BUY_NOW),
        Product("JBL", "Flip 6 Portable Bluetooth Speaker", Color(0xFFE65100), "📢", 4.5, "8,900", 8999, 12999, 8499, 31, PriceBadge.MONITOR),
        Product("Realme", "Buds Air 5 Pro ANC Earbuds", Color(0xFF006064), "🎶", 4.2, "5,100", 2999, 4999, 2799, 40, PriceBadge.BUY_NOW)
    ),

    "Fashion" to listOf(
        Product("Levi's", "511 Slim Fit Jeans Dark Wash", Color(0xFF1565C0), "👖", 4.4, "6,230", 2299, 3499, 2099, 34, PriceBadge.BUY_NOW),
        Product("Nike", "Air Force 1 '07 White Sneakers", Color(0xFFF5F5F5), "👟", 4.6, "14,500", 7495, 9995, 7195, 25, PriceBadge.MONITOR),
        Product("Adidas", "Essentials Track Jacket Men", Color(0xFF1A237E), "🧥", 4.3, "4,800", 3499, 4999, 3299, 30, PriceBadge.BUY_NOW),
        Product("H&M", "Floral Wrap Midi Dress Women", Color(0xFFE91E63), "👗", 4.2, "3,100", 1299, 1999, 1199, 35, PriceBadge.MONITOR),
        Product("Peter England", "Slim Fit Formal Shirt Light Blue", Color(0xFFBBDEFB), "👔", 4.3, "5,600", 849, 1499, 799, 43, PriceBadge.BUY_NOW),
        Product("Biba", "Printed Anarkali Salwar Suit", Color(0xFFFF8F00), "🥻", 4.5, "4,200", 1999, 2899, 1799, 31, PriceBadge.MONITOR),
        Product("Puma", "Tazon Running Shoes Men", Color(0xFF263238), "🏃", 4.3, "7,800", 2999, 4999, 2799, 40, PriceBadge.BUY_NOW),
        Product("Van Heusen", "Regular Fit Chino Trousers", Color(0xFF795548), "🩳", 4.2, "3,400", 1599, 2499, 1499, 36, PriceBadge.WAIT)
    ),

    "Books" to listOf(
        Product("James Clear", "Atomic Habits Paperback", Color(0xFFFFF9C4), "📗", 4.8, "42,100", 399, 799, 349, 50, PriceBadge.BUY_NOW),
        Product("Robert Kiyosaki", "Rich Dad Poor Dad New Cover", Color(0xFFFFECB3), "📙", 4.7, "31,200", 299, 499, 279, 40, PriceBadge.MONITOR),
        Product("Paulo Coelho", "The Alchemist 25th Anniversary", Color(0xFFE8F5E9), "📘", 4.7, "28,900", 199, 399, 179, 50, PriceBadge.BUY_NOW),
        Product("A.P.J. Abdul Kalam", "Wings of Fire Autobiography", Color(0xFFFFE9A3), "📕", 4.8, "24,500", 249, 399, 229, 38, PriceBadge.MONITOR),
        Product("Peter Thiel", "Zero to One Notes on Startups", Color(0xFFF3E5F5), "📓", 4.6, "11,300", 449, 699, 399, 36, PriceBadge.BUY_NOW),
        Product("Cal Newport", "Deep Work Rules for Success", Color(0xFFE0F7FA), "📒", 4.7, "9,870", 499, 799, 449, 38, PriceBadge.MONITOR),
        Product("Morgan Housel", "The Psychology of Money", Color(0xFFFBE9E7), "📔", 4.8, "19,200", 349, 599, 319, 42, PriceBadge.BUY_NOW),
        Product("Yuval Harari", "Sapiens A Brief History", Color(0xFFF1F8E9), "📚", 4.6, "15,400", 549, 899, 499, 39, PriceBadge.MONITOR)
    ),

    "Gaming" to listOf(
        Product("Sony", "PS5 DualSense Edge Wireless Controller", Color(0xFFF5F5F5), "🎮", 4.7, "8,430", 5499, 7490, 5199, 27, PriceBadge.BUY_NOW),
        Product("Cosmic Byte", "Equinox RGB Mechanical Keyboard", Color(0xFF212121), "⌨️", 4.4, "4,560", 2499, 3499, 2299, 29, PriceBadge.MONITOR),
        Product("Logitech", "G502 X Plus HERO 25K Gaming Mouse", Color(0xFF1A237E), "🖱️", 4.5, "5,100", 4299, 5995, 3999, 28, PriceBadge.BUY_NOW),
        Product("Razer", "Hammerhead HyperSpeed Earbuds", Color(0xFF1B5E20), "🎧", 4.3, "3,800", 3999, 5999, 3699, 33, PriceBadge.MONITOR),
        Product("Nintendo", "Mario Kart 8 Deluxe Switch Game", Color(0xFFFF5722), "🕹️", 4.8, "6,200", 4599, 5999, 4399, 23, PriceBadge.WAIT),
        Product("Green Soul", "Jupiter Pro Gaming Chair Ergonomic", Color(0xFF212121), "🪑", 4.2, "2,100", 8999, 13999, 8499, 36, PriceBadge.BUY_NOW),
        Product("Ant Esports", "GM690 Wireless Gaming Headset", Color(0xFF880E4F), "🎙️", 4.1, "3,400", 2499, 3999, 2299, 38, PriceBadge.MONITOR),
        Product("Redgear", "MW-400 Gaming Mousepad XXL RGB", Color(0xFF311B92), "🖼️", 4.3, "5,600", 1299, 1999, 1199, 35, PriceBadge.BUY_NOW)
    ),

    "Beauty" to listOf(
        Product("Lakme", "9 to 5 Weightless Mousse Foundation", Color(0xFFFFE0B2), "💄", 4.3, "9,870", 599, 899, 549, 33, PriceBadge.BUY_NOW),
        Product("Maybelline", "Lash Sensational Sky High Mascara", Color(0xFF212121), "👁️", 4.5, "12,400", 449, 699, 399, 36, PriceBadge.MONITOR),
        Product("The Ordinary", "Niacinamide 10% + Zinc 1% Serum 30ml", Color(0xFFF5F5F5), "💧", 4.7, "22,100", 699, 999, 649, 30, PriceBadge.BUY_NOW),
        Product("Biotique", "Sun Shield Sunflower SPF 50+ PA++", Color(0xFFFFEB3B), "☀️", 4.2, "6,300", 299, 449, 279, 33, PriceBadge.MONITOR),
        Product("Plum", "15% Vitamin C Face Serum 30ml", Color(0xFFFFF59D), "🍋", 4.6, "8,900", 799, 1199, 749, 33, PriceBadge.BUY_NOW),
        Product("Mamaearth", "Ubtan Face Wash 150ml Turmeric", Color(0xFFFFCC80), "🧴", 4.4, "14,500", 249, 399, 229, 38, PriceBadge.MONITOR),
        Product("Minimalist", "AHA 25% + BHA 2% Exfoliating Serum", Color(0xFFE8EAF6), "✨", 4.6, "10,200", 599, 849, 549, 29, PriceBadge.BUY_NOW),
        Product("Forest Essentials", "Facial Cleanser Kashmiri Saffron", Color(0xFFFFE082), "🌸", 4.5, "3,100", 1350, 1950, 1250, 31, PriceBadge.MONITOR)
    ),

    "Sports" to listOf(
        Product("Cosco", "Hurricane Football FIFA Approved", Color(0xFFFFFFFF), "⚽", 4.3, "3,200", 649, 999, 599, 35, PriceBadge.BUY_NOW),
        Product("Yonex", "Astrox 88D Pro Badminton Racket", Color(0xFF1A237E), "🏸", 4.5, "5,100", 1299, 1999, 1199, 35, PriceBadge.MONITOR),
        Product("Boldfit", "Resistance Bands Set 5 Levels", Color(0xFFE91E63), "🏋️", 4.4, "8,900", 499, 799, 459, 38, PriceBadge.BUY_NOW),
        Product("Nivia", "7 Star Cricket Bat English Willow", Color(0xFFD7CCC8), "🏏", 4.3, "4,560", 1899, 2999, 1799, 37, PriceBadge.MONITOR),
        Product("Adidas", "Response Super 2.0 Running Shoes", Color(0xFF37474F), "🏃", 4.5, "7,800", 3499, 4999, 3299, 30, PriceBadge.BUY_NOW),
        Product("GoodBuzz", "6mm Anti-Slip Yoga Mat with Strap", Color(0xFF4CAF50), "🧘", 4.4, "6,300", 799, 1299, 749, 38, PriceBadge.MONITOR),
        Product("Decathlon", "30L Hiking Backpack NH Arpenaz 300", Color(0xFF1565C0), "🎒", 4.3, "4,100", 1499, 2299, 1399, 35, PriceBadge.BUY_NOW),
        Product("Strauss", "Table Tennis Bat Set of 2 + 3 Balls", Color(0xFFEF5350), "🏓", 4.2, "3,400", 899, 1499, 849, 40, PriceBadge.WAIT)
    ),

    "Toys" to listOf(
        Product("LEGO", "Classic Creative Brick Box 10696", Color(0xFFFFD600), "🧩", 4.7, "9,870", 1499, 1999, 1399, 25, PriceBadge.BUY_NOW),
        Product("Mattel", "Barbie Dreamhouse with Accessories", Color(0xFFF48FB1), "🏠", 4.5, "4,320", 2999, 3999, 2799, 25, PriceBadge.MONITOR),
        Product("Hot Wheels", "Ultimate Garage Motorized Playset", Color(0xFFFF5722), "🚗", 4.6, "5,600", 799, 1199, 749, 33, PriceBadge.BUY_NOW),
        Product("Hasbro", "Rubik's Cube 3x3 Original Speed", Color(0xFFFFF176), "🎲", 4.5, "12,400", 299, 499, 279, 40, PriceBadge.MONITOR),
        Product("Webby", "Remote Control Racing Car 1:12 Scale", Color(0xFF1E88E5), "🏎️", 4.2, "3,100", 1299, 1999, 1199, 35, PriceBadge.BUY_NOW),
        Product("Play-Doh", "Ultimate Colour Collection 65 Cans", Color(0xFF4CAF50), "🎨", 4.6, "8,900", 449, 699, 399, 36, PriceBadge.MONITOR),
        Product("Funskool", "Pictionary Air Drawing Game Family", Color(0xFFAB47BC), "🖌️", 4.4, "3,400", 999, 1499, 899, 33, PriceBadge.BUY_NOW),
        Product("Fisher-Price", "Little People Farm Playset", Color(0xFF8BC34A), "🐄", 4.5, "2,100", 1199, 1799, 1099, 33, PriceBadge.WAIT)
    ),

    "Furniture" to listOf(
        Product("Durian", "Leatherette Sofa 3-Seater Dark Brown", Color(0xFF4E342E), "🛋️", 4.3, "1,230", 24999, 34999, 23999, 29, PriceBadge.MONITOR),
        Product("Wakefit", "Orthopedic Memory Foam Mattress Queen", Color(0xFFF5F5F5), "🛏️", 4.5, "8,900", 8999, 12999, 8499, 31, PriceBadge.BUY_NOW),
        Product("IKEA", "MICKE Desk with Integrated Storage White", Color(0xFFF5F5F5), "🖥️", 4.4, "4,560", 4999, 6999, 4699, 29, PriceBadge.MONITOR),
        Product("Nilkamal", "Ornate Plastic Arm Chair Weather Res", Color(0xFFFF9800), "🪑", 4.2, "3,200", 799, 1199, 749, 33, PriceBadge.BUY_NOW),
        Product("Godrej Interio", "Slimline Plus 3-Door Steel Almirah", Color(0xFF78909C), "🗄️", 4.3, "2,100", 9999, 14999, 9499, 33, PriceBadge.MONITOR),
        Product("Hometown", "Engineered Wood 5-Shelf Bookcase", Color(0xFFD7CCC8), "📚", 4.4, "1,890", 3499, 4999, 3299, 30, PriceBadge.BUY_NOW),
        Product("Comfort Zone", "Large Bean Bag with Beans Filled XL", Color(0xFF304FFE), "🪑", 4.2, "5,600", 1299, 1999, 1199, 35, PriceBadge.WAIT),
        Product("Pepperfry", "Folding Dining Table 4 Seater Teak", Color(0xFFA1887F), "🍽️", 4.3, "1,100", 5999, 8999, 5599, 33, PriceBadge.MONITOR)
    ),

    "Garden" to listOf(
        Product("Ugaoo", "Indoor Plant Combo Pack of 4 Air Pur", Color(0xFF43A047), "🌿", 4.6, "3,200", 699, 999, 649, 30, PriceBadge.BUY_NOW),
        Product("Kraft Seeds", "Complete Garden Tool Set 8 Pcs", Color(0xFF8D6E63), "🛠️", 4.4, "2,100", 999, 1499, 899, 33, PriceBadge.MONITOR),
        Product("Ugaoo", "Ceramic Flower Pot Set 6 Inch Pack 3", Color(0xFFFF7043), "🏺", 4.5, "4,560", 549, 849, 499, 35, PriceBadge.BUY_NOW),
        Product("Kraft Seeds", "Grow Bag Pack of 6 Fabric 12x12 Inch", Color(0xFF6D4C41), "🌱", 4.3, "3,400", 399, 599, 369, 33, PriceBadge.MONITOR),
        Product("Visko", "50m Heavy Duty Garden Hose Pipe Kit", Color(0xFF388E3C), "🚿", 4.2, "1,890", 799, 1199, 749, 33, PriceBadge.BUY_NOW),
        Product("Jivika", "Vermi Compost Organic Fertiliser 5kg", Color(0xFF795548), "🌾", 4.5, "2,100", 499, 749, 459, 33, PriceBadge.MONITOR),
        Product("Katyayani", "All Purpose Pesticide Spray 500ml", Color(0xFF558B2F), "🌺", 4.2, "3,100", 349, 549, 319, 36, PriceBadge.BUY_NOW),
        Product("Alampot", "Drip Irrigation Kit 50 Plants", Color(0xFF0288D1), "💧", 4.4, "1,200", 899, 1299, 849, 31, PriceBadge.WAIT)
    ),

    "Automotive" to listOf(
        Product("Autoform", "PU Leather Car Seat Cover Set Black", Color(0xFF212121), "🪑", 4.2, "3,200", 1299, 1999, 1199, 35, PriceBadge.BUY_NOW),
        Product("Viofo", "A119 Mini 2 Dashcam QHD 2K Sony", Color(0xFF37474F), "📷", 4.5, "4,560", 2499, 3499, 2299, 29, PriceBadge.MONITOR),
        Product("AGARO", "Supreme Car Vacuum Cleaner 4500Pa", Color(0xFF1565C0), "🌀", 4.4, "5,100", 1799, 2699, 1699, 33, PriceBadge.BUY_NOW),
        Product("Bergmann", "Typhoon Tyre Inflator 2.0 Digital", Color(0xFFFF5722), "⚙️", 4.3, "3,800", 2299, 3299, 2199, 30, PriceBadge.MONITOR),
        Product("AirBlue", "Car Perfume Diffuser Vent Clip Woody", Color(0xFF7E57C2), "🌸", 4.6, "8,900", 299, 499, 279, 40, PriceBadge.BUY_NOW),
        Product("Pyle", "Backup Camera Kit Waterproof 170 Deg", Color(0xFF424242), "📹", 4.2, "2,100", 1499, 2199, 1399, 32, PriceBadge.MONITOR),
        Product("Carmate", "Car Steering Lock Anti-Theft Heavy", Color(0xFFEF5350), "🔒", 4.4, "3,400", 699, 999, 649, 30, PriceBadge.BUY_NOW),
        Product("Motomax", "Car Polish Wax Cream Liquid 500ml", Color(0xFF546E7A), "✨", 4.3, "5,600", 399, 599, 369, 33, PriceBadge.WAIT)
    ),

    "Health" to listOf(
        Product("Omron", "HEM-7120 Automatic BP Monitor Upper", Color(0xFF1565C0), "🏥", 4.6, "18,900", 1499, 2199, 1399, 32, PriceBadge.BUY_NOW),
        Product("Dr. Trust", "Pulse Oximeter Fingertip Model 210", Color(0xFF37474F), "💊", 4.7, "22,100", 799, 1299, 749, 38, PriceBadge.MONITOR),
        Product("Accu-Chek", "Active Glucometer with 10 Strips", Color(0xFF1B5E20), "🩺", 4.5, "8,900", 999, 1499, 899, 33, PriceBadge.BUY_NOW),
        Product("MuscleBlaze", "Whey Protein Choco Fudge 1kg", Color(0xFF4E342E), "💪", 4.4, "5,600", 1299, 1999, 1199, 35, PriceBadge.MONITOR),
        Product("HealthKart", "Multivitamin with Minerals 60 Tabs", Color(0xFFFF8F00), "🌿", 4.3, "4,200", 449, 699, 399, 36, PriceBadge.BUY_NOW),
        Product("Rossmax", "Digital Thermometer Flexible Tip", Color(0xFFFFFFFF), "🌡️", 4.6, "9,870", 299, 449, 279, 33, PriceBadge.MONITOR),
        Product("Tata 1mg", "Omega 3 Fish Oil 1000mg 60 Softgels", Color(0xFFFFCC02), "🐟", 4.5, "7,200", 549, 849, 499, 35, PriceBadge.BUY_NOW),
        Product("Himalaya", "Cold Relief Syrup Herbal 100ml", Color(0xFF43A047), "🍀", 4.4, "5,100", 99, 149, 89, 34, PriceBadge.WAIT)
    )
)

// ── Helper to resolve category name (handles "\n" line-breaks) ────────────────
private fun resolveProducts(categoryName: String): List<Product> {
    val clean = categoryName.replace("\n", " ").trim()
    return categoryProducts.entries
        .firstOrNull { clean.contains(it.key, ignoreCase = true) || it.key.contains(clean, ignoreCase = true) }
        ?.value ?: categoryProducts["Home & Kitchen"]!!
}

// ── Filter labels ─────────────────────────────────────────────────────────────
private val filterLabels = listOf("Recommended", "Trending", "Flash Sale", "Discount %")

// ── Main composable ───────────────────────────────────────────────────────────
@androidx.compose.runtime.Composable
fun CategoryDetailScreen(category: CategoryItem, onBack: () -> Unit, onProductClick: (Product) -> Unit = {}) {
    val products = remember(category.name) { resolveProducts(category.name) }
    var activeFilter by remember { androidx.compose.runtime.mutableIntStateOf(3) }
    val cleanName = category.name.replace("\n", " ").trim()

    androidx.compose.foundation.layout.Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CdBg)
    ) {
        // ── Header ──────────────────────────────────────────────────────
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxWidth()
                .priceLensHeader()
                .padding(top = 14.dp, bottom = 16.dp)
        ) {
            // Navigation row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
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
                Text(
                    text = cleanName,
                    color = DeepBlue,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.36f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Search, contentDescription = "Search",
                        tint = DeepBlue, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.36f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = "Filter",
                        tint = DeepBlue, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Stats row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatPill("${products.size} Products")
                StatPill("12+ Brands")
                StatPill("100% AI Tracked")
            }
        }

        // ── Filter chips ─────────────────────────────────────────────────────
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(CdCard)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filterLabels.indices.toList()) { idx ->
                FilterChip(
                    label = filterLabels[idx],
                    active = activeFilter == idx,
                    onClick = { activeFilter = idx }
                )
            }
        }

        // ── Showing row ───────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CdCard)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Showing ${products.size} products · ${filterLabels[activeFilter]}",
                fontSize = 12.sp,
                color = CdTextMid,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEEEEEE))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .clickable { activeFilter = 0 }
            ) {
                Text("Clear ✕", fontSize = 11.sp, color = CdTextMid, fontWeight = FontWeight.Medium)
            }
        }

        // ── Product grid ──────────────────────────────────────────────────────
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            contentPadding = PaddingValues(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val rows = products.chunked(2)
            items(rows) { rowProducts ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowProducts.forEach { product ->
                        CategoryProductCard(
                            product  = product,
                            modifier = Modifier.weight(1f),
                            onClick  = { onProductClick(product) }
                        )
                    }
                    if (rowProducts.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

// ── Stats pill ────────────────────────────────────────────────────────────────
@androidx.compose.runtime.Composable
private fun StatPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.36f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text = text, color = DeepBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ── Filter chip ───────────────────────────────────────────────────────────────
@androidx.compose.runtime.Composable
private fun FilterChip(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (active) CdBlue else Color(0xFFF0F0F0))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            color = if (active) Color.White else CdTextMid
        )
    }
}

// ── Category product card ──────────────────────────────────────────────────────
@androidx.compose.runtime.Composable
private fun CategoryProductCard(product: Product, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    val inWishlist = AppState.isInWishlist(product)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CdCard)
            .clickable { onClick() }
    ) {
        androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxWidth()) {

            // Image area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(product.imageColor.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Text(product.imageEmoji, fontSize = 46.sp)

                // Discount badge
                if (product.discountPct > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CdDealRed)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("-${product.discountPct}%", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Heart button
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { AppState.toggleWishlist(product) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (inWishlist) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Wishlist",
                        tint = if (inWishlist) CdDealRed else CdTextMid,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            // Info
            androidx.compose.foundation.layout.Column(modifier = Modifier.padding(8.dp)) {
                Text(product.brand, fontSize = 10.sp, color = CdBlue, fontWeight = FontWeight.SemiBold)
                Text(
                    product.name,
                    fontSize = 11.sp,
                    color = CdTextDark,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Stars
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("★", fontSize = 10.sp, color = CdStar)
                    Text(
                        " ${product.rating} (${product.ratingCount})",
                        fontSize = 9.sp,
                        color = CdTextLight
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text("₹${product.price}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CdTextDark)
                Text("₹${product.originalPrice}", fontSize = 10.sp, color = CdTextLight,
                    textDecoration = TextDecoration.LineThrough)
                Text("AI: ₹${product.predictedPrice} predicted", fontSize = 9.sp, color = CdGreen)

                Spacer(modifier = Modifier.height(6.dp))

                // Badge pill
                if (product.badge != PriceBadge.NONE) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when (product.badge) {
                                    PriceBadge.BUY_NOW -> BadgeBuyNow
                                    PriceBadge.MONITOR -> BadgeMonitor
                                    PriceBadge.WAIT    -> BadgeWait
                                    else               -> CdTextLight
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = when (product.badge) {
                                PriceBadge.BUY_NOW -> "✓ Buy Now"
                                PriceBadge.MONITOR -> "◉ Monitor"
                                PriceBadge.WAIT    -> "⏳ Wait"
                                else               -> ""
                            },
                            color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Add to Cart
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CdOrange)
                        .clickable { AppState.addToCart(product) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Outlined.ShoppingCart, contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add to Cart", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
