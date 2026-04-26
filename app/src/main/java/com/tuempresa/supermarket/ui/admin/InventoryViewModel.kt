package com.tuempresa.supermarket.ui.admin

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.storage.FirebaseStorage
import com.tuempresa.supermarket.data.MockData
import com.tuempresa.supermarket.domain.model.Product
import com.tuempresa.supermarket.domain.model.CartItem
import com.tuempresa.supermarket.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID
import java.util.Date
import javax.inject.Inject

data class SaleRecord(
    val id: String,
    val items: List<CartItem>,
    val total: Double,
    val timestamp: Long
)

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val repository: ProductRepository,
    private val storage: FirebaseStorage
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val products: StateFlow<List<Product>> = combine(
        MockData.products,
        _searchQuery
    ) { products, query ->
        if (query.isEmpty()) products
        else products.filter { it.name.contains(query, ignoreCase = true) || it.barcode.contains(query) }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _isUploading = MutableStateFlow(false)
    val isUploading: StateFlow<Boolean> = _isUploading

    private val _salesHistory = MutableStateFlow<List<SaleRecord>>(emptyList())
    val salesHistory: StateFlow<List<SaleRecord>> = _salesHistory

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun addProduct(name: String, price: Double, stock: Int, barcode: String) {
        val newProduct = Product(
            id = UUID.randomUUID().toString(),
            barcode = barcode,
            name = name,
            price = price,
            stockQuantity = stock,
            categoryId = "general"
        )
        val currentList = MockData.products.value.toMutableList()
        currentList.add(0, newProduct)
        MockData.products.value = currentList
    }

    fun adjustStock(productId: String, amount: Int) {
        val currentList = MockData.products.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == productId }
        if (index != -1) {
            val product = currentList[index]
            val newStock = (product.stockQuantity + amount).coerceAtLeast(0)
            currentList[index] = product.copy(stockQuantity = newStock)
            MockData.products.value = currentList
        }
    }

    fun completeSale(items: List<CartItem>, total: Double) {
        val sale = SaleRecord(
            id = UUID.randomUUID().toString(),
            items = items.toList(),
            total = total,
            timestamp = System.currentTimeMillis()
        )
        _salesHistory.value = _salesHistory.value + sale
        
        // El stock ya se redujo al añadir al "carrito" del POS, 
        // pero aquí confirmamos la transacción.
    }

    fun uploadProductImage(productId: String, uri: Uri) {
        viewModelScope.launch {
            _isUploading.value = true
            try {
                val storageRef = storage.reference.child("products/$productId.jpg")
                storageRef.putFile(uri).await()
                val downloadUrl = storageRef.downloadUrl.await().toString()
                val currentList = MockData.products.value.toMutableList()
                val index = currentList.indexOfFirst { it.id == productId }
                if (index != -1) {
                    currentList[index] = currentList[index].copy(imageUrl = downloadUrl)
                    MockData.products.value = currentList
                }
            } catch (e: Exception) {
            } finally {
                _isUploading.value = false
            }
        }
    }
}
