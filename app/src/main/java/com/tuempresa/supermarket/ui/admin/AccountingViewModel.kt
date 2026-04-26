package com.tuempresa.supermarket.ui.admin

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.storage.FirebaseStorage
import com.tuempresa.supermarket.data.MockData
import com.tuempresa.supermarket.domain.model.AccountingEntry
import com.tuempresa.supermarket.domain.repository.AccountingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class AccountingViewModel @Inject constructor(
    private val repository: AccountingRepository,
    private val storage: FirebaseStorage
) : ViewModel() {

    private val _entries = MutableStateFlow<List<AccountingEntry>>(emptyList())
    val entries: StateFlow<List<AccountingEntry>> = _entries

    val yapeNumber: StateFlow<String> = MockData.yapeNumber
    val yapeName: StateFlow<String> = MockData.yapeName
    val yapeQrUrl: StateFlow<String> = MockData.yapeQrUrl

    init {
        loadEntries()
    }

    fun loadEntries() {
        viewModelScope.launch {
            repository.getEntries().onSuccess {
                _entries.value = it
            }
        }
    }

    fun updateYapeInfo(number: String, name: String, qrUri: Uri?) {
        viewModelScope.launch {
            MockData.yapeNumber.value = number
            MockData.yapeName.value = name
            
            qrUri?.let { uri ->
                try {
                    val storageRef = storage.reference.child("admin/yape_qr.jpg")
                    storageRef.putFile(uri).await()
                    val downloadUrl = storageRef.downloadUrl.await().toString()
                    MockData.yapeQrUrl.value = downloadUrl
                } catch (e: Exception) {
                }
            }
        }
    }

    fun addEntry(type: String, category: String, amount: Double, description: String) {
        val newEntry = AccountingEntry(
            id = System.currentTimeMillis().toString(),
            type = type,
            category = category,
            amount = amount,
            description = description,
            date = Date()
        )
        _entries.value = listOf(newEntry) + _entries.value

        viewModelScope.launch {
            repository.addEntry(newEntry)
        }
    }

    fun getTotalIncome(): Double = _entries.value.filter { it.type == "INCOME" }.sumOf { it.amount }
    fun getTotalExpense(): Double = _entries.value.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    fun getNetProfit(): Double = getTotalIncome() - getTotalExpense()

    fun getDailyReport(): DailyReport {
        val today = Calendar.getInstance()
        val todayEntries = _entries.value.filter { entry ->
            val entryDate = Calendar.getInstance().apply { time = entry.date }
            entryDate.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) &&
            entryDate.get(Calendar.YEAR) == today.get(Calendar.YEAR)
        }

        val sales = todayEntries.filter { it.type == "INCOME" }.sumOf { it.amount }
        val expenses = todayEntries.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        return DailyReport(sales, expenses, sales - expenses)
    }

    fun getLast7DaysReport(): List<Pair<String, Double>> {
        val calendar = Calendar.getInstance()
        val report = mutableListOf<Pair<String, Double>>()
        
        for (i in 0..6) {
            val dayEntries = _entries.value.filter { entry ->
                val entryDate = Calendar.getInstance().apply { time = entry.date }
                entryDate.get(Calendar.DAY_OF_YEAR) == calendar.get(Calendar.DAY_OF_YEAR) &&
                entryDate.get(Calendar.YEAR) == calendar.get(Calendar.YEAR)
            }
            val profit = dayEntries.filter { it.type == "INCOME" }.sumOf { it.amount } -
                         dayEntries.filter { it.type == "EXPENSE" }.sumOf { it.amount }
            
            val dayName = when (calendar.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> "Lun"
                Calendar.TUESDAY -> "Mar"
                Calendar.WEDNESDAY -> "Mié"
                Calendar.THURSDAY -> "Jue"
                Calendar.FRIDAY -> "Vie"
                Calendar.SATURDAY -> "Sáb"
                else -> "Dom"
            }
            report.add(0, dayName to profit)
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        return report
    }
}

data class DailyReport(
    val totalSales: Double,
    val totalExpenses: Double,
    val netProfit: Double
)
