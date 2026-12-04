package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemePreset
import com.example.data.model.PlanConfig
import com.example.data.model.PlanType
import com.example.data.model.RestaurantProfile
import com.example.data.model.SubscriptionPricing
import com.example.ui.components.AppOwnerPlanSettingsEditor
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
import com.example.util.QrCodeGenerator
import com.example.util.UpiAppOption
import com.example.util.UpiHelper
import com.example.util.UpiResultStatus

private val PhonePePurple = Color(0xFF5F259F)
private val GooglePayBlue = Color(0xFF1A73E8)
private val PaytmSkyBlue = Color(0xFF00BAF2)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubscriptionScreen(
    profile: RestaurantProfile,
    planConfig: PlanConfig,
    currentTheme: AppThemePreset,
    currentLanguage: AppLanguage,
    onSavePlanConfig: (
        monthly: String,
        yearly: String,
        upiId: String,
        name: String,
        eventEnabled: Boolean,
        eventName: String,
        eventDiscountPercent: String,
        firstTimeEnabled: Boolean,
        firstTimeDiscountPercent: String
    ) -> String?,
    onActivateSubscription: (planType: PlanType) -> Unit,
    onSelectTheme: (AppThemePreset) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onLogout: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var selectedPlan by rememberSaveable { mutableStateOf(PlanType.MONTHLY) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var paymentAttempted by rememberSaveable { mutableStateOf(false) }
    var showQrScannerPay by rememberSaveable { mutableStateOf(false) }
    var showPlanSettings by rememberSaveable { mutableStateOf(false) }

    val isFirstTimeSubscriber = !profile.hasEverSubscribed
    val monthlyPricing = remember(planConfig, isFirstTimeSubscriber) {
        planConfig.calculatePricing(PlanType.MONTHLY, isFirstTimeSubscriber)
    }
    val yearlyPricing = remember(planConfig, isFirstTimeSubscriber) {
        planConfig.calculatePricing(PlanType.YEARLY, isFirstTimeSubscriber)
    }
    val selectedPricing = if (selectedPlan == PlanType.MONTHLY) monthlyPricing else yearlyPricing
    val amount = selectedPricing.finalPrice

    val upiLink = remember(planConfig.receiverUpiId, planConfig.receiverName, amount, selectedPlan, profile.name) {
        UpiHelper.buildUpiDeepLink(
            upiId = planConfig.receiverUpiId,
            payeeName = planConfig.receiverName,
            amount = amount,
            note = "SRGO ${selectedPlan.label} - ${profile.name}",
            transactionRef = "SRGO${System.currentTimeMillis()}"
        )
    }

    var upiQrBitmap by remember(upiLink) {
        mutableStateOf(QrCodeGenerator.getCachedQrBitmap(upiLink, sizePx = 480))
    }
    LaunchedEffect(upiLink, showQrScannerPay) {
        if (showQrScannerPay && upiQrBitmap == null) {
            upiQrBitmap = QrCodeGenerator.generateQrBitmap(upiLink, sizePx = 480)
        }
    }

    val upiLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val parsed = UpiHelper.parseUpiResponse(result.data)
        when (parsed.status) {
            UpiResultStatus.SUCCESS -> {
                errorMessage = null
                onActivateSubscription(selectedPlan)
            }
            UpiResultStatus.FAILURE -> {
                errorMessage = "UPI पेमेंट पूरा नहीं हो सका। कृपया दोबारा कोशिश करें।"
            }
            UpiResultStatus.CANCELLED, UpiResultStatus.UNKNOWN -> {
                paymentAttempted = true
                onShowToast("अगर पेमेंट पूरा हो गया है, तो नीचे 'पेमेंट हो गया — ऐप अनलॉक करें' पर टैप करें।")
            }
        }
    }

    fun startUpiPayment(appOption: UpiAppOption) {
        errorMessage = null
        val intent = UpiHelper.buildUpiPaymentIntent(context, upiLink, appOption)
        if (intent != null) {
            paymentAttempted = true
            upiLauncher.launch(intent)
        } else {
            paymentAttempted = true
            showQrScannerPay = true
            UpiHelper.copyToClipboard(context, "UPI ID", planConfig.receiverUpiId)
            onShowToast("इस डिवाइस पर UPI ऐप नहीं मिला — नीचे QR स्कैन करें या UPI ID पर पेमेंट करें।")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ThemeLanguageQuickBar(
                currentTheme = currentTheme,
                currentLanguage = currentLanguage,
                onSelectTheme = onSelectTheme,
                onSelectLanguage = onSelectLanguage,
                modifier = Modifier.align(Alignment.End)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(HoneyAmberContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Subscription Lock",
                                tint = HoneyAmber,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                errorMessage = null
                                showPlanSettings = !showPlanSettings
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("toggle_plan_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "App Owner ऑफर/रेट सेटिंग",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    ErrorBanner(message = errorMessage)
                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    AnimatedVisibility(visible = showPlanSettings) {
                        AppOwnerPlanSettingsEditor(
                            planConfig = planConfig,
                            onSavePlanConfig = onSavePlanConfig,
                            onSaved = { showPlanSettings = false },
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }

                    Text(
                        text = strings.choosePlanTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "नमस्ते ${profile.name}, प्लान चुनें और PhonePe या किसी भी UPI ऐप से बिना Transaction ID डाले सीधे पेमेंट करें।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (selectedPricing.hasDiscount) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = HerbGreenContainer,
                            border = BorderStroke(1.dp, HerbGreen.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (selectedPricing.eventApplied) {
                                        OfferBadge(
                                            icon = Icons.Rounded.Celebration,
                                            text = "${planConfig.eventOfferName} (${planConfig.eventDiscountPercent}% छूट)",
                                            containerColor = HoneyAmberContainer,
                                            contentColor = HoneyAmber
                                        )
                                    }
                                    if (selectedPricing.firstTimeApplied) {
                                        OfferBadge(
                                            icon = Icons.Rounded.AutoAwesome,
                                            text = "पहली बार यूज़र छूट (${planConfig.firstTimeDiscountPercent}% Off)",
                                            containerColor = Color.White,
                                            contentColor = HerbGreen
                                        )
                                    }
                                }
                                Text(
                                    text = "बधाई हो! अभी ${selectedPlan.label} प्लान पर कुल ₹${selectedPricing.totalSavings} की बचत मिल रही है।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HerbGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Monthly & Yearly Plan Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PlanCard(
                            title = "MONTHLY",
                            pricing = monthlyPricing,
                            subtitle = "30 दिनों के लिए",
                            accentColor = MaterialTheme.colorScheme.primary,
                            selected = selectedPlan == PlanType.MONTHLY,
                            onClick = { selectedPlan = PlanType.MONTHLY },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("plan_monthly_card")
                        )
                        PlanCard(
                            title = "YEARLY",
                            pricing = yearlyPricing,
                            subtitle = "365 दिनों के लिए",
                            accentColor = HerbGreen,
                            selected = selectedPlan == PlanType.YEARLY,
                            onClick = { selectedPlan = PlanType.YEARLY },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("plan_yearly_card")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // UPI Direct Payment Options Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = UpiCobaltContainer,
                        border = BorderStroke(1.dp, UpiCobalt.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "पेमेंट प्राप्तकर्ता: ${planConfig.receiverName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = UpiCobalt
                                    )
                                    Text(
                                        text = "UPI ID: ${planConfig.receiverUpiId}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = UpiCobalt
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        UpiHelper.copyToClipboard(
                                            context,
                                            "UPI ID",
                                            planConfig.receiverUpiId
                                        )
                                        onShowToast("UPI ID कॉपी हो गई है!")
                                    },
                                    modifier = Modifier.testTag("subscription_copy_upi_button")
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "देय राशि: ₹$amount (${selectedPlan.label})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (selectedPricing.hasDiscount) {
                                    Text(
                                        text = "₹${selectedPricing.basePrice}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        textDecoration = TextDecoration.LineThrough,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "कैसे पे करें — UPI ऐप चुनें (Transaction ID की ज़रूरत नहीं):",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                UpiAppButton(
                                    label = "PhonePe",
                                    containerColor = PhonePePurple,
                                    onClick = { startUpiPayment(UpiAppOption.PHONE_PE) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pay_with_phonepe_button")
                                )
                                UpiAppButton(
                                    label = "Google Pay",
                                    containerColor = GooglePayBlue,
                                    onClick = { startUpiPayment(UpiAppOption.GOOGLE_PAY) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pay_with_gpay_button")
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                UpiAppButton(
                                    label = "Paytm",
                                    containerColor = PaytmSkyBlue,
                                    contentColor = Color.White,
                                    onClick = { startUpiPayment(UpiAppOption.PAYTM) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pay_with_paytm_button")
                                )
                                UpiAppButton(
                                    label = "Any UPI App",
                                    containerColor = UpiCobalt,
                                    onClick = { startUpiPayment(UpiAppOption.ANY_UPI) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("subscription_upi_pay_button")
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
                                    .testTag("subscription_toggle_qr_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCode2,
                                    contentDescription = null,
                                    tint = UpiCobalt,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (showQrScannerPay) "UPI QR छुपाएं" else "QR कोड से पेमेंट करें (Scan & Pay)",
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
                                                contentDescription = "Subscription UPI QR Code",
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
                                        text = "PhonePe, GPay या किसी भी UPI ऐप से ₹$amount स्कैन कर पे करें",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = UpiCobalt,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (paymentAttempted) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = HerbGreenContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = HerbGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "पेमेंट ऐप खुल गया है — बिना Transaction ID डाले सीधे नीचे बटन से ऐप अनलॉक करें।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HerbGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onActivateSubscription(selectedPlan) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("activate_subscription_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (paymentAttempted) HerbGreen else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (paymentAttempted) {
                                "पेमेंट हो गया — ऐप अनलॉक करें (₹$amount)"
                            } else {
                                "बिना Transaction ID — पेमेंट कन्फ़र्म कर अनलॉक करें (₹$amount)"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(
                        onClick = onLogout,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .testTag("subscription_logout_button")
                    ) {
                        Text(
                            text = strings.logout,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OfferBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun UpiAppButton(
    label: String,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = Color.White
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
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
private fun PlanCard(
    title: String,
    pricing: SubscriptionPricing,
    subtitle: String,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "₹${pricing.finalPrice}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (pricing.hasDiscount) {
                    Text(
                        text = "₹${pricing.basePrice}",
                        style = MaterialTheme.typography.bodySmall,
                        textDecoration = TextDecoration.LineThrough,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (pricing.hasDiscount) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = HerbGreenContainer
                ) {
                    Text(
                        text = "बचत ₹${pricing.totalSavings}",
                        style = MaterialTheme.typography.labelSmall,
                        color = HerbGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
