package com.example.price_plot

import androidx.compose.runtime.mutableStateListOf

// ── Cart item wraps a product + quantity ─────────────────────────────────────
data class CartItem(
    val product: Product,
    val quantity: Int = 1
)

// ── App-wide state singleton (Compose-observable) ────────────────────────────
object AppState {

    val cartItems     = mutableStateListOf<CartItem>()
    val wishlistItems = mutableStateListOf<Product>()

    private fun productKey(p: Product) = "${p.brand}||${p.name}"

    // ── Cart ────────────────────────────────────────────────────────────────
    fun addToCart(product: Product) {
        val idx = cartItems.indexOfFirst { productKey(it.product) == productKey(product) }
        if (idx >= 0) {
            cartItems[idx] = cartItems[idx].copy(quantity = cartItems[idx].quantity + 1)
        } else {
            cartItems.add(CartItem(product = product, quantity = 1))
        }
    }

    fun removeFromCart(product: Product) {
        cartItems.removeAll { productKey(it.product) == productKey(product) }
    }

    fun incrementQty(product: Product) {
        val idx = cartItems.indexOfFirst { productKey(it.product) == productKey(product) }
        if (idx >= 0) cartItems[idx] = cartItems[idx].copy(quantity = cartItems[idx].quantity + 1)
    }

    fun decrementQty(product: Product) {
        val idx = cartItems.indexOfFirst { productKey(it.product) == productKey(product) }
        if (idx >= 0) {
            if (cartItems[idx].quantity > 1) {
                cartItems[idx] = cartItems[idx].copy(quantity = cartItems[idx].quantity - 1)
            } else {
                cartItems.removeAt(idx)
            }
        }
    }

    // ── Wishlist ────────────────────────────────────────────────────────────
    fun toggleWishlist(product: Product) {
        val idx = wishlistItems.indexOfFirst { productKey(it) == productKey(product) }
        if (idx >= 0) wishlistItems.removeAt(idx) else wishlistItems.add(product)
    }

    fun isInWishlist(product: Product): Boolean =
        wishlistItems.any { productKey(it) == productKey(product) }

    // ── Computed totals ─────────────────────────────────────────────────────
    val cartTotal:         Int get() = cartItems.sumOf { it.product.price * it.quantity }
    val cartOriginalTotal: Int get() = cartItems.sumOf { it.product.originalPrice * it.quantity }
    val cartDiscount:      Int get() = cartOriginalTotal - cartTotal
}
