package com.tuempresa.supermarket.domain.repository

import com.tuempresa.supermarket.domain.model.AccountingEntry

interface AccountingRepository {
    suspend fun getEntries(): Result<List<AccountingEntry>>
    suspend fun addEntry(entry: AccountingEntry): Result<Unit>
}
