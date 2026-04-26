package com.tuempresa.supermarket.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.tuempresa.supermarket.domain.model.Category
import com.tuempresa.supermarket.domain.repository.CategoryRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : CategoryRepository {

    override suspend fun getCategories(): Result<List<Category>> {
        return try {
            // Buscamos la colección "categories" y la ordenamos por el campo "order"
            val snapshot = firestore.collection("categories")
                .orderBy("order")
                .get()
                .await()

            val categories = snapshot.toObjects(Category::class.java)
            Result.success(categories)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

