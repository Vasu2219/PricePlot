package com.example.price_plot

import com.example.price_plot.ui.theme.priceLensHeader
import com.example.price_plot.ui.theme.ContentBg
import com.example.price_plot.ui.theme.DeepBlue
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CatBg       = ContentBg
private val CatCardWhite = Color(0xFFFFFFFF)
private val CatTextDark  = DeepBlue
private val CatTextGray  = Color(0xFF6B7280)
private val CatBorderGray = Color(0xFFE5E7EB)
private val CatAiGreen   = Color(0xFF22C55E)
private val CatSearchFg  = Color(0xFF9CA3AF)

data class CategoryItem(
    val emoji: String,
    val name: String,
    val count: String,
    val bgColor: Color
)

private val allCategories = listOf(
    CategoryItem("🏠", "Home &\nKitchen",  "2,840 products", Color(0xFFFFF7ED)),
    CategoryItem("📱", "Electronics",      "5,120 products", Color(0xFFFFF3C9)),
    CategoryItem("👗", "Fashion",           "8,900 products", Color(0xFFFDF4FF)),
    CategoryItem("📚", "Books",             "12,450 products", Color(0xFFF0FDF4)),
    CategoryItem("🎮", "Gaming",            "1,390 products", Color(0xFFFFF3C9)),
    CategoryItem("💄", "Beauty",            "3,200 products", Color(0xFFFFF1F2)),
    CategoryItem("🏋️", "Sports",           "2,700 products", Color(0xFFFFFBEB)),
    CategoryItem("🧸", "Toys",              "1,500 products", Color(0xFFFFF7ED)),
    CategoryItem("🛋️", "Furniture",        "1,240 products", Color(0xFFF0F9FF)),
    CategoryItem("🌿", "Garden",            "890 products",   Color(0xFFF0FDF4)),
    CategoryItem("🚗", "Automotive",        "2,100 products", Color(0xFFFFF3C9)),
    CategoryItem("💊", "Health",            "3,400 products", Color(0xFFFFF1F2))
)

@Composable
fun CategoriesScreen(onCategoryClick: (CategoryItem) -> Unit = {}) {
    var query by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CatBg)
    ) {
        // ── Header ───────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .priceLensHeader()
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 16.dp)
        ) {
            Text(
                text = "All Categories",
                color = DeepBlue,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            // Search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🔍", fontSize = 15.sp, color = CatSearchFg)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (query.isEmpty()) "Search categories..." else query,
                    color = if (query.isEmpty()) CatSearchFg else CatTextDark,
                    fontSize = 14.sp
                )
            }
        }

        // ── 2-column grid of categories ───────────────────────────────────────
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val rows = allCategories.chunked(2)
            rows.forEach { pair ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { cat ->
                            CategoryGridCard(cat = cat, modifier = Modifier.weight(1f), onClick = { onCategoryClick(cat) })
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun CategoryGridCard(cat: CategoryItem, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CatCardWhite)
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon circle
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(cat.bgColor),
            contentAlignment = Alignment.Center
        ) {
            Text(cat.emoji, fontSize = 26.sp)
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = cat.name,
                color = CatTextDark,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 17.sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = cat.count,
                color = CatTextGray,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(5.dp))
            // AI Tracking label
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(CatAiGreen)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "AI Tracking",
                    color = CatAiGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
