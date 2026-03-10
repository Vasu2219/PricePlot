package com.example.price_plot.data.network

import com.example.price_plot.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── Auth ──────────────────────────────────────────────────────────────────
    @POST("api/auth/login.php")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/update_profile.php")
    suspend fun updateProfile(
        @Header("X-Auth-Token") token: String,
        @Body request: UpdateProfileRequest
    ): Response<UpdateProfileResponse>

    @POST("api/auth/register.php")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/logout.php")
    suspend fun logout(@Header("X-Auth-Token") token: String): Response<BaseResponse>

    // ── Products / Price scraping ─────────────────────────────────────────────
    @POST("api/products/fetch_product.php")
    suspend fun fetchProduct(
        @Header("X-Auth-Token") token: String,
        @Body request: FetchProductRequest
    ): Response<FetchProductResponse>

    @GET("api/products/price_history.php")
    suspend fun getPriceHistory(
        @Header("X-Auth-Token") token: String,
        @Query("product_id") productId: Int
    ): Response<BaseResponse>

    // ── Flash Deals ───────────────────────────────────────────────────────────
    @GET("api/flash_deals/get.php")
    suspend fun getFlashDeals(): Response<FlashDealsResponse>

    // ── Wishlist ──────────────────────────────────────────────────────────────
    @GET("api/wishlist/get.php")
    suspend fun getWishlist(@Header("X-Auth-Token") token: String): Response<WishlistResponse>

    @POST("api/wishlist/add.php")
    suspend fun addToWishlist(
        @Header("X-Auth-Token") token: String,
        @Body request: AddWishlistRequest
    ): Response<BaseResponse>

    @POST("api/wishlist/remove.php")
    suspend fun removeFromWishlist(
        @Header("X-Auth-Token") token: String,
        @Body request: ProductIdRequest
    ): Response<BaseResponse>

    // ── Cart ──────────────────────────────────────────────────────────────────
    @GET("api/cart/get.php")
    suspend fun getCart(@Header("X-Auth-Token") token: String): Response<CartResponse>

    @POST("api/cart/add.php")
    suspend fun addToCart(
        @Header("X-Auth-Token") token: String,
        @Body request: AddCartRequest
    ): Response<BaseResponse>

    @POST("api/cart/update.php")
    suspend fun updateCart(
        @Header("X-Auth-Token") token: String,
        @Body request: CartUpdateRequest
    ): Response<BaseResponse>

    @POST("api/cart/remove.php")
    suspend fun removeFromCart(
        @Header("X-Auth-Token") token: String,
        @Body request: ProductIdRequest
    ): Response<BaseResponse>

    // ── Notifications ─────────────────────────────────────────────────────────
    @GET("api/notifications/get.php")
    suspend fun getNotifications(
        @Header("X-Auth-Token") token: String
    ): Response<NotificationsResponse>

    @POST("api/notifications/mark_read.php")
    suspend fun markNotificationRead(
        @Header("X-Auth-Token") token: String,
        @Body request: MarkReadRequest
    ): Response<BaseResponse>

    // ── Price check (WorkManager) ─────────────────────────────────────────────
    @GET("api/price_check/check_prices.php")
    suspend fun checkPrices(
        @Header("X-Auth-Token") token: String
    ): Response<PriceCheckResponse>

    // ── Search history ────────────────────────────────────────────────────────
    @GET("api/search_history/get.php")
    suspend fun getSearchHistory(
        @Header("X-Auth-Token") token: String
    ): Response<SearchHistoryResponse>

    @POST("api/search_history/save.php")
    suspend fun saveSearchHistory(
        @Header("X-Auth-Token") token: String,
        @Body request: SaveHistoryRequest
    ): Response<BaseResponse>

    // ── Update product image (after background scraping) ──────────────────────
    @POST("api/products/update_image.php")
    suspend fun updateProductImage(
        @Header("X-Auth-Token") token: String,
        @Body request: UpdateImageRequest
    ): Response<BaseResponse>

    // ── Update platform prices (after background scraper merges results) ──────
    @POST("api/products/update_prices.php")
    suspend fun updatePrices(
        @Header("X-Auth-Token") token: String,
        @Body request: UpdatePricesRequest
    ): Response<BaseResponse>
}
