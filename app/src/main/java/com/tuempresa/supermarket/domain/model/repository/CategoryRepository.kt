package com.tuempresa.supermarket.domain.repository

import com.tuempresa.supermarket.domain.model.Category

interface CategoryRepository {
    suspend fun getCategories(): Result<List<Category>>
}
