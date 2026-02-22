package com.krishna.cofeeshop.model

object CartManager {
    private val cartItems = mutableListOf<Coffee>()

    fun addItem(item: Coffee) {
        cartItems.add(item)
    }

    fun getItems(): List<Coffee> = cartItems

    fun getCount(): Int = cartItems.size

    fun clearCart() {
        cartItems.clear()
    }

    fun getTotalPrice(): Double {
        return cartItems.sumOf { it.price }
    }
}
