package com.example.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemePreset
import com.example.data.model.MenuItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderItem
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.PlanConfig
import com.example.data.model.PlanType
import com.example.data.model.RestaurantProfile
import com.example.data.model.TableQrEntity
import com.example.data.repository.SrgoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

enum class ViewMode { OWNER, CUSTOMER }

enum class OwnerTab(val title: String) {
    ORDERS("Orders"),
    MENU("Menu"),
    QR_UPI("QR & UPI"),
    PAYMENTS("Payments"),
    ACCOUNT("Account")
}

enum class OrderFilter(val label: String) {
    ALL("All"),
    NEW("New"),
    PREPARING("Preparing"),
    COMPLETED("Completed")
}

enum class OtpPurpose {
    LOGIN,
    RESET_PASSWORD
}

@Immutable
data class OtpSession(
    val mobile: String,
    val code: String,
    val purpose: OtpPurpose,
    val expiresAtEpoch: Long
)

@Immutable
data class SrgoUiState(
    val isReady: Boolean = false,
    val viewMode: ViewMode = ViewMode.OWNER,
    val activeTable: String = "Table 1",
    val profile: RestaurantProfile = RestaurantProfile(),
    val planConfig: PlanConfig = PlanConfig(),
    val appTheme: AppThemePreset = AppThemePreset.SAFFRON_LIGHT,
    val appLanguage: AppLanguage = AppLanguage.HINDI,
    val menuItems: List<MenuItemEntity> = emptyList(),
    val orders: List<OrderEntity> = emptyList(),
    val tableQrCodes: List<TableQrEntity> = emptyList(),
    val ownerTab: OwnerTab = OwnerTab.ORDERS,
    val orderSearch: String = "",
    val orderFilter: OrderFilter = OrderFilter.ALL,
    val cart: Map<Long, Int> = emptyMap(),
    val lastSuccessOrder: OrderEntity? = null,
    val otpSession: OtpSession? = null,
    internal val precomputedActiveOrderCount: Int? = null,
    internal val precomputedTotalPaidAmount: Int? = null,
    internal val precomputedTotalPendingAmount: Int? = null,
    internal val precomputedFilteredOrders: List<OrderEntity>? = null,
    internal val precomputedCartItems: List<OrderItem>? = null,
    internal val precomputedCartTotal: Int? = null
) {
    val activeOrderCount: Int
        get() = precomputedActiveOrderCount ?: orders.count { it.status != OrderStatus.COMPLETED }

    val totalPaidAmount: Int
        get() = precomputedTotalPaidAmount
            ?: orders.filter { it.paymentStatus == PaymentStatus.PAID }.sumOf { it.grandTotal }

    val totalPendingAmount: Int
        get() = precomputedTotalPendingAmount
            ?: orders.filter { it.paymentStatus == PaymentStatus.PENDING }.sumOf { it.grandTotal }

    val filteredOrders: List<OrderEntity>
        get() = precomputedFilteredOrders ?: computeFilteredOrders(orders, orderSearch, orderFilter)

    val cartItems: List<OrderItem>
        get() = precomputedCartItems ?: computeCartItems(menuItems, cart)

    val cartTotal: Int
        get() = precomputedCartTotal ?: cartItems.sumOf { it.price * it.quantity }

    companion object {
        internal fun computeFilteredOrders(
            orders: List<OrderEntity>,
            orderSearch: String,
            orderFilter: OrderFilter
        ): List<OrderEntity> {
            val query = orderSearch.trim().lowercase(Locale.getDefault())
            return orders.filter { order ->
                val matchesStatus = when (orderFilter) {
                    OrderFilter.ALL -> true
                    OrderFilter.NEW -> order.status == OrderStatus.NEW
                    OrderFilter.PREPARING -> order.status == OrderStatus.PREPARING
                    OrderFilter.COMPLETED -> order.status == OrderStatus.COMPLETED
                }
                val matchesQuery = query.isEmpty() ||
                    order.id.lowercase(Locale.getDefault()).contains(query) ||
                    order.tableName.lowercase(Locale.getDefault()).contains(query) ||
                    order.customerName.lowercase(Locale.getDefault()).contains(query)
                matchesStatus && matchesQuery
            }
        }

        internal fun computeCartItems(
            menuItems: List<MenuItemEntity>,
            cart: Map<Long, Int>
        ): List<OrderItem> {
            if (cart.isEmpty()) return emptyList()
            return menuItems
                .filter { it.available && (cart[it.id] ?: 0) > 0 }
                .map { item ->
                    OrderItem(
                        id = item.id,
                        name = item.name,
                        price = item.price,
                        quantity = cart[item.id] ?: 0
                    )
                }
        }
    }
}

