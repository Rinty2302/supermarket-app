package com.tuempresa.supermarket.ui.pos

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tuempresa.supermarket.domain.model.CartItem
import com.tuempresa.supermarket.domain.model.Product
import com.tuempresa.supermarket.ui.admin.InventoryViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun POSScreen(
    inventoryViewModel: InventoryViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val allProducts by inventoryViewModel.products.collectAsState()
    val posItems = remember { mutableStateListOf<CartItem>() }
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current
    
    val total = posItems.sumOf { it.product.price * it.quantity }

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = { Text("PUNTO DE VENTA (POS)", fontWeight = FontWeight.Black, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = Color(0xFFFFD700))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black, titleContentColor = Color.White)
            )
        },
        bottomBar = {
            Surface(
                color = Color(0xFF111111),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TOTAL A COBRAR", color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(
                            text = "S/ ${String.format(Locale.US, "%.2f", total)}",
                            color = Color(0xFFFFD700),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            inventoryViewModel.completeSale(posItems, total)
                            Toast.makeText(context, "Venta Exitosa: S/ ${String.format(Locale.US, "%.2f", total)}", Toast.LENGTH_LONG).show()
                            posItems.clear()
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF84BF41)),
                        shape = RoundedCornerShape(16.dp),
                        enabled = posItems.isNotEmpty()
                    ) {
                        Text("FINALIZAR VENTA 🧾", color = Color.Black, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { query ->
                    searchQuery = query
                    val found = allProducts.find { it.barcode == query || it.name.equals(query, ignoreCase = true) }
                    if (found != null) {
                        if (found.stockQuantity > 0) {
                            val existing = posItems.find { it.product.id == found.id }
                            if (existing != null) {
                                val index = posItems.indexOf(existing)
                                posItems[index] = existing.copy(quantity = existing.quantity + 1)
                            } else {
                                posItems.add(CartItem(found, 1))
                            }
                            inventoryViewModel.adjustStock(found.id, -1)
                            searchQuery = "" 
                        } else {
                            Toast.makeText(context, "Sin stock disponible", Toast.LENGTH_SHORT).show()
                            searchQuery = ""
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                placeholder = { Text("Escanear o buscar producto...", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.Gray) },
                trailingIcon = { Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = Color(0xFFFFD700)) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF1A1A1A),
                    unfocusedContainerColor = Color(0xFF1A1A1A),
                    focusedBorderColor = Color(0xFFFFD700)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (posItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay productos en la transacción", color = Color.DarkGray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(posItems) { item ->
                        POSItemRow(
                            item = item,
                            onIncrease = {
                                val currentProd = allProducts.find { it.id == item.product.id }
                                if (currentProd != null && currentProd.stockQuantity > 0) {
                                    val index = posItems.indexOf(item)
                                    posItems[index] = item.copy(quantity = item.quantity + 1)
                                    inventoryViewModel.adjustStock(item.product.id, -1)
                                } else {
                                    Toast.makeText(context, "No hay más stock", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onDecrease = {
                                val index = posItems.indexOf(item)
                                if (item.quantity > 1) {
                                    posItems[index] = item.copy(quantity = item.quantity - 1)
                                    inventoryViewModel.adjustStock(item.product.id, 1)
                                } else {
                                    posItems.removeAt(index)
                                    inventoryViewModel.adjustStock(item.product.id, 1)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun POSItemRow(item: CartItem, onIncrease: () -> Unit, onDecrease: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.product.name, color = Color.White, fontWeight = FontWeight.Bold)
                Text(
                    text = "S/ ${String.format(Locale.US, "%.2f", item.product.price)} c/u", 
                    color = Color.Gray, 
                    fontSize = 12.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDecrease) {
                    Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = null, tint = Color.Red)
                }
                Text(item.quantity.toString(), color = Color.White, fontWeight = FontWeight.Bold)
                IconButton(onClick = onIncrease) {
                    Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, tint = Color(0xFF84BF41))
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "S/ ${String.format(Locale.US, "%.2f", item.product.price * item.quantity)}",
                color = Color.White,
                fontWeight = FontWeight.Black
            )
        }
    }
}
