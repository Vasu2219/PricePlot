package com.example.price_plot.data.model

import com.google.gson.annotations.SerializedName

// ── Auth ─────────────────────────────────────────────────────────────────────

data class LoginRequest(
    @SerializedName("email")    val email: String,
    @SerializedName("password") val password: String
)

data class RegisterRequest(
    @SerializedName("username") val username: String,
    @SerializedName("email")    val email: String,
    @SerializedName("password") val password: String
)

data class AuthResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data: AuthData?,
    @SerializedName("error")   val error: String? = null
)

data class AuthData(
    @SerializedName("user_id")    val userId: Int,
    @SerializedName("username")   val username: String,
    @SerializedName("email")      val email: String,
    @SerializedName("auth_token") val authToken: String
)

data class UpdateProfileRequest(
    @SerializedName("username") val username: String,
    @SerializedName("email")    val email: String
)

data class UpdateProfileResponse(
    @SerializedName("success")  val success: Boolean,
    @SerializedName("message")  val message: String? = null,
    @SerializedName("username") val username: String? = null,
    @SerializedName("email")    val email: String? = null,
    @SerializedName("error")    val error: String? = null
)

// ── Product fetch / price comparison ─────────────────────────────────────────

data class FetchProductRequest(
    @SerializedName("productUrl")    val productUrl: String,
    @SerializedName("forceRefresh")  val forceRefresh: Boolean = false
)

data class FetchProductResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data: FetchedProduct?,
    @SerializedName("error")   val error: String? = null
)

data class FetchedProduct(
    @SerializedName("productId")      val productId: Int,
    @SerializedName("productName")    val productName: String,
    @SerializedName("productImage")   val productImage: String?,
    @SerializedName("prices")         val prices: List<PlatformPrice>,
    @SerializedName("bestPrice")      val bestPrice: BestPrice?,
    @SerializedName("averagePrice")   val averagePrice: Double,
    @SerializedName("totalResults")   val totalResults: Int,
    @SerializedName("aiScore")        val aiScore: Int? = null,
    @SerializedName("aiLabel")        val aiLabel: String? = null,
    @SerializedName("recommendation") val recommendation: String? = null,
    @SerializedName("flashSavings")   val flashSavings: Double? = 0.0,
    @SerializedName("lastUpdated")    val lastUpdated: String,
    @SerializedName("fromCache")      val fromCache: Boolean
)

data class PlatformPrice(
    @SerializedName("platform")     val platform: String,
    @SerializedName("price")        val price: Double,
    @SerializedName("currency")     val currency: String,
    @SerializedName("availability") val availability: String,
    @SerializedName("link")         val link: String
)

data class BestPrice(
    @SerializedName("platform") val platform: String,
    @SerializedName("price")    val price: Double,
    @SerializedName("savings")  val savings: Double
)

// ── Flash deals ───────────────────────────────────────────────────────────────

data class FlashDealsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data: List<FlashDeal>?,
    @SerializedName("error")   val error: String? = null
)

data class FlashDeal(
    @SerializedName("deal_id")        val dealId: Int,
    @SerializedName("title")          val title: String,
    @SerializedName("emoji")          val emoji: String,
    @SerializedName("platform")       val platform: String,
    @SerializedName("price")          val price: Double,
    @SerializedName("original_price") val originalPrice: Double,
    @SerializedName("discount_pct")   val discountPct: Int,
    @SerializedName("deal_url")       val dealUrl: String?,
    @SerializedName("badge")          val badge: String
)

// ── Wishlist ─────────────────────────────────────────────────────────────────

data class WishlistResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data: List<WishlistItemApi>?,
    @SerializedName("error")   val error: String? = null
)

data class WishlistItemApi(
    @SerializedName("wishlist_id")        val wishlistId: Int,
    @SerializedName("product_id")         val productId: Int,
    @SerializedName("product_name")       val productName: String,
    @SerializedName("product_image_url")  val productImageUrl: String?,
    @SerializedName("current_price")      val currentPrice: Double?,
    @SerializedName("platform")           val platform: String?,
    @SerializedName("target_price")       val targetPrice: Double?,
    @SerializedName("alert_enabled")      val alertEnabled: Int,
    @SerializedName("original_url")       val originalUrl: String,
    @SerializedName("added_at")           val addedAt: String
)

// ── Cart ──────────────────────────────────────────────────────────────────────

