package com.tuempresa.supermarket.domain.model

data class CartItem(
    val product: Product,
    var quantity: Int = 1
) {
    val total: Double get() = (if (product.isOffer) product.offerPrice else product.price) * quantity
}
