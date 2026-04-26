package com.tuempresa.supermarket.domain.model

import com.google.firebase.firestore.DocumentId

data class Category(
    @DocumentId val id: String = "",
    val name: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val order: Int = 0 // Para ordenar qué pasillo sale primero en la app
)
