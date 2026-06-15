package com.paramediplus.app.data.repository

import android.content.Context
import com.paramediplus.app.data.local.SessionStore
import com.paramediplus.app.data.model.*
import com.paramediplus.app.data.network.ApiService
import com.paramediplus.app.data.network.PlanDto
import com.paramediplus.app.data.network.PurchaseDto
import com.paramediplus.app.workers.SubscriptionExpiryWorker
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class SubscriptionRepository(
    private val api: ApiService,
    private val sessionStore: SessionStore,
    private val context: Context
) {
    val subscriptionStatus: Flow<Triple<Boolean, Long, String>> = sessionStore.subscriptionFlow

    suspend fun getPlans(): List<SubscriptionPlan> {
        return api.plans().map { it.toDomain() }
    }

    suspend fun createOrder(planId: String): RazorpayOrder {
        val res = api.checkout(mapOf("plan_id" to planId))
        return RazorpayOrder(
            id = res["id"] as String,
            amount = (res["amount"] as Number).toInt(),
            currency = res["currency"] as String
        )
    }

    suspend fun verifyPayment(paymentId: String, orderId: String, signature: String, planId: String) {
        api.confirmPayment(mapOf(
            "razorpay_payment_id" to paymentId,
            "razorpay_order_id" to orderId,
            "razorpay_signature" to signature,
            "plan_id" to planId
        ))
        syncSubscription()
    }

    suspend fun syncSubscription() {
        val res = api.activeSubscription()
        val isActive = res["isActive"] as? Boolean ?: false
        val expiry = (res["expiryDate"] as? Number)?.toLong() ?: 0L
        val plan = res["planName"] as? String ?: ""
        sessionStore.saveSubscription(isActive, expiry, plan)
        if (isActive && expiry > 0) {
            SubscriptionExpiryWorker.schedule(context, expiry)
        }
    }

    suspend fun getPurchases(): List<PurchaseRecord> {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        return api.purchases().map { it.toDomain(dateFormat) }
    }

    private fun PlanDto.toDomain() = SubscriptionPlan(
        id = id.toString(),
        name = name,
        price = price_paise / 100.0,
        durationMonths = duration_months,
        isRecommended = duration_months == 12,
        savingsText = if (duration_months == 12) "Save 40%" else if (duration_months == 6) "Save 20%" else null
    )

    private fun PurchaseDto.toDomain(df: SimpleDateFormat) = PurchaseRecord(
        id = id.toString(),
        planName = plan_name ?: "Subscription",
        date = try { df.parse(created_at ?: "")?.time ?: 0L } catch (e: Exception) { 0L },
        amount = (amount_paise ?: 0) / 100.0,
        status = status?.uppercase() ?: "UNKNOWN"
    )
}
