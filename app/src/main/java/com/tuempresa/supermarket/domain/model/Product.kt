package com.tuempresa.supermarket.domain.model

import com.google.firebase.firestore.DocumentId

data class Product(
    @DocumentId val id: String = "",
    val barcode: String = "",
    val categoryId: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val stockQuantity: Int = 0,
    val isOffer: Boolean = false,
    val offerPrice: Double = 0.0
) {

    // 🔥 PRECIO FINAL AUTOMÁTICO
    fun getFinalPrice(): Double {
        return if (isOffer && offerPrice > 0) offerPrice else price
    }

    // 🔥 VALIDAR STOCK
    fun isInStock(): Boolean {
        return stockQuantity > 0
    }

    // 🔥 REDUCIR STOCK (PARA POS)
    fun reduceStock(): Product {
        return if (stockQuantity > 0) {
            this.copy(stockQuantity = stockQuantity - 1)
        } else {
            this
        }
    }
}