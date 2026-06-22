package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.local.ShopDatabase
import com.example.data.models.*
import com.example.data.repository.ShopRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

class ShopViewModel(application: Application) : AndroidViewModel(application) {

    private val database = Room.databaseBuilder(
        application,
        ShopDatabase::class.java,
        "chal_pathao_db"
    ).fallbackToDestructiveMigration().build()

    private val repository = ShopRepository(database.shopDao())

    // UI States
    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<PlacedOrder>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Navigation State: "home", "categories", "cart", "track_order", "info"
    private val _currentScreen = MutableStateFlow("home")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Cart Drawer State
    private val _isCartDrawerOpen = MutableStateFlow(false)
    val isCartDrawerOpen: StateFlow<Boolean> = _isCartDrawerOpen.asStateFlow()

    fun openCartDrawer() {
        _isCartDrawerOpen.value = true
    }

    fun closeCartDrawer() {
        _isCartDrawerOpen.value = false
    }

    // Selected product for detailed modal or view
    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

    // Selected weight option for the detailed modal
    private val _selectedWeightOption = MutableStateFlow<WeightOption?>(null)
    val selectedWeightOption: StateFlow<WeightOption?> = _selectedWeightOption.asStateFlow()

    // Selected Category in the menu / categories tab
    private val _selectedCategory = MutableStateFlow("চাল")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Track order query and search state
    private val _trackOrderIdQuery = MutableStateFlow("")
    val trackOrderIdQuery: StateFlow<String> = _trackOrderIdQuery.asStateFlow()

    private val _trackedOrder = MutableStateFlow<PlacedOrder?>(null)
    val trackedOrder: StateFlow<PlacedOrder?> = _trackedOrder.asStateFlow()

    private val _trackError = MutableStateFlow<String?>(null)
    val trackError: StateFlow<String?> = _trackError.asStateFlow()

    // Checkout State
    private val _checkoutName = MutableStateFlow("")
    val checkoutName = _checkoutName.asStateFlow()

    private val _checkoutPhone = MutableStateFlow("")
    val checkoutPhone = _checkoutPhone.asStateFlow()

    private val _checkoutAddress = MutableStateFlow("")
    val checkoutAddress = _checkoutAddress.asStateFlow()

    private val _checkoutArea = MutableStateFlow("Inside Dhaka") // "Inside Dhaka" or "Outside Dhaka"
    val checkoutArea = _checkoutArea.asStateFlow()

    private val _checkoutPaymentMethod = MutableStateFlow("COD") // "COD", "bKash", "Nagad"
    val checkoutPaymentMethod = _checkoutPaymentMethod.asStateFlow()

    private val _isCheckingOut = MutableStateFlow(false)
    val isCheckingOut = _isCheckingOut.asStateFlow()

    private val _isPaymentProcessing = MutableStateFlow(false)
    val isPaymentProcessing = _isPaymentProcessing.asStateFlow()

    private val _lastPlacedOrderId = MutableStateFlow<String?>(null)
    val lastPlacedOrderId = _lastPlacedOrderId.asStateFlow()

    // Countdown state for Flash Sale (Ticks every second)
    private val _flashSaleTimeLeft = MutableStateFlow("00:00:00")
    val flashSaleTimeLeft: StateFlow<String> = _flashSaleTimeLeft.asStateFlow()

    init {
        startFlashSaleTimer()
    }

