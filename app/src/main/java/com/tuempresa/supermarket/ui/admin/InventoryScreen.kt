package com.tuempresa.supermarket.ui.admin

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.tuempresa.supermarket.ui.catalog.BarcodeScanner
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    viewModel: InventoryViewModel = hiltViewModel()
) {
    val products by viewModel.products.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val lowStockCount = products.count { it.stockQuantity < 5 }
    val context = LocalContext.current

    var showScanner by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<com.tuempresa.supermarket.domain.model.Product?>(null) }
    var scannedBarcode by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) showScanner = true
        else Toast.makeText(context, "Permiso denegado", Toast.LENGTH_SHORT).show()
    }

    if (showScanner) {
        Dialog(onDismissRequest = { showScanner = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                BarcodeScanner(onBarcodeDetected = { barcode ->
                    scannedBarcode = barcode
                    showScanner = false
                    showAddDialog = true
                })
                IconButton(onClick = { showScanner = false }, modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White)
                }
            }
        }
    }

    if (showAddDialog) {
        ProductFormDialog(
            title = "Añadir Producto",
            barcode = scannedBarcode,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, price, stock ->
                viewModel.addProduct(name, price, stock, scannedBarcode)
                showAddDialog = false
            }
        )
    }

    if (productToEdit != null) {
        ProductFormDialog(
            title = "Editar Producto",
            initialName = productToEdit!!.name,
            initialPrice = productToEdit!!.price.toString(),
            initialStock = productToEdit!!.stockQuantity.toString(),
            barcode = productToEdit!!.barcode,
            onDismiss = { productToEdit = null },
            onConfirm = { name, price, stock ->
                // Lógica de actualización real
                productToEdit = null
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.onSearchQueryChange(it) },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            placeholder = { Text("Buscar producto...", color = Color.Gray) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.Gray) },
            trailingIcon = {
                IconButton(onClick = { 
                    val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    if (permissionCheck == PackageManager.PERMISSION_GRANTED) showScanner = true
                    else permissionLauncher.launch(Manifest.permission.CAMERA)
                }) { Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = Color(0xFFFFD700)) }
            },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedContainerColor = Color(0xFF1A1A1A), unfocusedContainerColor = Color(0xFF1A1A1A), focusedBorderColor = Color(0xFFFFD700))
        )

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF1A1A1A)).padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("PRODUCTOS", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("${products.size}", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("STOCK BAJO", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("$lowStockCount", fontSize = 24.sp, fontWeight = FontWeight.Black, color = if (lowStockCount > 0) Color.Red else Color(0xFF84BF41))
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
            items(products) { product -> 
                InventoryProductCard(
                    product = product, 
                    onEditClick = { productToEdit = product },
                    onAdjustStock = { viewModel.adjustStock(product.id, it) },
                    onImageUpload = { viewModel.uploadProductImage(product.id, it) }
                ) 
            }
        }
    }
}

@Composable
fun InventoryProductCard(
    product: com.tuempresa.supermarket.domain.model.Product, 
    onEditClick: () -> Unit,
    onAdjustStock: (Int) -> Unit,
    onImageUpload: (Uri) -> Unit
) {
    val isLowStock = product.stockQuantity < 5
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { onImageUpload(it) }
    }
    
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)), shape = RoundedCornerShape(24.dp)) {
        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(70.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF2D2D2D)).clickable { launcher.launch("image/*") }, contentAlignment = Alignment.Center) {
                if (product.imageUrl.isEmpty()) {
                    Icon(Icons.Rounded.AddAPhoto, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(24.dp))
                } else {
                    AsyncImage(model = product.imageUrl, contentDescription = null, contentScale = ContentScale.Crop)
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                Text(
                    text = "S/ ${String.format(Locale.US, "%.2f", product.price)}", 
                    color = Color(0xFFFFD700), 
                    fontWeight = FontWeight.Bold
                )
                if (isLowStock) Text("REABASTECER", color = Color.Red, fontWeight = FontWeight.Black, fontSize = 10.sp)
            }
            
            IconButton(onClick = onEditClick) { Icon(Icons.Rounded.Edit, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp)) }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xFF2D2D2D)).padding(horizontal = 4.dp)) {
                IconButton(onClick = { onAdjustStock(-1) }) { Icon(Icons.Rounded.Remove, contentDescription = null, tint = Color.Red) }
                Text(product.stockQuantity.toString(), fontWeight = FontWeight.Black, fontSize = 16.sp, color = if (isLowStock) Color.Red else Color.White)
                IconButton(onClick = { onAdjustStock(1) }) { Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF84BF41)) }
            }
        }
    }
}

@Composable
fun ProductFormDialog(
    title: String,
    initialName: String = "",
    initialPrice: String = "",
    initialStock: String = "",
    barcode: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Int) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var price by remember { mutableStateOf(initialPrice) }
    var stock by remember { mutableStateOf(initialStock) }

    AlertDialog(
        onDismissRequest = onDismiss, 
        title = { Text(title, fontWeight = FontWeight.Black, color = Color.White) }, 
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (barcode.isNotEmpty()) Text("Cód: $barcode", color = Color(0xFFFFD700), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre del Producto") }, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD700)))
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Precio S/") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD700)))
                OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock inicial") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD700)))
            }
        }, 
        confirmButton = { 
            Button(
                onClick = { onConfirm(name, price.toDoubleOrNull() ?: 0.0, stock.toIntOrNull() ?: 0) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700))
            ) { Text("GUARDAR", color = Color.Black, fontWeight = FontWeight.Bold) } 
        },
        containerColor = Color(0xFF1A1A1A),
        shape = RoundedCornerShape(28.dp)
    )
}
