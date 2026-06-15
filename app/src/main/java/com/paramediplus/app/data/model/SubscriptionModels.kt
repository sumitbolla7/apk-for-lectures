package com.paramediplus.app.data.model

import com.google.gson.annotations.SerializedName
import java.util.Date

data class SubscriptionPlan(
    val id: String,
    val name: String,
    val price: Double,
    val durationMonths: Int,
    val savingsText: String? = null,
    val isRecommended: Boolean = false
)

data class SubscriptionStatus(
    val isActive: Boolean,
    val planName: String?,
    val expiryDate: Long?,
    val autoRenew: Boolean = false
)

data class PurchaseRecord(
    val id: String,
    val planName: String,
    val date: Long,
    val amount: Double,
    val status: String // "SUCCESS", "FAILED"
)

data class RazorpayOrder(
    val id: String,
    val amount: Int,
    val currency: String
)

data class PaymentVerificationRequest(
    @SerializedName("razorpay_order_id") val orderId: String,
    @SerializedName("razorpay_payment_id") val paymentId: String,
    @SerializedName("razorpay_signature") val signature: String,
    val planId: String
)
