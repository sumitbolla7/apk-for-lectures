package com.paramediplus.app.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paramediplus.app.data.model.PurchaseRecord
import com.paramediplus.app.data.model.RazorpayOrder
import com.paramediplus.app.data.model.SubscriptionPlan
import com.paramediplus.app.data.repository.SubscriptionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SubscriptionUiState(
    val plans: List<SubscriptionPlan> = emptyList(),
    val activeSubscription: Triple<Boolean, Long, String> = Triple(false, 0L, ""),
    val purchases: List<PurchaseRecord> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val pendingOrder: RazorpayOrder? = null
)

class SubscriptionViewModel(private val repository: SubscriptionRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SubscriptionUiState())
    val uiState: StateFlow<SubscriptionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.subscriptionStatus.collect { status ->
                _uiState.update { it.copy(activeSubscription = status) }
            }
        }
        refreshData()
    }

    fun refreshData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val plans = repository.getPlans()
                val purchases = repository.getPurchases()
                repository.syncSubscription()
                _uiState.update { it.copy(plans = plans, purchases = purchases, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Failed to refresh data") }
            }
        }
    }

    fun startPurchase(planId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val order = repository.createOrder(planId)
                _uiState.update { it.copy(pendingOrder = order, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Checkout failed: ${e.message}") }
            }
        }
    }

    fun onPaymentSuccess(paymentId: String, orderId: String, signature: String, planId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, pendingOrder = null) }
            try {
                repository.verifyPayment(paymentId, orderId, signature, planId)
                refreshData()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Payment verification failed: ${e.message}") }
            }
        }
    }

    fun onPaymentError(code: Int, description: String) {
        _uiState.update { it.copy(pendingOrder = null, error = "Payment failed ($code): $description") }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
