package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.data.CartItem
import com.example.data.PaymentMethod
import com.example.data.Product
import com.example.data.ProductCategory
import com.example.data.StoreCatalog
import com.example.data.StoreTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

data class KiranaUiState(
    val selectedTab: StoreTab = StoreTab.PRODUCTS,
    val searchQuery: String = "",
    val selectedCategory: ProductCategory = ProductCategory.ALL,
    val products: List<Product> = StoreCatalog.products,
    val cartQuantities: Map<String, Int> = emptyMap(),
    val customerName: String = "",
    val customerPhone: String = "",
    val customerAddress: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.COD,
    val nameError: String? = null,
    val phoneError: String? = null,
    val addressError: String? = null,
    val shopWhatsAppNumber: String = "",
    val shopUpiId: String = "",
    val showShopSettingsDialog: Boolean = false,
) {
    val filteredProducts: List<Product>
        get() {
            val q = searchQuery.trim().lowercase()
            return products.filter { product ->
                val matchesCategory =
                    selectedCategory == ProductCategory.ALL || product.category == selectedCategory
                val matchesQuery = q.isEmpty() ||
                    product.name.lowercase().contains(q) ||
                    product.englishHint.lowercase().contains(q)
                matchesCategory && matchesQuery
            }
        }

    val cartItems: List<CartItem>
        get() = cartQuantities.entries.mapNotNull { (productId, qty) ->
            if (qty <= 0) return@mapNotNull null
            products.find { it.id == productId }?.let { CartItem(it, qty) }
        }

    val totalItemCount: Int
        get() = cartQuantities.values.sum()

    val cartTotal: Int
        get() = cartItems.sumOf { it.subtotal }

    val hasValidWhatsAppNumber: Boolean
        get() = shopWhatsAppNumber.filter { it.isDigit() }.length in 10..13
}

class KiranaViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        KiranaUiState(
            shopWhatsAppNumber = prefs.getString(KEY_WHATSAPP_NUMBER, "") ?: "",
            shopUpiId = prefs.getString(KEY_UPI_ID, "") ?: "",
        )
    )
    val uiState: StateFlow<KiranaUiState> = _uiState.asStateFlow()

    fun selectTab(tab: StoreTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: ProductCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun addToCart(productId: String) {
        _uiState.update { state ->
            val updated = state.cartQuantities.toMutableMap()
            updated[productId] = (updated[productId] ?: 0) + 1
            state.copy(cartQuantities = updated)
        }
    }

    fun changeQuantity(productId: String, delta: Int) {
        _uiState.update { state ->
            val updated = state.cartQuantities.toMutableMap()
            val next = (updated[productId] ?: 0) + delta
            if (next <= 0) {
                updated.remove(productId)
            } else {
                updated[productId] = next
            }
            state.copy(cartQuantities = updated)
        }
    }

    fun removeFromCart(productId: String) {
        _uiState.update { state ->
            val updated = state.cartQuantities.toMutableMap()
            updated.remove(productId)
            state.copy(cartQuantities = updated)
        }
    }

    fun clearCart() {
        _uiState.update { it.copy(cartQuantities = emptyMap()) }
    }

    fun updateCustomerName(value: String) {
        _uiState.update { it.copy(customerName = value, nameError = null) }
    }

    fun updateCustomerPhone(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(customerPhone = digitsOnly, phoneError = null) }
    }

    fun updateCustomerAddress(value: String) {
        _uiState.update { it.copy(customerAddress = value, addressError = null) }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun openShopSettings() {
        _uiState.update { it.copy(showShopSettingsDialog = true) }
    }

    fun dismissShopSettings() {
        _uiState.update { it.copy(showShopSettingsDialog = false) }
    }

    fun saveShopSettings(whatsAppNumber: String, upiId: String) {
        val normalized = normalizePhoneForWhatsApp(whatsAppNumber)
        val cleanUpi = upiId.trim()
        prefs.edit()
            .putString(KEY_WHATSAPP_NUMBER, normalized)
            .putString(KEY_UPI_ID, cleanUpi)
            .apply()
        _uiState.update {
            it.copy(
                shopWhatsAppNumber = normalized,
                shopUpiId = cleanUpi,
                showShopSettingsDialog = false,
            )
        }
    }

    fun validateOrderForm(): ValidationResult {
        val state = _uiState.value
        if (state.cartItems.isEmpty()) {
            return ValidationResult.EmptyCart
        }

        val nameErr = if (state.customerName.trim().isEmpty()) {
            "कृपया अपना नाम लिखें।"
        } else null

        val phoneErr = if (!state.customerPhone.matches(Regex("^[0-9]{10}$"))) {
            "कृपया 10 अंकों का सही मोबाइल नंबर डालें।"
        } else null

        val addressErr = if (state.customerAddress.trim().isEmpty()) {
            "कृपया पूरा पता / गाँव लिखें।"
        } else null

        if (nameErr != null || phoneErr != null || addressErr != null) {
            _uiState.update {
                it.copy(
                    nameError = nameErr,
                    phoneError = phoneErr,
                    addressError = addressErr,
                )
            }
            return ValidationResult.InvalidFields
        }

        if (!state.hasValidWhatsAppNumber) {
            return ValidationResult.MissingShopNumber
        }

        return ValidationResult.Ready(buildWhatsAppUrl(state))
    }

    fun buildPlainOrderMessage(state: KiranaUiState = _uiState.value): String {
        val lines = state.cartItems.joinToString("\n") { item ->
            "${item.product.name} x ${item.quantity} = ₹${item.subtotal}"
        }
        val upiLine = if (state.paymentMethod.isUpi && state.shopUpiId.isNotBlank()) {
            "\nUPI ID: ${state.shopUpiId}"
        } else ""
        return buildString {
            appendLine("नया ऑर्डर - Mohit Kirana Store")
            appendLine("नाम: ${state.customerName.trim()}")
            appendLine("मोबाइल: ${state.customerPhone.trim()}")
            appendLine("पता: ${state.customerAddress.trim()}")
            appendLine("पेमेंट: ${state.paymentMethod.label}$upiLine")
            appendLine("सामान:")
            appendLine(lines)
            append("कुल: ₹${state.cartTotal}")
        }
    }

    private fun buildWhatsAppUrl(state: KiranaUiState): String {
        val encoded = URLEncoder.encode(buildPlainOrderMessage(state), StandardCharsets.UTF_8.toString())
            .replace("+", "%20")
        val targetNumber = normalizePhoneForWhatsApp(state.shopWhatsAppNumber)
        return "https://wa.me/$targetNumber?text=$encoded"
    }

    private fun normalizePhoneForWhatsApp(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.length == 10 -> "91$digits"
            digits.length > 10 -> digits.take(13)
            else -> digits
        }
    }

    sealed class ValidationResult {
        data object EmptyCart : ValidationResult()
        data object InvalidFields : ValidationResult()
        data object MissingShopNumber : ValidationResult()
        data class Ready(val whatsAppUrl: String) : ValidationResult()
    }

    companion object {
        private const val PREFS_NAME = "mohit_kirana_prefs"
        private const val KEY_WHATSAPP_NUMBER = "shop_whatsapp_number"
        private const val KEY_UPI_ID = "shop_upi_id"
    }
}
