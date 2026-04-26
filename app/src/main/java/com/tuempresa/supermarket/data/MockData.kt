package com.tuempresa.supermarket.data

import com.tuempresa.supermarket.domain.model.Product
import kotlinx.coroutines.flow.MutableStateFlow

object MockData {
    val yapeNumber = MutableStateFlow("9XXXXXXXX")
    val yapeName = MutableStateFlow("Jorge SuperMarket")
    val yapeQrUrl = MutableStateFlow("")

    val products = MutableStateFlow(listOf(
        Product("1", "7750885010015", "Lácteos", "Leche Gloria Azul (400g)", 4.20, "https://falabella.scene7.com/is/image/FalabellaPE/14104104_1", 24),
        Product("2", "7750123456789", "Abarrotes", "Arroz Costeño (1kg)", 4.80, "https://plazavea.vteximg.com.br/arquivos/ids/27555315-1000-1000/20111414.jpg", 50),
        Product("3", "7750987654321", "Abarrotes", "Aceite Primor Premium (1L)", 10.50, "https://plazavea.vteximg.com.br/arquivos/ids/27555333-1000-1000/20111432.jpg", 12),
        Product("4", "7750000000004", "Limpieza", "Detergente Bolívar (800g)", 9.90, "https://plazavea.vteximg.com.br/arquivos/ids/27555381-1000-1000/20111480.jpg", 10),
        Product("5", "7750000000005", "Carnes", "Filete de Pollo (500g)", 15.00, "https://plazavea.vteximg.com.br/arquivos/ids/173740/Filete-de-Pechuga-de-Pollo-sin-Piel-x-500-g.jpg", 15),
        Product("6", "7750000000006", "Lácteos", "Queso Edam Danlac", 12.50, "https://plazavea.vteximg.com.br/arquivos/ids/27555369-1000-1000/20111468.jpg", 8),
        Product("7", "7750000000007", "Frutas y Verduras", "Manzana Delicia kg", 5.50, "https://plazavea.vteximg.com.br/arquivos/ids/27555357-1000-1000/20111456.jpg", 30),
        Product("8", "7750000000008", "Abarrotes", "Azúcar Blanca 1kg", 4.50, "https://plazavea.vteximg.com.br/arquivos/ids/27555345-1000-1000/20111444.jpg", 40),
        Product("9", "7750000000009", "Carnes", "Res molida especial", 18.90, "https://plazavea.vteximg.com.br/arquivos/ids/27555405-1000-1000/20111504.jpg", 10),
        Product("10", "7750000000010", "Frutas y Verduras", "Tomate Marzano kg", 3.80, "https://plazavea.vteximg.com.br/arquivos/ids/27555417-1000-1000/20111516.jpg", 25)
    ))

    fun updateStock(productId: String, change: Int) {
        val currentList = products.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == productId }
        if (index != -1) {
            currentList[index] = currentList[index].copy(
                stockQuantity = currentList[index].stockQuantity + change
            )
            products.value = currentList
        }
    }
}
