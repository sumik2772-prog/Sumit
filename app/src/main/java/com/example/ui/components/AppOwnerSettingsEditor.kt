package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.PlanConfig
import com.example.data.model.PlanType
import com.example.ui.theme.HerbGreen
import com.example.ui.theme.HerbGreenContainer
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.HoneyAmberContainer
import com.example.ui.theme.UpiCobalt
import com.example.ui.theme.UpiCobaltContainer

@Composable
fun AppOwnerPlanSettingsEditor(
    planConfig: PlanConfig,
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
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    onPreviewSubscriptionPage: (() -> Unit)? = null
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var monthlyInput by rememberSaveable(planConfig.monthlyPrice) {
        mutableStateOf(planConfig.monthlyPrice.toString())
    }
    var yearlyInput by rememberSaveable(planConfig.yearlyPrice) {
        mutableStateOf(planConfig.yearlyPrice.toString())
    }
    var receiverUpiInput by rememberSaveable(planConfig.receiverUpiId) {
        mutableStateOf(planConfig.receiverUpiId)
    }
    var receiverNameInput by rememberSaveable(planConfig.receiverName) {
        mutableStateOf(planConfig.receiverName)
    }
    var eventEnabled by rememberSaveable(planConfig.eventOfferEnabled) {
        mutableStateOf(planConfig.eventOfferEnabled)
    }
    var eventNameInput by rememberSaveable(planConfig.eventOfferName) {
        mutableStateOf(planConfig.eventOfferName)
    }
    var eventDiscountInput by rememberSaveable(planConfig.eventDiscountPercent) {
        mutableStateOf(planConfig.eventDiscountPercent.toString())
    }
    var firstTimeEnabled by rememberSaveable(planConfig.firstTimeOfferEnabled) {
        mutableStateOf(planConfig.firstTimeOfferEnabled)
    }
    var firstTimeDiscountInput by rememberSaveable(planConfig.firstTimeDiscountPercent) {
        mutableStateOf(planConfig.firstTimeDiscountPercent.toString())
    }

    val previewConfig = remember(
        monthlyInput,
        yearlyInput,
        eventEnabled,
        eventNameInput,
        eventDiscountInput,
        firstTimeEnabled,
        firstTimeDiscountInput
    ) {
        PlanConfig(
            monthlyPrice = (monthlyInput.trim().toIntOrNull() ?: planConfig.monthlyPrice).coerceAtLeast(1),
            yearlyPrice = (yearlyInput.trim().toIntOrNull() ?: planConfig.yearlyPrice).coerceAtLeast(1),
            eventOfferEnabled = eventEnabled,
            eventOfferName = eventNameInput.trim().ifEmpty { "Special Event Offer" },
            eventDiscountPercent = (eventDiscountInput.trim().toIntOrNull() ?: 0).coerceIn(0, 90),
            firstTimeOfferEnabled = firstTimeEnabled,
            firstTimeDiscountPercent = (firstTimeDiscountInput.trim().toIntOrNull() ?: 0).coerceIn(0, 90)
        )
    }

    val monthlyFirstTime = previewConfig.calculatePricing(PlanType.MONTHLY, isFirstTimeSubscriber = true)
    val yearlyFirstTime = previewConfig.calculatePricing(PlanType.YEARLY, isFirstTimeSubscriber = true)
    val monthlyRegular = previewConfig.calculatePricing(PlanType.MONTHLY, isFirstTimeSubscriber = false)
    val yearlyRegular = previewConfig.calculatePricing(PlanType.YEARLY, isFirstTimeSubscriber = false)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocalOffer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "App Owner सेटिंग्स (रेट और डिस्काउंट ऑफर)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            ErrorBanner(message = errorMessage)

            // Base Plan Rates
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = monthlyInput,
                    onValueChange = { monthlyInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Monthly रेट (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("plan_monthly_price_input")
                )
                OutlinedTextField(
                    value = yearlyInput,
                    onValueChange = { yearlyInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Yearly रेट (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("plan_yearly_price_input")
                )
            }

            // Event Offer Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (eventEnabled) HoneyAmber.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Celebration,
                                contentDescription = null,
                                tint = HoneyAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "इवेंट / त्यौहार ऑफर",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "ऑन करने पर सभी प्लान का रेट कम होगा",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = eventEnabled,
                            onCheckedChange = { eventEnabled = it },
                            modifier = Modifier.testTag("event_offer_switch")
                        )
                    }

                    AnimatedVisibility(visible = eventEnabled) {
                        Column(
                            modifier = Modifier.padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "Festival 20%" to ("Festival Event Offer" to "20"),
                                    "New Year 30%" to ("New Year Special" to "30"),
                                    "Mega Event 50%" to ("Mega Event Sale" to "50")
                                ).forEach { (chipLabel, preset) ->
                                    SuggestionChip(
                                        onClick = {
                                            eventNameInput = preset.first
                                            eventDiscountInput = preset.second
                                        },
                                        label = {
                                            Text(
                                                text = chipLabel,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = HoneyAmberContainer.copy(alpha = 0.7f)
                                        )
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = eventNameInput,
                                    onValueChange = { eventNameInput = it },
                                    label = { Text("इवेंट का नाम") },
                                    placeholder = { Text("जैसे: Diwali Offer") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .testTag("plan_event_name_input")
                                )
                                OutlinedTextField(
                                    value = eventDiscountInput,
                                    onValueChange = { eventDiscountInput = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("छूट (%)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .testTag("plan_event_discount_input")
                                )
                            }
                        }
                    }
                }
            }

            // First-Time Subscriber Discount Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (firstTimeEnabled) HerbGreen.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = HerbGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "पहली बार सब्सक्रिप्शन डिस्काउंट",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "नए यूज़र को पहली बार लेने पर कम पैसा लगेगा",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = firstTimeEnabled,
                            onCheckedChange = { firstTimeEnabled = it },
                            modifier = Modifier.testTag("first_time_offer_switch")
                        )
                    }

                    AnimatedVisibility(visible = firstTimeEnabled) {
                        OutlinedTextField(
                            value = firstTimeDiscountInput,
                            onValueChange = { firstTimeDiscountInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("पहली बार यूज़र के लिए छूट (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .testTag("plan_first_time_discount_input")
                        )
                    }
                }
            }

            // Live Rate Preview
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = HerbGreenContainer,
                border = BorderStroke(1.dp, HerbGreen.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "लाइव सब्सक्रिप्शन रेट प्रीव्यू:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = HerbGreen
                    )
                    Text(
                        text = "पहली बार यूज़र: Monthly ₹${monthlyFirstTime.finalPrice} (मूल ₹${monthlyFirstTime.basePrice}) • Yearly ₹${yearlyFirstTime.finalPrice} (मूल ₹${yearlyFirstTime.basePrice})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "नियमित / रिन्यू यूज़र: Monthly ₹${monthlyRegular.finalPrice} • Yearly ₹${yearlyRegular.finalPrice}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Receiving UPI Details
            OutlinedTextField(
                value = receiverUpiInput,
                onValueChange = { receiverUpiInput = it },
                label = { Text("आपका Receiving UPI ID") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plan_receiver_upi_input")
            )
            OutlinedTextField(
                value = receiverNameInput,
                onValueChange = { receiverNameInput = it },
                label = { Text("अकाउंट होल्डर का नाम") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plan_receiver_name_input")
            )

            Button(
                onClick = {
                    val err = onSavePlanConfig(
                        monthlyInput,
                        yearlyInput,
                        receiverUpiInput,
                        receiverNameInput,
                        eventEnabled,
                        eventNameInput,
                        eventDiscountInput,
                        firstTimeEnabled,
                        firstTimeDiscountInput
                    )
                    errorMessage = err
                    if (err == null) {
                        onSaved()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_plan_settings_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("रेट और ऑफर सेटिंग्स सेव करें", fontWeight = FontWeight.Bold)
            }

            if (onPreviewSubscriptionPage != null) {
                OutlinedButton(
                    onClick = onPreviewSubscriptionPage,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, UpiCobalt.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("preview_subscription_offers_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = UpiCobalt,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "सब्सक्रिप्शन पेज पर ऑफर देखें",
                        color = UpiCobalt,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
