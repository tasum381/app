package com.example.data.repository

import com.example.data.local.ShopDao
import com.example.data.models.CartItem
import com.example.data.models.PlacedOrder
import kotlinx.coroutines.flow.Flow

class ShopRepository(private val shopDao: ShopDao) {

    val cartItems: Flow<List<CartItem>> = shopDao.getCartItems()
    val allOrders: Flow<List<PlacedOrder>> = shopDao.getAllOrders()

    suspend fun addToCart(item: CartItem) {
        val existing = shopDao.getCartItemByProductAndWeight(item.productId, item.weight)
        if (existing != null) {
            shopDao.updateCartItem(existing.copy(quantity = existing.quantity + item.quantity))
        } else {
            shopDao.insertCartItem(item)
        }
    }

    suspend fun updateCartQuantity(itemId: Int, quantity: Int) {
        if (quantity <= 0) {
            shopDao.deleteCartItem(itemId)
        } else {
            // We can search the list or verify. A query in Dao to update directly is also good.
            // But doing a direct object check or simple dao operations is very clean too.
        }
    }

    suspend fun incrementQuantity(item: CartItem) {
        shopDao.updateCartItem(item.copy(quantity = item.quantity + 1))
    }

    suspend fun decrementQuantity(item: CartItem) {
        if (item.quantity <= 1) {
            shopDao.deleteCartItem(item.id)
        } else {
            shopDao.updateCartItem(item.copy(quantity = item.quantity - 1))
        }
    }

    suspend fun removeFromCart(itemId: Int) {
        shopDao.deleteCartItem(itemId)
    }

    suspend fun clearCart() {
        shopDao.clearCart()
    }

    suspend fun placeOrder(order: PlacedOrder) {
        shopDao.insertOrder(order)
    }

    suspend fun getOrderById(orderId: String): PlacedOrder? {
        return shopDao.getOrderById(orderId)
    }
}
