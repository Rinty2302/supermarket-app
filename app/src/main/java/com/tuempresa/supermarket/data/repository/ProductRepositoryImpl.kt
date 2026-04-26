package com.tuempresa.supermarket.data.repository

import com.tuempresa.supermarket.domain.model.Product
import com.tuempresa.supermarket.domain.repository.ProductRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor() : ProductRepository {
    private val products = mutableListOf<Product>()

    override suspend fun getAllProducts(): Result<List<Product>> {
        return Result.success(products)
    }

    override suspend fun updateStock(productId: String, amount: Int): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun saveProduct(product: Product): Result<Unit> {
        products.add(product)
        return Result.success(Unit)
    }
}
