package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.OrderItem
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class OrderConverters {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val orderItemListType = Types.newParameterizedType(
        List::class.java,
        OrderItem::class.java
    )
    private val orderItemAdapter = moshi.adapter<List<OrderItem>>(orderItemListType)

    @TypeConverter
    fun fromOrderItems(items: List<OrderItem>): String {
        return orderItemAdapter.toJson(items)
    }

    @TypeConverter
    fun toOrderItems(json: String): List<OrderItem> {
        return runCatching { orderItemAdapter.fromJson(json) }.getOrNull().orEmpty()
    }

    @TypeConverter
    fun fromOrderStatus(status: OrderStatus): String = status.name

    @TypeConverter
    fun toOrderStatus(value: String): OrderStatus =
        OrderStatus.entries.firstOrNull { it.name == value } ?: OrderStatus.NEW

    @TypeConverter
    fun fromPaymentMethod(method: PaymentMethod): String = method.name

    @TypeConverter
    fun toPaymentMethod(value: String): PaymentMethod =
        PaymentMethod.entries.firstOrNull { it.name == value } ?: PaymentMethod.UPI

    @TypeConverter
    fun fromPaymentStatus(status: PaymentStatus): String = status.name

    @TypeConverter
    fun toPaymentStatus(value: String): PaymentStatus =
        PaymentStatus.entries.firstOrNull { it.name == value } ?: PaymentStatus.PENDING
}