data class CartResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data: List<CartItemApi>?,
    @SerializedName("error")   val error: String? = null
)

data class CartItemApi(
    @SerializedName("cart_id")           val cartId: Int,
    @SerializedName("product_id")        val productId: Int,
    @SerializedName("product_name")      val productName: String,
    @SerializedName("product_image_url") val productImageUrl: String?,
    @SerializedName("current_price")     val currentPrice: Double?,
    @SerializedName("platform")          val platform: String?,
    @SerializedName("quantity")          val quantity: Int,
    @SerializedName("added_at")          val addedAt: String
)

// ── Notifications ─────────────────────────────────────────────────────────────

data class NotificationsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data: List<NotificationApi>?,
    @SerializedName("error")   val error: String? = null
)

data class NotificationApi(
    @SerializedName("notification_id")   val notificationId: Int,
    @SerializedName("product_id")        val productId: Int,
    @SerializedName("product_name")      val productName: String,
    @SerializedName("product_image_url") val productImageUrl: String?,
    @SerializedName("message")           val message: String,
    @SerializedName("old_price")         val oldPrice: Double?,
    @SerializedName("new_price")         val newPrice: Double?,
    @SerializedName("is_read")           val isRead: Boolean,
    @SerializedName("created_at")        val createdAt: String
)

// ── Price check (WorkManager) ─────────────────────────────────────────────────

data class PriceCheckResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data: PriceCheckData?,
    @SerializedName("error")   val error: String? = null
)

data class PriceCheckData(
    @SerializedName("drops")   val drops: List<PriceDrop>,
    @SerializedName("checked") val checked: Int
)

data class PriceDrop(
    @SerializedName("product_id")   val productId: Int,
    @SerializedName("product_name") val productName: String,
    @SerializedName("old_price")    val oldPrice: Double,
    @SerializedName("new_price")    val newPrice: Double,
    @SerializedName("savings")      val savings: Double,
    @SerializedName("message")      val message: String
)

// ── Generic simple responses ──────────────────────────────────────────────────

data class ProductIdRequest(@SerializedName("product_id") val productId: Int)
data class CartUpdateRequest(
    @SerializedName("product_id") val productId: Int,
    @SerializedName("quantity")   val quantity: Int
)
data class AddWishlistRequest(
    @SerializedName("product_id")   val productId: Int,
    @SerializedName("target_price") val targetPrice: Double? = null
)
data class AddCartRequest(
    @SerializedName("product_id") val productId: Int,
    @SerializedName("quantity")   val quantity: Int = 1
)
data class BaseResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("error")   val error: String? = null
)
data class MarkReadRequest(@SerializedName("notification_id") val notificationId: Int? = null)

// ── Search history ────────────────────────────────────────────────────────────

data class SearchHistoryResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data")    val data: List<SearchHistoryItem>?,
    @SerializedName("error")   val error: String? = null
)

data class SearchHistoryItem(
    @SerializedName("history_id")        val historyId: Int,
    @SerializedName("searched_at")       val searchedAt: String,
    @SerializedName("product_id")        val productId: Int,
    @SerializedName("product_name")      val productName: String,
    @SerializedName("product_image_url") val productImageUrl: String?,
    @SerializedName("original_url")      val originalUrl: String,
    @SerializedName("prices")            val prices: List<SearchHistoryPrice>,
    @SerializedName("best_price")        val bestPrice: Double?,
    @SerializedName("best_platform")     val bestPlatform: String?
)

data class SearchHistoryPrice(
    @SerializedName("platform")     val platform: String,
    @SerializedName("price")        val price: Double,
    @SerializedName("currency")     val currency: String,
    @SerializedName("availability") val availability: String,
    @SerializedName("product_link") val productLink: String?
)

data class SaveHistoryRequest(@SerializedName("product_id") val productId: Int)
data class UpdateImageRequest(
    @SerializedName("product_id") val productId: Int,
    @SerializedName("image_url")  val imageUrl: String
)

data class UpdatePricesRequest(
    @SerializedName("product_id") val productId: Int,
    @SerializedName("prices")     val prices: List<PlatformPriceRequest>
)

data class PlatformPriceRequest(
    @SerializedName("platform")     val platform: String,
    @SerializedName("price")        val price: Double,
    @SerializedName("currency")     val currency: String,
    @SerializedName("availability") val availability: String,
    @SerializedName("link")         val link: String
)
