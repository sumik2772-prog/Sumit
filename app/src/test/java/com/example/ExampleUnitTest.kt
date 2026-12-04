package com.example

import com.example.data.local.OrderConverters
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
import com.example.ui.OrderFilter
import com.example.ui.OtpPurpose
import com.example.ui.OtpSession
import com.example.ui.SrgoUiState
import com.example.ui.i18n.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun cartItems_and_cartTotal_ignoreUnavailableItems() {
    val menu = listOf(
      MenuItemEntity(id = 1L, name = "Egg Roll", price = 55, available = true),
      MenuItemEntity(id = 2L, name = "Paneer Tikka", price = 140, available = false)
    )
    val state = SrgoUiState(
      menuItems = menu,
      cart = mapOf(1L to 2, 2L to 3)
    )
    assertEquals(1, state.cartItems.size)
    assertEquals(110, state.cartTotal)
  }

  @Test
  fun filteredOrders_and_paymentTotals_workCorrectly() {
    val orders = listOf(
      OrderEntity(
        id = "1001",
        tableName = "Table 1",
        customerName = "Rahul",
        items = listOf(OrderItem(1L, "Egg Roll", 55, 2)),
        total = 110,
        status = OrderStatus.NEW,
        paymentMethod = PaymentMethod.UPI,
        paymentStatus = PaymentStatus.PAID,
        transactionId = "UTR123",
        createdAtLabel = "12:00 PM",
        createdAtEpoch = 200L
      ),
      OrderEntity(
        id = "1002",
        tableName = "Table 4",
        customerName = "Amit",
        items = listOf(OrderItem(3L, "Veg Biryani", 120, 1)),
        total = 120,
        status = OrderStatus.COMPLETED,
        paymentMethod = PaymentMethod.CASH_AT_TABLE,
        paymentStatus = PaymentStatus.PENDING,
        transactionId = null,
        createdAtLabel = "12:15 PM",
        createdAtEpoch = 300L
      )
    )
    val state = SrgoUiState(
      orders = orders,
      orderSearch = "table 4",
      orderFilter = OrderFilter.COMPLETED
    )
    assertEquals(1, state.activeOrderCount)
    assertEquals(110, state.totalPaidAmount)
    assertEquals(120, state.totalPendingAmount)
    assertEquals(1, state.filteredOrders.size)
    assertEquals("1002", state.filteredOrders.first().id)
  }

  @Test
  fun orderConverters_roundTrip_orderItems() {
    val converters = OrderConverters()
    val items = listOf(OrderItem(1L, "Egg Roll", 55, 2), OrderItem(3L, "Veg Biryani", 120, 1))
    val json = converters.fromOrderItems(items)
    val decoded = converters.toOrderItems(json)
    assertEquals(items, decoded)
  }

  @Test
  fun upiResponseParser_handlesNullIntentSafely() {
    val result = com.example.util.UpiHelper.parseUpiResponse(null)
    assertEquals(com.example.util.UpiResultStatus.UNKNOWN, result.status)
  }

  @Test
  fun planConfig_calculatesEventAndFirstTimeDiscountsCorrectly() {
    val config = PlanConfig(
      monthlyPrice = 500,
      yearlyPrice = 5000,
      eventOfferEnabled = true,
      eventOfferName = "Diwali Event",
      eventDiscountPercent = 20,
      firstTimeOfferEnabled = true,
      firstTimeDiscountPercent = 25
    )

    // First-time user during event: 500 -> 400 (20% event) -> 300 (25% first-time)
    val firstTimeEvent = config.calculatePricing(PlanType.MONTHLY, isFirstTimeSubscriber = true)
    assertEquals(500, firstTimeEvent.basePrice)
    assertEquals(300, firstTimeEvent.finalPrice)
    assertEquals(200, firstTimeEvent.totalSavings)
    assertTrue(firstTimeEvent.eventApplied)
    assertTrue(firstTimeEvent.firstTimeApplied)

    // Returning user during event: 500 -> 400 (20% event only)
    val regularEvent = config.calculatePricing(PlanType.MONTHLY, isFirstTimeSubscriber = false)
    assertEquals(400, regularEvent.finalPrice)
    assertTrue(regularEvent.eventApplied)
    assertFalse(regularEvent.firstTimeApplied)

    // Returning user with event disabled: full price 5000
    val noOffer = config.copy(eventOfferEnabled = false)
      .calculatePricing(PlanType.YEARLY, isFirstTimeSubscriber = false)
    assertEquals(5000, noOffer.finalPrice)
    assertFalse(noOffer.hasDiscount)
  }

  @Test
  fun orderGrandTotal_includesWaiterTip() {
    val orderWithTip = OrderEntity(
      id = "1003",
      tableName = "Table 2",
      customerName = "Priya",
      items = listOf(OrderItem(1L, "Egg Roll", 55, 2)),
      total = 110,
      tipAmount = 20,
      status = OrderStatus.NEW,
      paymentMethod = PaymentMethod.UPI,
      paymentStatus = PaymentStatus.PAID,
      createdAtLabel = "01:00 PM",
      createdAtEpoch = 400L
    )
    assertEquals(130, orderWithTip.grandTotal)
    val state = SrgoUiState(orders = listOf(orderWithTip))
    assertEquals(130, state.totalPaidAmount)
  }

  @Test
  fun allLanguages_provideNonEmptyTranslations_and_themesExist() {
    val requiredCodes = setOf("hi", "en", "ta", "te", "ne", "zh", "mr", "bn", "gu")
    assertEquals(requiredCodes, AppLanguage.entries.map { it.code }.toSet())

    AppLanguage.entries.forEach { lang ->
      val s = stringsFor(lang)
      assertTrue(s.accountTitle.isNotBlank())
      assertTrue(s.themeTitle.isNotBlank())
      assertTrue(s.languageTitle.isNotBlank())
      assertTrue(s.ownerDetailsTitle.isNotBlank())
      assertTrue(s.selectMenu.isNotBlank())
      assertTrue(s.loginWithOtp.isNotBlank())
      assertTrue(s.loginWithPassword.isNotBlank())
      assertTrue(s.forgotPassword.isNotBlank())
      assertTrue(s.sendOtp.isNotBlank())
      assertTrue(s.resendOtp.isNotBlank())
      assertTrue(s.enterOtpLabel.isNotBlank())
      assertTrue(s.verifyAndSignIn.isNotBlank())
      assertTrue(s.resetPasswordTitle.isNotBlank())
      assertTrue(s.newPasswordLabel.isNotBlank())
      assertTrue(s.confirmPasswordLabel.isNotBlank())
      assertTrue(s.resetPasswordBtn.isNotBlank())
      assertTrue(s.backToSignIn.isNotBlank())
    }

    assertTrue(AppThemePreset.entries.size >= 5)
    assertTrue(AppThemePreset.entries.any { it.isDark })
    assertTrue(AppThemePreset.entries.any { !it.isDark })

    val profile = RestaurantProfile()
    assertTrue(profile.ownerName.isNotBlank())
    assertTrue(profile.email.isNotBlank())
  }

  @Test
  fun otpSession_state_holdsPurposeAndCode() {
    val loginSession = OtpSession(
      mobile = "9572873396",
      code = "482910",
      purpose = OtpPurpose.LOGIN,
      expiresAtEpoch = 999999999L
    )
    val state = SrgoUiState(otpSession = loginSession)
    assertNotNull(state.otpSession)
    assertEquals(OtpPurpose.LOGIN, state.otpSession?.purpose)
    assertEquals("482910", state.otpSession?.code)

    val resetSession = loginSession.copy(purpose = OtpPurpose.RESET_PASSWORD)
    assertEquals(OtpPurpose.RESET_PASSWORD, resetSession.purpose)
  }

  @Test
  fun foodPhotoHelper_mapsDishesToBundledDrawables() {
    assertEquals(
      R.drawable.img_food_egg_roll,
      com.example.util.FoodPhotoHelper.defaultDrawableForDish("Egg Roll")
    )
    assertEquals(
      R.drawable.img_food_paneer_tikka,
      com.example.util.FoodPhotoHelper.defaultDrawableForDish("Paneer Tikka")
    )
    assertEquals(
      R.drawable.img_food_veg_biryani,
      com.example.util.FoodPhotoHelper.defaultDrawableForDish("Veg Biryani")
    )
    assertEquals(
      R.drawable.img_food_special_platter,
      com.example.util.FoodPhotoHelper.defaultDrawableForDish("Special Thali")
    )
  }
}
