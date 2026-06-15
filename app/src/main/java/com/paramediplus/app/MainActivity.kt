package com.paramediplus.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModelProvider
import com.paramediplus.app.data.network.ApiClient
import com.paramediplus.app.data.repository.SubscriptionRepository
import com.paramediplus.app.ui.navigation.ParamediPlusNavHost
import com.paramediplus.app.ui.theme.ParamediPlusTheme
import com.paramediplus.app.ui.viewmodels.SubscriptionViewModel
import com.paramediplus.app.ui.viewmodels.SubscriptionViewModelFactory
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import org.json.JSONObject

class MainActivity : ComponentActivity(), PaymentResultWithDataListener {
    private lateinit var subscriptionViewModel: SubscriptionViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val app = application as ParamediPlusApp
        val repository = SubscriptionRepository(ApiClient.api, app.sessionStore, app)
        subscriptionViewModel = ViewModelProvider(this, SubscriptionViewModelFactory(repository))[SubscriptionViewModel::class.java]

        Checkout.preload(applicationContext)

        setContent {
            ParamediPlusTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
                    ParamediPlusNavHost(subscriptionViewModel)
                }
            }
        }
    }

    fun startPayment(orderId: String, amount: Int) {
        val checkout = Checkout()
        checkout.setKeyID("rzp_test_YOUR_KEY_HERE") // Replace with actual key
        try {
            val options = JSONObject().apply {
                put("name", "Paramedi Plus")
                put("description", "Subscription Purchase")
                put("order_id", orderId)
                put("theme.color", "#1A73E8")
                put("currency", "INR")
                put("amount", amount)
                put("prefill.email", "user@example.com")
                put("prefill.contact", "9999999999")
            }
            checkout.open(this, options)
        } catch (e: Exception) {
            Toast.makeText(this, "Error in payment: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        val orderId = paymentData?.orderId ?: ""
        val signature = paymentData?.signature ?: ""
        val planId = "plan_id_here" // Need to pass this from ViewModel state
        subscriptionViewModel.onPaymentSuccess(razorpayPaymentId ?: "", orderId, signature, planId)
    }

    override fun onPaymentError(code: Int, response: String?, paymentData: PaymentData?) {
        subscriptionViewModel.onPaymentError(code, response ?: "Unknown error")
    }
}
