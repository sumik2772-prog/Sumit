package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemePreset
import com.example.data.model.MenuItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.PaymentStatus
import com.example.ui.SrgoUiState
import com.example.ui.components.ErrorBanner
import com.example.ui.components.ThemeLanguageQuickBar
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.HerbGreen
import com.example.ui.theme.HerbGreenContainer
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.HoneyAmberContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.UpiCobalt
import com.example.ui.theme.UpiCobaltContainer
import com.example.util.FoodDishImage
import com.example.util.QrCodeGenerator
import com.example.util.RestaurantBannerImage
import com.example.util.UpiAppOption
import com.example.util.UpiHelper
import com.example.util.UpiResultStatus

private val PhonePePurple = Color(0xFF5F259F)
private val GooglePayBlue = Color(0xFF1A73E8)
private val PaytmSkyBlue = Color(0xFF00BAF2)

@Composable
fun CustomerMenuScreen(
    state: SrgoUiState,
    onSwitchToOwner: () -> Unit,
    onIncrementCart: (Long) -> Unit,
    onDecrementCart: (Long) -> Unit,
    onPlaceOrder: (customerName: String) -> String?,
    onUpdateOrderTip: (orderId: String, tipAmount: Int) -> Unit,
    onCompleteUpiPayment: (orderId: String, txnId: String?, tipAmount: Int) -> Unit,
    onSelectCashAtTable: (orderId: String, tipAmount: Int) -> Unit,
    onOrderMore: () -> Unit,
    onSelectTheme: (AppThemePreset) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        if (state.lastSuccessOrder != null) {
            onOrderMore()
        } else {
            onSwitchToOwner()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CustomerTopHeader(
                tableName = state.activeTable,
                restaurantName = state.profile.name,
                addressLine = listOf(state.profile.address, state.profile.city)
                    .filter { it.isNotBlank() }
                    .joinToString(", "),
                onSwitchToOwner = onSwitchToOwner
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            val successOrder = state.lastSuccessOrder
            if (successOrder != null) {
                OrderSuccessReceipt(
                    order = successOrder,
                    restaurantName = state.profile.name,
                    upiId = state.profile.upiId,
                    onUpdateTip = onUpdateOrderTip,
                    onCompleteUpiPayment = onCompleteUpiPayment,
                    onSelectCashAtTable = onSelectCashAtTable,
                    onOrderMore = onOrderMore,
                    onShowToast = onShowToast,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 540.dp)
                )
            } else {
                CustomerMenuAndCheckout(
                    state = state,
                    onIncrementCart = onIncrementCart,
                    onDecrementCart = onDecrementCart,
                    onPlaceOrder = onPlaceOrder,
                    onSelectTheme = onSelectTheme,
                    onSelectLanguage = onSelectLanguage,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 560.dp)
                )
            }
        }
    }
}

