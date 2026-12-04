package com.example.data.repository

import com.example.data.local.MenuDao
import com.example.data.local.OrderDao
import com.example.data.local.PreferencesRepository
import com.example.data.local.TableQrDao
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemePreset
import com.example.data.model.MenuItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.PlanConfig
import com.example.data.model.RestaurantProfile
import com.example.data.model.TableQrEntity
import com.example.util.UpiHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SrgoRepository(
    private val menuDao: MenuDao,
    private val orderDao: OrderDao,
    private val tableQrDao: TableQrDao,
    private val prefsRepo: PreferencesRepository
) {
    val menuItems: Flow<List<MenuItemEntity>> = menuDao.getAllMenuItems()
    val orders: Flow<List<OrderEntity>> = orderDao.getAllOrders()
    val tableQrCodes: Flow<List<TableQrEntity>> = tableQrDao.getAllTableQrs()
    val planConfig: Flow<PlanConfig> = prefsRepo.planConfig
    val restaurantProfile: Flow<RestaurantProfile> = prefsRepo.restaurantProfile
    val appTheme: Flow<AppThemePreset> = prefsRepo.appTheme
    val appLanguage: Flow<AppLanguage> = prefsRepo.appLanguage

    suspend fun ensureDefaultMenuSeeded() {
        val seeded = prefsRepo.isMenuSeeded.first()
        if (!seeded && menuDao.getMenuCount() == 0) {
            menuDao.insertAll(
                listOf(
                    MenuItemEntity(name = "Egg Roll", price = 55, available = true),
                    MenuItemEntity(name = "Paneer Tikka", price = 140, available = true),
                    MenuItemEntity(name = "Veg Biryani", price = 120, available = true)
                )
            )
            prefsRepo.markMenuSeeded()
        } else if (!seeded) {
            prefsRepo.markMenuSeeded()
        }
    }

    suspend fun ensureDefaultTableQrsSeeded() {
        val seeded = prefsRepo.isQrCodesSeeded.first()
        if (!seeded && tableQrDao.getTableQrCount() == 0) {
            val now = System.currentTimeMillis()
            tableQrDao.insertAll(
                listOf(
                    TableQrEntity(
                        tableName = "Table 1",
                        tableLink = UpiHelper.buildTableLink("Table 1"),
                        createdAtEpoch = now
                    ),
                    TableQrEntity(
                        tableName = "Table 2",
                        tableLink = UpiHelper.buildTableLink("Table 2"),
                        createdAtEpoch = now + 1L
                    )
                )
            )
            prefsRepo.markQrCodesSeeded()
        } else if (!seeded) {
            prefsRepo.markQrCodesSeeded()
        }
    }

    suspend fun saveTableQr(tableName: String) {
        val cleanName = tableName.trim()
        if (cleanName.isEmpty()) return
        tableQrDao.insertTableQr(
            TableQrEntity(
                tableName = cleanName,
                tableLink = UpiHelper.buildTableLink(cleanName),
                createdAtEpoch = System.currentTimeMillis()
            )
        )
    }

    suspend fun addDish(name: String, price: Int, imagePath: String = "") {
        menuDao.insertMenuItem(
            MenuItemEntity(
                name = name,
                price = price,
                available = true,
                imagePath = imagePath
            )
        )
    }

    suspend fun updateDishPhoto(id: Long, imagePath: String) {
        menuDao.updateImagePath(id = id, imagePath = imagePath)
    }

    suspend fun toggleDishAvailability(id: Long, currentlyAvailable: Boolean) {
        menuDao.updateAvailability(id = id, available = !currentlyAvailable)
    }

    suspend fun deleteDish(id: Long) {
        menuDao.deleteMenuItemById(id)
    }

    suspend fun placeOrder(order: OrderEntity) {
        orderDao.insertOrder(order)
    }

    suspend fun updateOrderStatus(orderId: String, nextStatus: OrderStatus) {
        orderDao.updateOrderStatus(orderId, nextStatus)
    }

    suspend fun markOrderPaid(orderId: String) {
        orderDao.updatePaymentStatus(orderId, PaymentStatus.PAID)
    }

    suspend fun updateOrderTip(orderId: String, tipAmount: Int) {
        orderDao.updateTipAmount(orderId, tipAmount.coerceAtLeast(0))
    }

    suspend fun completeOrderPayment(
        orderId: String,
        method: PaymentMethod,
        transactionId: String? = null,
        tipAmount: Int = 0
    ) {
        orderDao.completeOrderPayment(
            id = orderId,
            method = method,
            paymentStatus = PaymentStatus.PAID,
            transactionId = transactionId,
            tipAmount = tipAmount.coerceAtLeast(0)
        )
    }

    suspend fun selectCashAtTable(orderId: String, tipAmount: Int = 0) {
        orderDao.completeOrderPayment(
            id = orderId,
            method = PaymentMethod.CASH_AT_TABLE,
            paymentStatus = PaymentStatus.PENDING,
            transactionId = null,
            tipAmount = tipAmount.coerceAtLeast(0)
        )
    }

    suspend fun clearAllOrders() {
        orderDao.clearAllOrders()
    }

    suspend fun savePlanConfig(config: PlanConfig) {
        prefsRepo.savePlanConfig(config)
    }

    suspend fun saveProfile(profile: RestaurantProfile) {
        prefsRepo.saveProfile(profile)
    }

    suspend fun saveRestaurantPhoto(path: String) {
        prefsRepo.saveRestaurantPhotoPath(path)
    }

    suspend fun setLoggedIn(loggedIn: Boolean) {
        prefsRepo.setLoggedIn(loggedIn)
    }

    suspend fun saveAppTheme(themePreset: AppThemePreset) {
        prefsRepo.saveAppTheme(themePreset)
    }

    suspend fun saveAppLanguage(language: AppLanguage) {
        prefsRepo.saveAppLanguage(language)
    }
}