    // Navigation triggers
    fun navigateTo(screen: String) {
        _currentScreen.value = screen
        _selectedProduct.value = null
        _trackedOrder.value = null
        _trackError.value = null
        _isCartDrawerOpen.value = false
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectProduct(product: Product?) {
        _selectedProduct.value = product
        _selectedWeightOption.value = product?.options?.firstOrNull()
    }

    fun selectWeightOption(option: WeightOption) {
        _selectedWeightOption.value = option
    }

    // Cart actions
    fun addProductToCart(product: Product, option: WeightOption, quantity: Int) {
        viewModelScope.launch {
            val isFlash = product.isFlashSale
            val price = option.price
            val item = CartItem(
                productId = product.id,
                productName = product.name,
                category = product.category,
                weight = option.weight,
                pricePerUnit = price,
                quantity = quantity,
                imageResName = product.id
            )
            repository.addToCart(item)
            _selectedProduct.value = null // Close popup
            _isCartDrawerOpen.value = true // Open cart drawer automatically
        }
    }

    fun incrementCartItem(item: CartItem) {
        viewModelScope.launch {
            repository.incrementQuantity(item)
        }
    }

    fun decrementCartItem(item: CartItem) {
        viewModelScope.launch {
            repository.decrementQuantity(item)
        }
    }

    fun removeCartItem(itemId: Int) {
        viewModelScope.launch {
            repository.removeFromCart(itemId)
        }
    }

    // Checkout Fields update
    fun updateCheckoutFields(name: String, phone: String, address: String, area: String, payment: String) {
        _checkoutName.value = name
        _checkoutPhone.value = phone
        _checkoutAddress.value = address
        _checkoutArea.value = area
        _checkoutPaymentMethod.value = payment
    }

    // Flash Sale dynamic countdown calculations
    private fun startFlashSaleTimer() {
        viewModelScope.launch {
            while (true) {
                val cal = Calendar.getInstance()
                val hour = cal.get(Calendar.HOUR_OF_DAY)
                val min = cal.get(Calendar.MINUTE)
                val sec = cal.get(Calendar.SECOND)

                // Calculate hours/mins/secs left until end of day (or next 4 hours cycle)
                val remainingHours = 23 - hour
                val remainingMinutes = 59 - min
                val remainingSeconds = 59 - sec

                val hh = String.format("%02d", remainingHours)
                val mm = String.format("%02d", remainingMinutes)
                val ss = String.format("%02d", remainingSeconds)

                _flashSaleTimeLeft.value = "$hh:$mm:$ss"
                delay(1000)
            }
        }
    }

    // Order checkout and placement
    fun submitCheckout() {
        if (_checkoutName.value.isBlank() || _checkoutPhone.value.isBlank() || _checkoutAddress.value.isBlank()) {
            return
        }

        val items = cartItems.value
        if (items.isEmpty()) return

        _isCheckingOut.value = true

        viewModelScope.launch {
            // Simulate Payment process if bKash or Nagad
            if (_checkoutPaymentMethod.value == "bKash" || _checkoutPaymentMethod.value == "Nagad") {
                _isPaymentProcessing.value = true
                delay(2000) // simulated loading
                _isPaymentProcessing.value = false
            }

            val deliveryCharge = if (_checkoutArea.value == "Inside Dhaka") 70.0 else 130.0
            val subtotal = items.sumOf { it.totalPrice }
            val totalAmount = subtotal + deliveryCharge

            // Create clean summary
            val summary = items.joinToString("\n") {
                "${it.productName} (${it.weight}) x ${it.quantity} - ৳${it.totalPrice.toInt()}"
            }

            // Generate unique Bengali-themed Order ID
            val code = (1000..9999).random()
            val orderId = "CP-$code"

            val order = PlacedOrder(
                orderId = orderId,
                customerName = _checkoutName.value,
                customerPhone = _checkoutPhone.value,
                deliveryAddress = _checkoutAddress.value,
                deliveryArea = if (_checkoutArea.value == "Inside Dhaka") "ঢাকার ভেতরে" else "ঢাকার বাইরে",
                paymentMethod = if (_checkoutPaymentMethod.value == "COD") "ক্যাশ অন ডেলিভারি" else _checkoutPaymentMethod.value,
                itemsSummary = summary,
                totalAmount = totalAmount,
                deliveryCharge = deliveryCharge,
                status = "পেন্ডিং"
            )

            repository.placeOrder(order)
            repository.clearCart()

            // Update state
            _lastPlacedOrderId.value = orderId
            _isCheckingOut.value = false
            _currentScreen.value = "order_success"

            // Start order status updates loop to show real progression for testing!
            simulateOrderStatusProgress(orderId)
        }
    }

    private fun simulateOrderStatusProgress(orderId: String) {
        viewModelScope.launch {
            // Ticks: Pending -> Processing after 40s, Processing -> On the Way after 80s...
            // Let's speed this up for preview ease: 15s to Processing, 30s to Shipped, 45s to Delivered!
            delay(15000)
            repository.getOrderById(orderId)?.let { order ->
                repository.placeOrder(order.copy(status = "প্রসেসিং"))
            }
            delay(15000)
            repository.getOrderById(orderId)?.let { order ->
                repository.placeOrder(order.copy(status = "অন-দ্য-ওয়ে"))
            }
            delay(15000)
            repository.getOrderById(orderId)?.let { order ->
                repository.placeOrder(order.copy(status = "ডেলিভারি সম্পন্ন"))
            }
        }
    }

    fun updateTrackQuery(query: String) {
        _trackOrderIdQuery.value = query
    }

    fun trackOrder() {
        val q = _trackOrderIdQuery.value.trim().uppercase()
        if (q.isBlank()) return

        viewModelScope.launch {
            val order = repository.getOrderById(q)
            if (order != null) {
                _trackedOrder.value = order
                _trackError.value = null
            } else {
                _trackedOrder.value = null
                _trackError.value = "দুঃখিত, এই অর্ডার আইডিটি খুঁজে পাওয়া যায়নি!"
            }
        }
    }

    fun resetOrderSuccess() {
        _lastPlacedOrderId.value = null
        _checkoutName.value = ""
        _checkoutPhone.value = ""
        _checkoutAddress.value = ""
    }
}
