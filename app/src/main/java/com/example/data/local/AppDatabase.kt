package com.example.data.local

import androidx.room.*
import com.example.data.models.CartItem
import com.example.data.models.PlacedOrder
import kotlinx.coroutines.flow.Flow

@Dao
interface ShopDao {

    // --- Cart operations ---
    @Query("SELECT * FROM cart_items")
    fun getCartItems(): Flow<List<CartItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItem)

    @Update
    suspend fun updateCartItem(item: CartItem)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun deleteCartItem(id: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    @Query("SELECT * FROM cart_items WHERE productId = :productId AND weight = :weight LIMIT 1")
    suspend fun getCartItemByProductAndWeight(productId: String, weight: String): CartItem?

    // --- Order operations ---
    @Query("SELECT * FROM placed_orders ORDER BY orderDate DESC")
    fun getAllOrders(): Flow<List<PlacedOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: PlacedOrder)

    @Query("SELECT * FROM placed_orders WHERE orderId = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: String): PlacedOrder?
}

@Database(entities = [CartItem::class, PlacedOrder::class], version = 1, exportSchema = false)
abstract class ShopDatabase : RoomDatabase() {
    abstract fun shopDao(): ShopDao
}
