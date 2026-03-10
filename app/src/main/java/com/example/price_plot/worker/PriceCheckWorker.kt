package com.example.price_plot.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.price_plot.data.local.SessionManager
import com.example.price_plot.data.network.RetrofitClient
import kotlinx.coroutines.flow.first

/**
 * Runs once per day via WorkManager.
 * Calls PHP check_prices.php → fires local push notifications for each price drop.
 */
class PriceCheckWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val sessionManager = SessionManager(applicationContext)
        val token = sessionManager.authToken.first() ?: return Result.success() // not logged in — skip silently

        return try {
            val response = RetrofitClient.api.checkPrices(token)
            if (response.isSuccessful) {
                val drops = response.body()?.data?.drops ?: emptyList()
                drops.forEachIndexed { index, drop ->
                    NotificationHelper.showPriceDropNotification(
                        context       = applicationContext,
                        notificationId = 1000 + index,
                        productName   = drop.productName,
                        oldPrice      = drop.oldPrice,
                        newPrice      = drop.newPrice,
                        savings       = drop.savings
                    )
                }
                Result.success()
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
