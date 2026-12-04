package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.MenuItemEntity
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.TableQrEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuDao {
    @Query("SELECT * FROM menu_items ORDER BY id ASC")
    fun getAllMenuItems(): Flow<List<MenuItemEntity>>

    @Query("SELECT COUNT(*) FROM menu_items")
    suspend fun getMenuCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenuItem(item: MenuItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MenuItemEntity>)

    @Query("UPDATE menu_items SET available = :available WHERE id = :id")
    suspend fun updateAvailability(id: Long, available: Boolean)

    @Query("UPDATE menu_items SET imagePath = :imagePath WHERE id = :id")
    suspend fun updateImagePath(id: Long, imagePath: String)

    @Query("DELETE FROM menu_items WHERE id = :id")
    suspend fun deleteMenuItemById(id: Long)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAtEpoch DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Query("UPDATE orders SET status = :status WHERE id = :id")
    suspend fun updateOrderStatus(id: String, status: OrderStatus)

    @Query("UPDATE orders SET paymentStatus = :paymentStatus WHERE id = :id")
    suspend fun updatePaymentStatus(id: String, paymentStatus: PaymentStatus)

    @Query("UPDATE orders SET tipAmount = :tipAmount WHERE id = :id")
    suspend fun updateTipAmount(id: String, tipAmount: Int)

    @Query(
        "UPDATE orders SET paymentMethod = :method, paymentStatus = :paymentStatus, transactionId = :transactionId, tipAmount = :tipAmount WHERE id = :id"
    )
    suspend fun completeOrderPayment(
        id: String,
        method: PaymentMethod,
        paymentStatus: PaymentStatus,
        transactionId: String?,
        tipAmount: Int
    )

    @Query("DELETE FROM orders")
    suspend fun clearAllOrders()
}

@Dao
interface TableQrDao {
    @Query("SELECT * FROM table_qr_codes ORDER BY createdAtEpoch ASC")
    fun getAllTableQrs(): Flow<List<TableQrEntity>>

    @Query("SELECT COUNT(*) FROM table_qr_codes")
    suspend fun getTableQrCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTableQr(qr: TableQrEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(qrs: List<TableQrEntity>)
}
