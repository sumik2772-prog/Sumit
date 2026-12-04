package com.example.data.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

enum class OrderStatus(val label: String) {
    NEW("New"),
    PREPARING("Preparing"),
    COMPLETED("Completed")
}

enum class PaymentMethod(val label: String) {
    UPI("UPI"),
    CASH_AT_TABLE("Cash at Table")
}

enum class PaymentStatus(val label: String) {
    PAID("Paid"),
    PENDING("Pending")
}

enum class PlanType(val label: String, val durationDays: Int) {
    MONTHLY("Monthly", 30),
    YEARLY("Yearly", 365)
}

@Immutable
@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val price: Int,
    val available: Boolean = true,
    val imagePath: String = ""
)

@Immutable
@JsonClass(generateAdapter = true)
data class OrderItem(
    val id: Long,
    val name: String,
    val price: Int,
    val quantity: Int
)

@Immutable
@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val tableName: String,
    val customerName: String,
    val items: List<OrderItem>,
    val total: Int,
    val tipAmount: Int = 0,
    val status: OrderStatus,
    val paymentMethod: PaymentMethod,
    val paymentStatus: PaymentStatus,
    val transactionId: String? = null,
    val createdAtLabel: String,
    val createdAtEpoch: Long
) {
    val grandTotal: Int
        get() = total + tipAmount
}

@Immutable
@Entity(tableName = "table_qr_codes")
data class TableQrEntity(
    @PrimaryKey val tableName: String,
    val tableLink: String,
    val createdAtEpoch: Long = System.currentTimeMillis()
)

@Immutable
data class SubscriptionPricing(
    val basePrice: Int,
    val finalPrice: Int,
    val totalSavings: Int,
    val eventApplied: Boolean,
    val eventDiscountAmount: Int,
    val firstTimeApplied: Boolean,
    val firstTimeDiscountAmount: Int
) {
    val hasDiscount: Boolean
        get() = finalPrice < basePrice
}

@Immutable
data class PlanConfig(
    val monthlyPrice: Int = 499,
    val yearlyPrice: Int = 4999,
    val receiverUpiId: String = "9572873396-2@axl",
    val receiverName: String = "Sumit Kumar Prasad",
    val eventOfferEnabled: Boolean = false,
    val eventOfferName: String = "Special Event Offer",
    val eventDiscountPercent: Int = 20,
    val firstTimeOfferEnabled: Boolean = true,
    val firstTimeDiscountPercent: Int = 25
) {
    fun basePriceFor(planType: PlanType): Int = when (planType) {
        PlanType.MONTHLY -> monthlyPrice
        PlanType.YEARLY -> yearlyPrice
    }

    fun calculatePricing(planType: PlanType, isFirstTimeSubscriber: Boolean): SubscriptionPricing {
        val base = basePriceFor(planType).coerceAtLeast(1)
        var running = base

        val eventPct = eventDiscountPercent.coerceIn(0, 90)
        val applyEvent = eventOfferEnabled && eventPct > 0
        val eventDiscountAmt = if (applyEvent) {
            ((running * eventPct) / 100).coerceAtLeast(if (running > 1) 1 else 0)
        } else {
            0
        }
        running = (running - eventDiscountAmt).coerceAtLeast(1)

        val firstPct = firstTimeDiscountPercent.coerceIn(0, 90)
        val applyFirstTime = isFirstTimeSubscriber && firstTimeOfferEnabled && firstPct > 0
        val firstDiscountAmt = if (applyFirstTime) {
            ((running * firstPct) / 100).coerceAtLeast(if (running > 1) 1 else 0)
        } else {
            0
        }
        val finalAmount = (running - firstDiscountAmt).coerceAtLeast(1)

        return SubscriptionPricing(
            basePrice = base,
            finalPrice = finalAmount,
            totalSavings = (base - finalAmount).coerceAtLeast(0),
            eventApplied = applyEvent && eventDiscountAmt > 0,
            eventDiscountAmount = eventDiscountAmt,
            firstTimeApplied = applyFirstTime && firstDiscountAmt > 0,
            firstTimeDiscountAmount = firstDiscountAmt
        )
    }
}

@Immutable
enum class AppThemePreset(
    val displayName: String,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val isDark: Boolean
) {
    SAFFRON_LIGHT("Saffron Warm", 0xFFFF6B2C, 0xFF059669, false),
    EMERALD_LIGHT("Emerald Fresh", 0xFF059669, 0xFF0EA5E9, false),
    ROYAL_BLUE_LIGHT("Royal Indigo", 0xFF2563EB, 0xFFF59E0B, false),
    ROSE_BERRY_LIGHT("Rose Berry", 0xFFE11D48, 0xFF7C3AED, false),
    MIDNIGHT_DARK("Midnight Dark", 0xFFFF7A3D, 0xFF34D399, true)
}

@Immutable
enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String
) {
    HINDI("hi", "हिन्दी", "Hindi"),
    ENGLISH("en", "English", "English"),
    TAMIL("ta", "தமிழ்", "Tamil"),
    TELUGU("te", "తెలుగు", "Telugu"),
    NEPALI("ne", "नेपाली", "Nepali"),
    CHINESE("zh", "中文", "Chinese"),
    MARATHI("mr", "मराठी", "Marathi"),
    BENGALI("bn", "বাংলা", "Bengali"),
    GUJARATI("gu", "ગુજરાતી", "Gujarati")
}

@Immutable
data class RestaurantProfile(
    val name: String = "Sumitfood",
    val ownerName: String = "Sumit Kumar Prasad",
    val mobile: String = "9572873396",
    val email: String = "owner@srgo.in",
    val password: String = "1234",
    val upiId: String = "9572873396-2@axl",
    val address: String = "",
    val city: String = "Patna",
    val gstOrFssai: String = "",
    val restaurantPhotoPath: String = "",
    val isSubscribed: Boolean = false,
    val hasEverSubscribed: Boolean = false,
    val planType: PlanType? = null,
    val subscriptionExpiry: String? = null,
    val isLoggedIn: Boolean = false
)
