package com.example.price_plot.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.price_plot.FlashScraper
import com.example.price_plot.data.local.SessionManager
import com.example.price_plot.data.model.*
import com.example.price_plot.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelChildren

sealed class FetchState {
    object Idle    : FetchState()
    object Loading : FetchState()
    data class Success(val product: FetchedProduct) : FetchState()
    data class Error(val message: String) : FetchState()
}

class PriceViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application)
    private val api = RetrofitClient.api

    private val _fetchState = MutableStateFlow<FetchState>(FetchState.Idle)
    val fetchState: StateFlow<FetchState> = _fetchState

    // Persists across navigation so ProductFetchedScreen can read the result
    private val _lastFetchedProduct = MutableStateFlow<FetchedProduct?>(null)
    val lastFetchedProduct: StateFlow<FetchedProduct?> = _lastFetchedProduct

    private val _flashDeals = MutableStateFlow<List<FlashDeal>>(emptyList())
    val flashDeals: StateFlow<List<FlashDeal>> = _flashDeals

    /** True while Flash.co WebView scraper is running in the background */
    private val _flashLoading = MutableStateFlow(false)
    val flashLoading: StateFlow<Boolean> = _flashLoading

    private val _notifications = MutableStateFlow<List<NotificationApi>>(emptyList())
    val notifications: StateFlow<List<NotificationApi>> = _notifications

    private val _wishlist = MutableStateFlow<List<WishlistItemApi>>(emptyList())
    val wishlist: StateFlow<List<WishlistItemApi>> = _wishlist

    /** True while wishlist data is being loaded from the server */
    private val _wishlistLoading = MutableStateFlow(false)
    val wishlistLoading: StateFlow<Boolean> = _wishlistLoading

    private val _cart = MutableStateFlow<List<CartItemApi>>(emptyList())
    val cart: StateFlow<List<CartItemApi>> = _cart

    private val _searchHistory = MutableStateFlow<List<SearchHistoryItem>>(emptyList())
    val searchHistory: StateFlow<List<SearchHistoryItem>> = _searchHistory

    private val _actionResult = MutableStateFlow<String?>(null)
    val actionResult: StateFlow<String?> = _actionResult

    // ── User info (exposed from SessionManager) ───────────────────────────────
    val username       = sessionManager.username
    val email          = sessionManager.email
    val profilePicUri  = sessionManager.profilePicUri

    private val _updateProfileState = MutableStateFlow<String?>(null)
    val updateProfileState: StateFlow<String?> = _updateProfileState

    fun clearUpdateProfileState() { _updateProfileState.value = null }

    fun clearAccountData() {
        viewModelScope.coroutineContext.cancelChildren()
        _lastFetchedProduct.value = null
        _fetchState.value = FetchState.Idle
        _flashLoading.value = false
        _notifications.value = emptyList()
        _wishlist.value = emptyList()
        _wishlistLoading.value = false
        _cart.value = emptyList()
        _searchHistory.value = emptyList()
        _actionResult.value = null
        _updateProfileState.value = null
    }

    fun updateProfile(username: String, email: String) {
        viewModelScope.launch {
            val token = sessionManager.authToken.first() ?: return@launch
            try {
                val resp = api.updateProfile(token, UpdateProfileRequest(username, email))
                if (resp.isSuccessful && resp.body()?.success == true) {
                    val body = resp.body()!!
                    sessionManager.updateProfile(token, body.username!!, body.email!!)
                    _updateProfileState.value = "success"
                } else if (resp.code() == 409) {
                    _updateProfileState.value = "Another account uses that username or email. Try a different one."
                } else {
                    _updateProfileState.value = resp.body()?.error ?: "Update failed"
                }
            } catch (e: Exception) {
                _updateProfileState.value = "Error: ${e.message}"
            }
        }
    }

    fun saveProfilePicUri(uri: String) {
        viewModelScope.launch { sessionManager.saveProfilePic(uri) }
    }

    // ── Flash deals ───────────────────────────────────────────────────────────
    fun loadFlashDeals() {
        viewModelScope.launch {
            try {
                val resp = api.getFlashDeals()
                if (resp.isSuccessful) _flashDeals.value = resp.body()?.data ?: emptyList()
            } catch (_: Exception) {}
        }
    }

    // ── Fetch product from URL ────────────────────────────────────────────────
    fun fetchProduct(url: String, forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _fetchState.value = FetchState.Loading
            val token = sessionManager.authToken.first() ?: run {
                _fetchState.value = FetchState.Error("Not logged in")
                return@launch
            }
            try {
                val resp = api.fetchProduct(token, FetchProductRequest(url, forceRefresh))
                if (resp.isSuccessful) {
                    val body = resp.body()
                    if (body?.success == true && body.data != null) {
                        // Phase 1: show PHP results immediately so user sees something fast
                        _lastFetchedProduct.value = body.data
                        _fetchState.value = FetchState.Success(body.data)

                        // Save this search to history in the background
                        launch {
                            try {
                                api.saveSearchHistory(token, SaveHistoryRequest(body.data.productId))
                            } catch (_: Exception) {}
                        }

                        // Phase 2: run flash.co WebView scraper in background
                        // Update the displayed product when flash results arrive
                        _flashLoading.value = true
                        launch {
                            val (flashPrices, flashImage) = try {
                                FlashScraper.search(getApplication(), url)
                            } catch (_: Exception) {
                                Pair(emptyList(), null)
                            }
                            _flashLoading.value = false
                            if (flashPrices.isNotEmpty()) {
                                val merged = mergeWithFlash(body.data, flashPrices, flashImage)
                                _lastFetchedProduct.value = merged
                                _fetchState.value = FetchState.Success(merged)
                                // Persist merged prices to backend
                                try {
                                    val priceRequests = merged.prices.map { pp ->
                                        PlatformPriceRequest(
                                            platform     = pp.platform,
                                            price        = pp.price,
                                            currency     = pp.currency,
                                            availability = pp.availability,
                                            link         = pp.link
                                        )
                                    }
                                    api.updatePrices(token, UpdatePricesRequest(merged.productId, priceRequests))
                                } catch (_: Exception) {}
                                // If flash found an image that PHP missed, persist it
                                if (body.data.productImage.isNullOrBlank() && !merged.productImage.isNullOrBlank()) {
                                    try {
                                        api.updateProductImage(token,
                                            UpdateImageRequest(merged.productId, merged.productImage!!))
                                    } catch (_: Exception) {}
                                }
                            }
                        }
                    } else {
                        _fetchState.value = FetchState.Error(body?.error ?: "Failed to fetch product")
                    }
                } else {
                    val message = runCatching {
                        org.json.JSONObject(resp.errorBody()?.string().orEmpty()).optString("error")
                    }.getOrNull()
                    _fetchState.value = FetchState.Error(
                        message?.takeIf { it.isNotBlank() } ?: "Server error (${resp.code()})"
                    )
                }
            } catch (e: Exception) {
                _fetchState.value = FetchState.Error("Network error: ${e.message}")
            }
        }
    }

    /**
     * Merges flash.co store prices into the PHP-scraped [FetchedProduct].
     * Keeps the lowest price when the same platform appears in both sources.
     * Recomputes bestPrice, averagePrice, AI score, and recommendation.
     * Uses the Flash product image as a fallback if PHP didn't find one.
     */
    private fun mergeWithFlash(
        product: FetchedProduct,
        flashPrices: List<PlatformPrice>,
        flashImage: String?
    ): FetchedProduct {
        if (flashPrices.isEmpty()) return product

        // Build platform map from PHP results
        val map = LinkedHashMap<String, PlatformPrice>()
        for (p in product.prices) map[p.platform.lowercase()] = p

        // Layer in Flash results — keep cheapest per platform
        for (fp in flashPrices) {
            val key = fp.platform.lowercase()
            val existing = map[key]
            if (existing == null || fp.price < existing.price) map[key] = fp
        }

        val merged   = map.values.sortedBy { it.price }
        val minPrice = merged.first().price
        val maxPrice = merged.last().price
        val avgPrice = merged.sumOf { it.price } / merged.size
        val savings  = (maxPrice - minPrice).coerceAtLeast(0.0)

        // AI score — mirrors the PHP computation in fetch_product.php
        val count    = merged.size
        val variance = if (maxPrice > 0) (maxPrice - minPrice) / maxPrice else 0.0
        var score    = 65
        score += minOf(count * 5, 25)
        if (variance < 0.05) score += 5 else if (variance > 0.20) score -= 5
        if (count >= 3) score += 5
        score = score.coerceIn(60, 95)

        val label = when {
            score >= 85 -> "Highly Recommended"
            score >= 75 -> "Good Buy"
            else        -> "Fair Deal"
        }
        val rec = "Buy on ${merged.first().platform} — cheapest at " +
                  "\u20B9${String.format("%,.0f", minPrice)}. " +
                  "Compared across $count platform${if (count > 1) "s" else "."}"

        return product.copy(
            prices         = merged,
            bestPrice      = BestPrice(merged.first().platform, minPrice, savings),
            averagePrice   = avgPrice,
            totalResults   = merged.size,
            aiScore        = score,
            aiLabel        = label,
            recommendation = rec,
            flashSavings   = savings,
            productImage   = product.productImage.takeIf { !it.isNullOrBlank() } ?: flashImage
        )
    }

    fun resetFetchState() {
        _fetchState.value = FetchState.Idle
        _flashLoading.value = false
    }

    // ── Wishlist ──────────────────────────────────────────────────────────────
    fun loadWishlist() {
        viewModelScope.launch {
            val token = sessionManager.authToken.first() ?: return@launch
            _wishlistLoading.value = true
            try {
                val resp = api.getWishlist(token)
                if (resp.isSuccessful) _wishlist.value = resp.body()?.data ?: emptyList()
            } catch (e: Exception) {
                android.util.Log.e("PriceViewModel", "loadWishlist error", e)
            } finally {
                _wishlistLoading.value = false
            }
        }
    }

    fun addToWishlist(productId: Int, targetPrice: Double? = null) {
        viewModelScope.launch {
            val token = sessionManager.authToken.first() ?: return@launch
            try {
                val resp = api.addToWishlist(token, AddWishlistRequest(productId, targetPrice))
                if (resp.isSuccessful && resp.body()?.success == true) {
                    _actionResult.value = "Added to wishlist ✓"
                    loadWishlist()
                } else {
                    _actionResult.value = resp.body()?.error ?: "Failed"
                }
            } catch (e: Exception) {
                _actionResult.value = "Error: ${e.message}"
            }
        }
    }

    fun removeFromWishlist(productId: Int) {
        viewModelScope.launch {
            val token = sessionManager.authToken.first() ?: return@launch
            try {
                api.removeFromWishlist(token, ProductIdRequest(productId))
                loadWishlist()
            } catch (_: Exception) {}
        }
    }

    // ── Cart ──────────────────────────────────────────────────────────────────
    fun loadCart() {
        viewModelScope.launch {
            val token = sessionManager.authToken.first() ?: return@launch
            try {
                val resp = api.getCart(token)
                if (resp.isSuccessful) _cart.value = resp.body()?.data ?: emptyList()
            } catch (_: Exception) {}
        }
    }
    fun addToCart(productId: Int, quantity: Int = 1) {
        viewModelScope.launch {
            val token = sessionManager.authToken.first() ?: return@launch
            try {
                val resp = api.addToCart(token, AddCartRequest(productId, quantity))
                if (resp.isSuccessful && resp.body()?.success == true) {
                    _actionResult.value = "Added to cart ✓"
                    loadCart()
                } else {
                    _actionResult.value = resp.body()?.error ?: "Failed"
                }
            } catch (e: Exception) {
                _actionResult.value = "Error: ${e.message}"
            }
        }
    }

    fun removeFromCart(productId: Int) {
        viewModelScope.launch {
            val token = sessionManager.authToken.first() ?: return@launch
            try {
                api.removeFromCart(token, ProductIdRequest(productId))
                loadCart()
            } catch (_: Exception) {}
        }
    }

    fun clearActionResult() { _actionResult.value = null }

    // ── Notifications ─────────────────────────────────────────────────────────
    fun loadNotifications() {
        viewModelScope.launch {
            val token = sessionManager.authToken.first() ?: return@launch
            try {
                val resp = api.getNotifications(token)
                if (resp.isSuccessful) _notifications.value = resp.body()?.data ?: emptyList()
            } catch (_: Exception) {}
        }
    }

    fun markAllRead() {
        viewModelScope.launch {
            val token = sessionManager.authToken.first() ?: return@launch
            try {
                api.markNotificationRead(token, MarkReadRequest())
                loadNotifications()
            } catch (_: Exception) {}
        }
    }

    // ── Search history ───────────────────────────────────────────────────────
    fun loadSearchHistory() {
        viewModelScope.launch {
            val token = sessionManager.authToken.first() ?: return@launch
            try {
                val resp = api.getSearchHistory(token)
                if (resp.isSuccessful) _searchHistory.value = resp.body()?.data ?: emptyList()
            } catch (_: Exception) {}
        }
    }
}
