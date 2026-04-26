package com.tuempresa.supermarket.data.repository

import com.tuempresa.supermarket.domain.model.AccountingEntry
import com.tuempresa.supermarket.domain.repository.AccountingRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountingRepositoryImpl @Inject constructor() : AccountingRepository {
    private val entries = mutableListOf<AccountingEntry>()

    override suspend fun getEntries(): Result<List<AccountingEntry>> {
        return Result.success(entries)
    }

    override suspend fun addEntry(entry: AccountingEntry): Result<Unit> {
        entries.add(0, entry)
        return Result.success(Unit)
    }
}