@Composable
private fun CustomerTopHeader(
    tableName: String,
    restaurantName: String,
    addressLine: String,
    onSwitchToOwner: () -> Unit
) {
    val strings = LocalAppStrings.current
    Surface(
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = tableName,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White
                    ) {
                        Text(
                            text = "SRGO",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = restaurantName,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                if (addressLine.isNotBlank()) {
                    Text(
                        text = addressLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onSwitchToOwner,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("customer_owner_view_button")
            ) {
                Text(
                    text = strings.ownerView,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun OrderSuccessReceipt(
    order: OrderEntity,
    restaurantName: String,
    upiId: String,
    onUpdateTip: (orderId: String, tipAmount: Int) -> Unit,
    onCompleteUpiPayment: (orderId: String, txnId: String?, tipAmount: Int) -> Unit,
    onSelectCashAtTable: (orderId: String, tipAmount: Int) -> Unit,
    onOrderMore: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var paymentAttempted by rememberSaveable(order.id) { mutableStateOf(false) }
    var showQrScannerPay by rememberSaveable(order.id) { mutableStateOf(false) }
    var cashSelected by rememberSaveable(order.id) { mutableStateOf(false) }
    var selectedTip by rememberSaveable(order.id) { mutableStateOf(order.tipAmount) }
    var paymentError by remember(order.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(order.tipAmount) {
        if (order.tipAmount != selectedTip) {
            selectedTip = order.tipAmount
        }
    }

    val activeTip = if (order.paymentStatus == PaymentStatus.PAID) order.tipAmount else selectedTip
    val payableTotal = order.total + activeTip

    val orderUpiLink = remember(upiId, restaurantName, order.id, payableTotal, order.tableName, activeTip) {
        val note = if (activeTip > 0) {
            "Order #${order.id} (${order.tableName}) + Tip ₹$activeTip"
        } else {
            "Order #${order.id} (${order.tableName})"
        }
        UpiHelper.buildUpiDeepLink(
            upiId = upiId,
            payeeName = restaurantName,
            amount = payableTotal,
            note = note,
            transactionRef = "SRGO${order.id}"
        )
    }

    var upiQrBitmap by remember(orderUpiLink) {
        mutableStateOf(QrCodeGenerator.getCachedQrBitmap(orderUpiLink, sizePx = 480))
    }
    LaunchedEffect(orderUpiLink, showQrScannerPay) {
        if (showQrScannerPay && upiQrBitmap == null) {
            upiQrBitmap = QrCodeGenerator.generateQrBitmap(orderUpiLink, sizePx = 480)
        }
    }

    val upiLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val parsed = UpiHelper.parseUpiResponse(result.data)
        when (parsed.status) {
            UpiResultStatus.SUCCESS -> {
                paymentError = null
                onCompleteUpiPayment(order.id, parsed.transactionId, activeTip)
            }
            UpiResultStatus.FAILURE -> {
                paymentError = "UPI पेमेंट पूरा नहीं हो सका। कृपया दोबारा कोशिश करें।"
            }
            UpiResultStatus.CANCELLED, UpiResultStatus.UNKNOWN -> {
                paymentAttempted = true
                onShowToast("अगर पेमेंट हो गया है, तो नीचे 'पेमेंट हो गया — Paid कन्फ़र्म करें' पर टैप करें।")
            }
        }
    }

    fun startDirectUpiPayment(appOption: UpiAppOption) {
        paymentError = null
        cashSelected = false
        val intent = UpiHelper.buildUpiPaymentIntent(context, orderUpiLink, appOption)
        if (intent != null) {
            paymentAttempted = true
            upiLauncher.launch(intent)
        } else {
            paymentAttempted = true
            showQrScannerPay = true
            UpiHelper.copyToClipboard(context, "Restaurant UPI ID", upiId)
            onShowToast("इस डिवाइस पर UPI ऐप नहीं मिला — नीचे QR स्कैन करें या UPI ID से पे करें।")
        }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(
                1.dp,
                if (order.paymentStatus == PaymentStatus.PAID) {
                    HerbGreen.copy(alpha = 0.35f)
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Order Confirmed",
                    tint = HerbGreen,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "धन्यवाद, ${order.customerName}!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "आपका ऑर्डर #${order.id} (${order.tableName}) किचन में भेज दिया गया है।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        order.items.forEach { item ->
                            ReceiptRow(
                                label = "${item.quantity}x ${item.name}",
                                value = "₹${item.price * item.quantity}"
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        if (activeTip > 0) {
                            ReceiptRow("खाना (Subtotal):", "₹${order.total}")
                            ReceiptRow(
                                label = "वेटर टिप (Tip):",
                                value = "+₹$activeTip",
                                valueColor = HerbGreen,
                                bold = true
                            )
                        }
                        ReceiptRow("कुल पेमेंट (Total):", "₹$payableTotal", bold = true)
                        ReceiptRow("पेमेंट माध्यम:", order.paymentMethod.label)
                        ReceiptRow(
                            label = "पेमेंट स्टेटस:",
                            value = if (order.paymentStatus == PaymentStatus.PAID) {
                                "Paid (भुगतान सफल)"
                            } else if (cashSelected) {
                                "Cash at Table चुना गया"
                            } else {
                                "Pending (अभी पेमेंट करें)"
                            },
                            valueColor = if (order.paymentStatus == PaymentStatus.PAID) HerbGreen else HoneyAmber,
                            bold = true
                        )
                        if (!order.transactionId.isNullOrBlank()) {
                            ReceiptRow(
                                label = "Txn ID:",
                                value = order.transactionId,
                                mono = true
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (order.paymentStatus == PaymentStatus.PENDING) {
                    ErrorBanner(message = paymentError)
                    if (paymentError != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Compact Waiter Tip Selector (₹5, ₹10, ₹15, ₹20, ₹30)
                    WaiterTipSelector(
                        selectedTip = activeTip,
                        onSelectTip = { tip ->
                            selectedTip = tip
                            onUpdateTip(order.id, tip)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "ऑर्डर के बाद पेमेंट का तरीका चुनें:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Two prominent post-order payment mode choices: UPI vs Cash at Table
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PostOrderPayModeButton(
                            label = LocalAppStrings.current.upiAppPayLabel,
                            icon = Icons.Rounded.Smartphone,
                            selected = !cashSelected,
                            accentColor = UpiCobalt,
                            containerColor = UpiCobaltContainer,
                            onClick = { cashSelected = false },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("customer_post_order_upi_option")
                        )
                        PostOrderPayModeButton(
                            label = LocalAppStrings.current.cashAtTableLabel,
                            icon = Icons.Rounded.Payments,
                            selected = cashSelected,
                            accentColor = HoneyAmber,
                            containerColor = HoneyAmberContainer,
                            onClick = {
                                cashSelected = true
                                onSelectCashAtTable(order.id, activeTip)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("customer_cash_at_table_button")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (cashSelected) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = HoneyAmberContainer,
                            border = BorderStroke(1.dp, HoneyAmber.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Payments,
                                        contentDescription = "Cash at Table",
                                        tint = HoneyAmber,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Cash at Table चुना गया!",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = HoneyAmber
                                    )
                                }
                                Text(
                                    text = "आपका ऑर्डर #${order.id} किचन में तैयार हो रहा है। ऑर्डर सर्व होने पर टेबल पर ही ₹$payableTotal कैश पेमेंट करें।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                OutlinedButton(
                                    onClick = { cashSelected = false },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, HoneyAmber.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("customer_switch_to_upi_button")
                                ) {
                                    Text(
                                        text = "या ऑनलाइन UPI से पे करें",
                                        color = HoneyAmber,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        // Post-order Direct UPI Payment Card
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = UpiCobaltContainer,
                            border = BorderStroke(1.dp, UpiCobalt.copy(alpha = 0.22f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "ऑर्डर के बाद डायरेक्ट UPI पेमेंट",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = UpiCobalt
                                        )
                                        Text(
                                            text = "UPI ID: $upiId",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = UpiCobalt
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            UpiHelper.copyToClipboard(context, "Restaurant UPI ID", upiId)
                                            onShowToast("UPI ID कॉपी हो गई है!")
                                        },
                                        modifier = Modifier.testTag("customer_copy_upi_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ContentCopy,
                                            contentDescription = "Copy UPI ID",
                                            tint = UpiCobalt,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (activeTip > 0) {
                                        "देय राशि: ₹$payableTotal (खाना ₹${order.total} + वेटर टिप ₹$activeTip) • ऐप से पे करें:"
                                    } else {
                                        "देय राशि: ₹$payableTotal • ऐप से सीधा पेमेंट करें:"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CustomerUpiAppButton(
                                        label = "PhonePe",
                                        containerColor = PhonePePurple,
                                        onClick = { startDirectUpiPayment(UpiAppOption.PHONE_PE) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("customer_pay_phonepe_button")
                                    )
                                    CustomerUpiAppButton(
                                        label = "Google Pay",
                                        containerColor = GooglePayBlue,
                                        onClick = { startDirectUpiPayment(UpiAppOption.GOOGLE_PAY) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("customer_pay_gpay_button")
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CustomerUpiAppButton(
                                        label = "Paytm",
                                        containerColor = PaytmSkyBlue,
                                        onClick = { startDirectUpiPayment(UpiAppOption.PAYTM) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("customer_pay_paytm_button")
                                    )
                                    CustomerUpiAppButton(
                                        label = "Any UPI App",
                                        containerColor = UpiCobalt,
                                        onClick = { startDirectUpiPayment(UpiAppOption.ANY_UPI) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("customer_pay_any_upi_button")
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedButton(
                                    onClick = { showQrScannerPay = !showQrScannerPay },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, UpiCobalt.copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("customer_toggle_qr_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.QrCode2,
                                        contentDescription = null,
                                        tint = UpiCobalt,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (showQrScannerPay) "QR कोड छुपाएं" else "QR कोड से पे करें (Scan & Pay)",
                                        color = UpiCobalt,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                AnimatedVisibility(visible = showQrScannerPay) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(170.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color.White)
                                                .padding(8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val bmp = upiQrBitmap
                                            if (bmp != null) {
                                                Image(
                                                    bitmap = bmp.asImageBitmap(),
                                                    contentDescription = "Order UPI Payment QR Code",
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.QrCode2,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(56.dp),
                                                    tint = Color.Black
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "PhonePe, GPay या Paytm से ₹$payableTotal स्कैन करके पे करें",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = UpiCobalt,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (paymentAttempted) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = HerbGreenContainer
                            ) {
                                Text(
                                    text = "पेमेंट ऐप खुल गया है — बिना Transaction ID डाले नीचे बटन दबाकर Paid कन्फ़र्म करें।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HerbGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { onCompleteUpiPayment(order.id, null, activeTip) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (paymentAttempted) HerbGreen else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("customer_confirm_paid_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "पेमेंट हो गया — Paid कन्फ़र्म करें (₹$payableTotal)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = HerbGreenContainer,
                        border = BorderStroke(1.dp, HerbGreen.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = HerbGreen,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "भुगतान सफल! आपका ऑर्डर किचन में तैयार हो रहा है।",
                                style = MaterialTheme.typography.bodyMedium,
                                color = HerbGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = onOrderMore,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("customer_order_more_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restaurant,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = LocalAppStrings.current.orderMore,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun WaiterTipSelector(
    selectedTip: Int,
    onSelectTip: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tipOptions = listOf(0, 5, 10, 15, 20, 30)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (selectedTip > 0) HerbGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.VolunteerActivism,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = LocalAppStrings.current.waiterTipTitle,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (selectedTip > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = HerbGreenContainer
                    ) {
                        Text(
                            text = "+₹$selectedTip Tip",
                            style = MaterialTheme.typography.labelSmall,
                            color = HerbGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tipOptions.forEach { amount ->
                    val isSelected = selectedTip == amount
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            val nextTip = if (amount > 0 && isSelected) 0 else amount
                            onSelectTip(nextTip)
                        },
                        label = {
                            Text(
                                text = if (amount == 0) "No Tip" else "₹$amount",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (amount == 0) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            selectedLabelColor = if (amount == 0) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            }
                        ),
                        modifier = Modifier.testTag("customer_tip_chip_$amount")
                    )
                }
            }
        }
    }
}

@Composable
private fun PostOrderPayModeButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accentColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) containerColor else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accentColor else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier.height(56.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) accentColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CustomerUpiAppButton(
    label: String,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White
        ),
        modifier = modifier.height(48.dp)
    ) {
        Icon(
            imageVector = if (label == "Any UPI App") Icons.Rounded.AccountBalanceWallet else Icons.Rounded.Smartphone,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false,
    mono: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = if (mono) JetBrainsMonoFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
private fun CustomerMenuAndCheckout(
    state: SrgoUiState,
    onIncrementCart: (Long) -> Unit,
    onDecrementCart: (Long) -> Unit,
    onPlaceOrder: (customerName: String) -> String?,
    onSelectTheme: (AppThemePreset) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var customerName by rememberSaveable { mutableStateOf("") }
    var checkoutError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.windowInsetsPadding(WindowInsets.navigationBars),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "customer_restaurant_banner") {
            Card(
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("customer_restaurant_banner")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(164.dp)
                ) {
                    RestaurantBannerImage(
                        restaurantName = state.profile.name,
                        photoPath = state.profile.restaurantPhotoPath,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.08f),
                                        Color.Black.copy(alpha = 0.72f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = state.profile.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val locationSub = listOf(state.profile.address, state.profile.city)
                            .filter { it.isNotBlank() }
                            .joinToString(", ")
                            .ifBlank { "Freshly Prepared • Dine-In" }
                        Text(
                            text = locationSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.selectMenu,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                ThemeLanguageQuickBar(
                    currentTheme = state.appTheme,
                    currentLanguage = state.appLanguage,
                    onSelectTheme = onSelectTheme,
                    onSelectLanguage = onSelectLanguage
                )
            }
        }

        items(
            items = state.menuItems,
            key = { it.id },
            contentType = { "menu_item" }
        ) { item ->
            CustomerMenuItemCard(
                item = item,
                quantity = state.cart[item.id] ?: 0,
                onIncrement = { onIncrementCart(item.id) },
                onDecrement = { onDecrementCart(item.id) }
            )
        }

        if (state.cartItems.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = strings.yourOrder,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(10.dp))

                        state.cartItems.forEach { cartItem ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${cartItem.quantity}x ${cartItem.name}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "₹${cartItem.price * cartItem.quantity}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "कुल राशि (Total)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "₹${state.cartTotal}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        ErrorBanner(message = checkoutError)
                        if (checkoutError != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text("आपका नाम (वैकल्पिक)") },
                            placeholder = { Text("जैसे: राहुल") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("customer_name_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = UpiCobaltContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "ऑर्डर करने के बाद PhonePe, GPay, Paytm, QR या Cash at Table से पेमेंट चुन सकते हैं।",
                                style = MaterialTheme.typography.bodySmall,
                                color = UpiCobalt,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                val err = onPlaceOrder(customerName)
                                checkoutError = err
                                if (err == null) {
                                    customerName = ""
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("customer_place_order_button")
                        ) {
                            Text(
                                text = "${strings.placeOrder} • ₹${state.cartTotal}",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun CustomerMenuItemCard(
    item: MenuItemEntity,
    quantity: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (item.available) 1f else 0.6f),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FoodDishImage(
                dishName = item.name,
                imagePath = item.imagePath,
                modifier = Modifier
                    .size(82.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "₹${item.price}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (!item.available) {
                    Text(
                        text = "फिलहाल उपलब्ध नहीं",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))

            if (!item.available) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "Sold Out",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            } else if (quantity == 0) {
                OutlinedButton(
                    onClick = onIncrement,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("customer_add_item_${item.id}")
                ) {
                    Text("+ Add", fontWeight = FontWeight.Bold)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onDecrement,
                            modifier = Modifier.testTag("customer_dec_item_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Decrease ${item.name}",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Text(
                            text = quantity.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(
                            onClick = onIncrement,
                            modifier = Modifier.testTag("customer_inc_item_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Increase ${item.name}",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
