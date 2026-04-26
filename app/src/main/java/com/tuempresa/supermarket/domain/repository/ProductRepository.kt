package com.tuempresa.supermarket.domain.repository

import com.tuempresa.supermarket.domain.model.Product

interface ProductRepository {
    suspend fun getAllProducts(): Result<List<Product>>
    suspend fun updateStock(productId: String, amount: Int): Result<Unit>
    suspend fun saveProduct(product: Product): Result<Unit>
}