class SrgoViewModel(private val repository: SrgoRepository) : ViewModel() {

    private val viewModeFlow = MutableStateFlow(ViewMode.OWNER)
    private val activeTableFlow = MutableStateFlow("Table 1")
    private val ownerTabFlow = MutableStateFlow(OwnerTab.ORDERS)
    private val orderSearchFlow = MutableStateFlow("")
    private val orderFilterFlow = MutableStateFlow(OrderFilter.ALL)
    private val cartFlow = MutableStateFlow<Map<Long, Int>>(emptyMap())
    private val lastPlacedOrderIdFlow = MutableStateFlow<String?>(null)
    private val otpSessionFlow = MutableStateFlow<OtpSession?>(null)
    private val isReadyFlow = MutableStateFlow(false)

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessages = _toastMessages.asSharedFlow()

    val uiState: StateFlow<SrgoUiState> = combine(
        isReadyFlow,
        viewModeFlow,
        activeTableFlow,
        repository.restaurantProfile,
        repository.planConfig,
        repository.appTheme,
        repository.appLanguage,
        repository.menuItems,
        repository.orders,
        repository.tableQrCodes,
        ownerTabFlow,
        orderSearchFlow,
        orderFilterFlow,
        cartFlow,
        lastPlacedOrderIdFlow,
        otpSessionFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val menuItems = values[7] as List<MenuItemEntity>
        @Suppress("UNCHECKED_CAST")
        val allOrders = values[8] as List<OrderEntity>
        @Suppress("UNCHECKED_CAST")
        val tableQrCodes = values[9] as List<TableQrEntity>
        val orderSearch = values[11] as String
        val orderFilter = values[12] as OrderFilter
        @Suppress("UNCHECKED_CAST")
        val cart = values[13] as Map<Long, Int>
        val lastOrderId = values[14] as String?
        val otpSession = values[15] as OtpSession?

        var activeCount = 0
        var paidAmount = 0
        var pendingAmount = 0
        var lastSuccess: OrderEntity? = null
        for (order in allOrders) {
            if (order.status != OrderStatus.COMPLETED) {
                activeCount++
            }
            if (order.paymentStatus == PaymentStatus.PAID) {
                paidAmount += order.grandTotal
            } else {
                pendingAmount += order.grandTotal
            }
            if (lastOrderId != null && lastSuccess == null && order.id == lastOrderId) {
                lastSuccess = order
            }
        }
        val filtered = SrgoUiState.computeFilteredOrders(allOrders, orderSearch, orderFilter)
        val cartItems = SrgoUiState.computeCartItems(menuItems, cart)
        val cartTotal = cartItems.sumOf { it.price * it.quantity }

        SrgoUiState(
            isReady = values[0] as Boolean,
            viewMode = values[1] as ViewMode,
            activeTable = values[2] as String,
            profile = values[3] as RestaurantProfile,
            planConfig = values[4] as PlanConfig,
            appTheme = values[5] as AppThemePreset,
            appLanguage = values[6] as AppLanguage,
            menuItems = menuItems,
            orders = allOrders,
            tableQrCodes = tableQrCodes,
            ownerTab = values[10] as OwnerTab,
            orderSearch = orderSearch,
            orderFilter = orderFilter,
            cart = cart,
            lastSuccessOrder = lastSuccess,
            otpSession = otpSession,
            precomputedActiveOrderCount = activeCount,
            precomputedTotalPaidAmount = paidAmount,
            precomputedTotalPendingAmount = pendingAmount,
            precomputedFilteredOrders = filtered,
            precomputedCartItems = cartItems,
            precomputedCartTotal = cartTotal
        )
    }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SrgoUiState()
        )

    init {
        viewModelScope.launch {
            coroutineScope {
                launch { repository.ensureDefaultMenuSeeded() }
                launch { repository.ensureDefaultTableQrsSeeded() }
            }
            isReadyFlow.value = true
        }
    }

    fun emitToast(message: String) {
        _toastMessages.tryEmit(message)
    }

    fun openCustomerViewForTable(table: String) {
        activeTableFlow.value = table.trim().ifEmpty { "Table 1" }
        lastPlacedOrderIdFlow.value = null
        viewModeFlow.value = ViewMode.CUSTOMER
    }

    fun switchToOwnerView() {
        lastPlacedOrderIdFlow.value = null
        viewModeFlow.value = ViewMode.OWNER
    }

    fun selectOwnerTab(tab: OwnerTab) {
        ownerTabFlow.value = tab
    }

    fun setOrderSearch(query: String) {
        orderSearchFlow.value = query
    }

    fun setOrderFilter(filter: OrderFilter) {
        orderFilterFlow.value = filter
    }

    fun signIn(mobile: String, password: String): String? {
        val current = uiState.value.profile
        return if (mobile.trim() == current.mobile && password == current.password) {
            otpSessionFlow.value = null
            viewModelScope.launch {
                repository.setLoggedIn(true)
                emitToast("स्वागत है, ${current.name}!")
            }
            null
        } else {
            "मोबाइल नंबर या पासवर्ड सही नहीं है।"
        }
    }

    fun requestOtp(mobile: String, purpose: OtpPurpose): String? {
        val cleanMobile = mobile.trim()
        val current = uiState.value.profile
        if (cleanMobile.length < 10) {
            return "कृपया सही 10 अंकों का मोबाइल नंबर डालें।"
        }
        if (cleanMobile != current.mobile) {
            return "यह मोबाइल नंबर रजिस्टर्ड नहीं है (रजिस्टर्ड नंबर: ${current.mobile})।"
        }
        val code = Random.nextInt(100000, 999999).toString()
        val expiresAt = System.currentTimeMillis() + 5 * 60_000L
        otpSessionFlow.value = OtpSession(
            mobile = cleanMobile,
            code = code,
            purpose = purpose,
            expiresAtEpoch = expiresAt
        )
        emitToast("OTP भेजा गया ($cleanMobile): $code")
        return null
    }

    fun verifyOtpAndSignIn(mobile: String, otp: String): String? {
        val session = otpSessionFlow.value
            ?: return "कृपया पहले 'OTP भेजें' पर टैप करें।"
        val cleanMobile = mobile.trim()
        val cleanOtp = otp.trim()
        if (session.purpose != OtpPurpose.LOGIN || session.mobile != cleanMobile) {
            return "कृपया इस मोबाइल नंबर के लिए नया OTP मंगाएं।"
        }
        if (System.currentTimeMillis() > session.expiresAtEpoch) {
            otpSessionFlow.value = null
            return "OTP की समय सीमा समाप्त हो गई है। कृपया दोबारा OTP भेजें।"
        }
        if (cleanOtp != session.code) {
            return "डाला गया OTP गलत है। कृपया सही 6 अंकों का कोड डालें।"
        }
        val current = uiState.value.profile
        otpSessionFlow.value = null
        viewModelScope.launch {
            repository.setLoggedIn(true)
            emitToast("OTP वेरीफाई हुआ! स्वागत है, ${current.name}!")
        }
        return null
    }

    fun resetPasswordWithOtp(
        mobile: String,
        otp: String,
        newPassword: String,
        confirmPassword: String
    ): String? {
        val session = otpSessionFlow.value
            ?: return "कृपया पहले मोबाइल नंबर डालकर OTP भेजें।"
        val cleanMobile = mobile.trim()
        val cleanOtp = otp.trim()
        val cleanNew = newPassword.trim()
        val cleanConfirm = confirmPassword.trim()

        if (session.purpose != OtpPurpose.RESET_PASSWORD || session.mobile != cleanMobile) {
            return "कृपया पासवर्ड रीसेट के लिए नया OTP भेजें।"
        }
        if (System.currentTimeMillis() > session.expiresAtEpoch) {
            otpSessionFlow.value = null
            return "OTP की समय सीमा समाप्त हो गई है। कृपया दोबारा OTP भेजें।"
        }
        if (cleanOtp != session.code) {
            return "गलत OTP। कृपया सही 6 अंकों का OTP डालें।"
        }
        if (cleanNew.length < 4) {
            return "नया पासवर्ड कम से कम 4 अक्षर या अंक का होना चाहिए।"
        }
        if (cleanNew != cleanConfirm) {
            return "नया पासवर्ड और कन्फर्म पासवर्ड मेल नहीं खा रहे हैं।"
        }

        val current = uiState.value.profile
        otpSessionFlow.value = null
        viewModelScope.launch {
            repository.saveProfile(current.copy(password = cleanNew))
            emitToast("पासवर्ड सफलतापूर्वक बदल दिया गया! अब नए पासवर्ड से लॉगिन करें।")
        }
        return null
    }

    fun clearOtpSession() {
        otpSessionFlow.value = null
    }

    fun register(name: String, mobile: String, password: String): String? {
        val cleanName = name.trim()
        val cleanMobile = mobile.trim()
        val cleanPassword = password.trim()
        if (cleanName.isEmpty() || cleanMobile.isEmpty() || cleanPassword.isEmpty()) {
            return "कृपया रेस्टोरेंट का नाम, मोबाइल नंबर और पासवर्ड भरें।"
        }
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(
                    name = cleanName,
                    mobile = cleanMobile,
                    password = cleanPassword,
                    isSubscribed = false,
                    hasEverSubscribed = false,
                    planType = null,
                    subscriptionExpiry = null,
                    isLoggedIn = true
                )
            )
            emitToast("अकाउंट बन गया है। कृपया प्लान चुनें।")
        }
        return null
    }

    fun logout() {
        viewModelScope.launch {
            repository.setLoggedIn(false)
        }
    }

    fun openSubscriptionScreen() {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(current.copy(isSubscribed = false))
        }
    }

    fun savePlanConfig(
        monthlyPriceText: String,
        yearlyPriceText: String,
        receiverUpi: String,
        receiverName: String,
        eventOfferEnabled: Boolean,
        eventOfferName: String,
        eventDiscountPercentText: String,
        firstTimeOfferEnabled: Boolean,
        firstTimeDiscountPercentText: String
    ): String? {
        val cleanUpi = receiverUpi.trim()
        val cleanName = receiverName.trim()
        if (cleanUpi.isEmpty() || cleanName.isEmpty()) {
            return "कृपया रिसीविंग UPI ID और नाम दोनों भरें।"
        }
        val monthly = monthlyPriceText.trim().toIntOrNull()
        val yearly = yearlyPriceText.trim().toIntOrNull()
        if (monthly == null || monthly <= 0 || yearly == null || yearly <= 0) {
            return "कृपया Monthly और Yearly प्लान की सही कीमत (₹1 या अधिक) डालें।"
        }
        val eventPct = eventDiscountPercentText.trim().toIntOrNull() ?: 0
        val firstPct = firstTimeDiscountPercentText.trim().toIntOrNull() ?: 0
        if (eventPct !in 0..90 || firstPct !in 0..90) {
            return "डिस्काउंट प्रतिशत 0% से 90% के बीच होना चाहिए।"
        }

        val cleanEventName = eventOfferName.trim().ifEmpty { "Special Event Offer" }
        viewModelScope.launch {
            repository.savePlanConfig(
                PlanConfig(
                    monthlyPrice = monthly,
                    yearlyPrice = yearly,
                    receiverUpiId = cleanUpi,
                    receiverName = cleanName,
                    eventOfferEnabled = eventOfferEnabled,
                    eventOfferName = cleanEventName,
                    eventDiscountPercent = eventPct,
                    firstTimeOfferEnabled = firstTimeOfferEnabled,
                    firstTimeDiscountPercent = firstPct
                )
            )
            emitToast("प्लान और डिस्काउंट ऑफर सेटिंग्स सेव हो गई हैं!")
        }
        return null
    }

    fun activateSubscription(planType: PlanType) {
        val calendar = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, planType.durationDays)
        }
        val expiryFormatted = SimpleDateFormat("dd/MM/yyyy", Locale("hi", "IN"))
            .format(calendar.time)

        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(
                    isSubscribed = true,
                    hasEverSubscribed = true,
                    planType = planType,
                    subscriptionExpiry = expiryFormatted
                )
            )
            emitToast("${planType.label} सब्सक्रिप्शन एक्टिव हो गया है!")
        }
    }

    fun addDish(name: String, priceText: String, imagePath: String = ""): String? {
        val cleanName = name.trim()
        val price = priceText.toIntOrNull() ?: -1
        if (cleanName.isEmpty() || price <= 0) {
            return "कृपया सही डिश का नाम और 0 से बड़ी कीमत डालें।"
        }
        viewModelScope.launch {
            repository.addDish(cleanName, price, imagePath)
            emitToast("नई डिश मेन्यू में जुड़ गई।")
        }
        return null
    }

    fun updateDishPhoto(item: MenuItemEntity, imagePath: String) {
        viewModelScope.launch {
            repository.updateDishPhoto(item.id, imagePath)
            emitToast("${item.name} का फोटो अपडेट हो गया!")
        }
    }

    fun saveRestaurantPhoto(imagePath: String) {
        viewModelScope.launch {
            repository.saveRestaurantPhoto(imagePath)
            emitToast(
                if (imagePath.isBlank()) {
                    "डिफ़ॉल्ट रेस्टोरेंट फोटो सेट किया गया।"
                } else {
                    "रेस्टोरेंट का फोटो सेव हो गया!"
                }
            )
        }
    }

    fun toggleDishAvailability(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.toggleDishAvailability(item.id, item.available)
        }
    }

    fun deleteDish(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.deleteDish(item.id)
            cartFlow.value = cartFlow.value - item.id
            emitToast("डिश हटा दी गई।")
        }
    }

    fun saveUpiId(upiId: String) {
        val clean = upiId.trim()
        if (clean.isEmpty()) return
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(current.copy(upiId = clean))
            emitToast("UPI ID सेव हो गई है!")
        }
    }

    fun addTableQr(tableName: String): String? {
        val cleanName = tableName.trim()
        if (cleanName.isEmpty()) {
            return "कृपया टेबल का नाम डालें (जैसे: Table 3)।"
        }
        val alreadyExists = uiState.value.tableQrCodes.any {
            it.tableName.equals(cleanName, ignoreCase = true)
        }
        if (alreadyExists) {
            emitToast("$cleanName का QR पहले से सेव है!")
            return null
        }
        viewModelScope.launch {
            repository.saveTableQr(cleanName)
            emitToast("$cleanName का नया QR कोड बन कर सेव हो गया!")
        }
        return null
    }

    fun saveLocation(address: String, city: String) {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(
                    address = address.trim(),
                    city = city.trim()
                )
            )
            emitToast("लोकेशन सेव हो गई!")
        }
    }

    fun saveOwnerAccountDetails(
        ownerName: String,
        restaurantName: String,
        mobile: String,
        email: String,
        upiId: String,
        address: String,
        city: String,
        gstOrFssai: String
    ): String? {
        val cleanOwner = ownerName.trim()
        val cleanRestaurant = restaurantName.trim()
        val cleanMobile = mobile.trim()
        val cleanEmail = email.trim()
        val cleanUpi = upiId.trim()
        if (cleanOwner.isEmpty() || cleanRestaurant.isEmpty() || cleanMobile.isEmpty()) {
            return "कृपया ओनर का नाम, रेस्टोरेंट का नाम और मोबाइल नंबर भरें।"
        }
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(
                    ownerName = cleanOwner,
                    name = cleanRestaurant,
                    mobile = cleanMobile,
                    email = cleanEmail,
                    upiId = cleanUpi.ifEmpty { current.upiId },
                    address = address.trim(),
                    city = city.trim(),
                    gstOrFssai = gstOrFssai.trim()
                )
            )
            emitToast("ओनर अकाउंट डिटेल्स सेव हो गई हैं!")
        }
        return null
    }

    fun setAppTheme(themePreset: AppThemePreset) {
        viewModelScope.launch {
            repository.saveAppTheme(themePreset)
            emitToast("${themePreset.displayName} थीम लागू हो गई!")
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.saveAppLanguage(language)
            emitToast("भाषा बदली गई: ${language.nativeName}")
        }
    }

    fun updateOrderStatus(orderId: String, nextStatus: OrderStatus) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, nextStatus)
            emitToast("ऑर्डर #$orderId \"${nextStatus.label}\" किया गया।")
        }
    }

    fun markCashPaid(orderId: String) {
        viewModelScope.launch {
            repository.markOrderPaid(orderId)
            emitToast("ऑर्डर #$orderId का पेमेंट Paid मार्क हो गया।")
        }
    }

    fun clearAllOrders() {
        viewModelScope.launch {
            repository.clearAllOrders()
            emitToast("सभी रिकॉर्ड साफ़ कर दिए गए।")
        }
    }

    fun incrementCartItem(itemId: Long) {
        val current = cartFlow.value.toMutableMap()
        current[itemId] = (current[itemId] ?: 0) + 1
        cartFlow.value = current
    }

    fun decrementCartItem(itemId: Long) {
        val current = cartFlow.value.toMutableMap()
        val next = (current[itemId] ?: 0) - 1
        if (next <= 0) {
            current.remove(itemId)
        } else {
            current[itemId] = next
        }
        cartFlow.value = current
    }

    fun placeOrder(customerName: String): String? {
        val state = uiState.value
        val items = state.cartItems
        if (items.isEmpty()) {
            return "कृपया कम से कम एक आइटम चुनें।"
        }

        val now = System.currentTimeMillis()
        val timeLabel = SimpleDateFormat("hh:mm a", Locale("en", "IN")).format(Date(now))
        val order = OrderEntity(
            id = Random.nextInt(1000, 9999).toString(),
            tableName = state.activeTable,
            customerName = customerName.trim().ifEmpty { "Guest" },
            items = items,
            total = state.cartTotal,
            status = OrderStatus.NEW,
            paymentMethod = PaymentMethod.CASH_AT_TABLE,
            paymentStatus = PaymentStatus.PENDING,
            transactionId = null,
            createdAtLabel = timeLabel,
            createdAtEpoch = now
        )

        viewModelScope.launch {
            repository.placeOrder(order)
            lastPlacedOrderIdFlow.value = order.id
            cartFlow.value = emptyMap()
            emitToast("ऑर्डर #${order.id} भेज दिया गया! अब आप पेमेंट कर सकते हैं।")
        }
        return null
    }

    fun updateOrderTip(orderId: String, tipAmount: Int) {
        val safeTip = tipAmount.coerceAtLeast(0)
        viewModelScope.launch {
            repository.updateOrderTip(orderId, safeTip)
        }
    }

    fun completeCustomerOrderUpiPayment(
        orderId: String,
        transactionId: String? = null,
        tipAmount: Int = 0
    ) {
        val cleanTxn = transactionId?.trim()?.takeIf { it.isNotEmpty() }
        val safeTip = tipAmount.coerceAtLeast(0)
        viewModelScope.launch {
            repository.completeOrderPayment(
                orderId = orderId,
                method = PaymentMethod.UPI,
                transactionId = cleanTxn,
                tipAmount = safeTip
            )
            val tipMsg = if (safeTip > 0) " (₹$safeTip वेटर टिप सहित)" else ""
            emitToast("पेमेंट सफल! ऑर्डर #$orderId Paid हो गया$tipMsg।")
        }
    }

    fun confirmCashAtTable(orderId: String, tipAmount: Int = 0) {
        val safeTip = tipAmount.coerceAtLeast(0)
        viewModelScope.launch {
            repository.selectCashAtTable(orderId, safeTip)
            val tipMsg = if (safeTip > 0) " (₹$safeTip वेटर टिप सहित)" else ""
            emitToast("Cash at Table चुना गया! ऑर्डर #$orderId का कैश$tipMsg टेबल पर दें।")
        }
    }

    fun clearOrderSuccess() {
        lastPlacedOrderIdFlow.value = null
    }

    class Factory(private val repository: SrgoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SrgoViewModel(repository) as T
        }
    }
}
