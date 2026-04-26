package com.tuempresa.supermarket.domain.model

import com.google.firebase.firestore.DocumentId

data class User(
    @DocumentId val id: String = "",
    val name: String = "",
    val username: String = "",
    val email: String = "",
    val role: String = "CUSTOMER", // "ADMIN", "CASHIER", "RESTOCKER", "CUSTOMER"
    val pin: String = "",
    val phoneNumber: String = "",
    val profileImageUrl: String = ""
)
