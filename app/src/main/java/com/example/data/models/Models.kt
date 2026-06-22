package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

data class WeightOption(
    val weight: String,
    val price: Double
) : Serializable

data class Product(
    val id: String,
    val name: String,
    val category: String,
    val options: List<WeightOption>,
    val tags: List<String> = emptyList(),
    val isFlashSale: Boolean = false,
    val originalPrice: Double? = null, // Used for discount computation
    val isCombo: Boolean = false,
    val description: String = ""
) : Serializable {
    val defaultPrice: Double
        get() = options.firstOrNull()?.price ?: 0.0

    val defaultWeight: String
        get() = options.firstOrNull()?.weight ?: ""
}

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val productName: String,
    val category: String,
    val weight: String,
    val pricePerUnit: Double,
    val quantity: Int,
    val imageResName: String = ""
) {
    val totalPrice: Double
        get() = pricePerUnit * quantity
}

@Entity(tableName = "placed_orders")
data class PlacedOrder(
    @PrimaryKey val orderId: String, // e.g. "CP-7281"
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val deliveryArea: String,
    val paymentMethod: String,
    val itemsSummary: String, // Text listing items
    val totalAmount: Double,
    val deliveryCharge: Double,
    val orderDate: Long = System.currentTimeMillis(),
    val status: String = "পেন্ডিং" // পেন্ডিং, প্রসেসিং, অন-দ্য-ওয়ে, ডেলিভারি সম্পন্ন
)
