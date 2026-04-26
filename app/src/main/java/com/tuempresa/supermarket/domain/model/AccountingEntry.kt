package com.tuempresa.supermarket.domain.model

import java.util.Date

data class AccountingEntry(
    val id: String = "",
    val type: String = "EXPENSE", // "INCOME" o "EXPENSE"
    val category: String = "",
    val amount: Double = 0.0,
    val description: String = "",
    val date: Date = Date()
)
