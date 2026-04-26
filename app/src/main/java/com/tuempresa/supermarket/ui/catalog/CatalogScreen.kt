package com.tuempresa.supermarket.ui.catalog

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ListAlt
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.tuempresa.supermarket.domain.model.Product
import com.tuempresa.supermarket.ui.admin.InventoryViewModel
import com.tuempresa.supermarket.ui.auth.AuthViewModel
import com.tuempresa.supermarket.ui.cart.CartViewModel
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CatalogScreen(
    inventoryViewModel: InventoryViewModel = hiltViewModel(),
    cartViewModel: CartViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),
    onNavigateToCart: () -> Unit
) {
    val allProducts by inventoryViewModel.products.collectAsState()
    val searchQuery by inventoryViewModel.searchQuery.collectAsState()
    val cartItems by cartViewModel.cartItems.collectAsState()
    val cartCount = cartItems.sumOf { it.quantity }
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val context = LocalContext.current

    var selectedCategory by remember { mutableStateOf("🏪 Todos") }
    val categories = listOf("🏪 Todos", "🥩 Carnes", "🥦 Verduras", "🐟 Pescados", "🥛 Lácteos", "🥖 Panadería")
    var productToSelectQuantity by remember { mutableStateOf<Product?>(null) }
    var showScanner by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) showScanner = true
        else Toast.makeText(context, "Permiso denegado", Toast.LENGTH_SHORT).show()
    }

    val filteredProducts = remember(allProducts, selectedCategory, searchQuery) {
        allProducts.filter { product ->
            val matchesSearch = product.name.contains(searchQuery, ignoreCase = true)
            val cleanCategory = if (selectedCategory == "🏪 Todos") "Todos" else selectedCategory.drop(2).trim()
            val matchesCategory = if (cleanCategory == "Todos") true else product.categoryId == cleanCategory
            matchesSearch && matchesCategory
        }
    }

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            Column(modifier = Modifier.background(Color.Black).padding(bottom = 8.dp)) {
                TopAppBar(
                    title = { Text("Super Market JORGE", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color(0xFFFFD700)) },
                    actions = {
                        Box(modifier = Modifier.padding(end = 16.dp)) {
                            IconButton(onClick = onNavigateToCart, modifier = Modifier.background(Color(0xFF1A1A1A), CircleShape)) {
                                Icon(Icons.Rounded.ShoppingCart, contentDescription = null, tint = Color.White)
                            }
                            if (cartCount > 0) {
                                Badge(modifier = Modifier.align(Alignment.TopEnd), containerColor = Color.Red) {
                                    Text(cartCount.toString(), color = Color.White)
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
                )
                
                SearchBarElite(
                    query = searchQuery,
                    onQueryChange = { inventoryViewModel.onSearchQueryChange(it) },
                    onScanClick = {
                        when (PackageManager.PERMISSION_GRANTED) {
                            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) -> showScanner = true
                            else -> permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                )
            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. ACCESOS RÁPIDOS
            if (isLoggedIn) {
                item(span = { GridItemSpan(2) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickAccessCard(
                            modifier = Modifier.weight(1f),
                            title = "Compras Pasadas",
                            icon = Icons.Rounded.History,
                            color = Color(0xFF007AFF)
                        )
                        QuickAccessCard(
                            modifier = Modifier.weight(1f),
                            title = "Lista de Compras",
                            icon = Icons.AutoMirrored.Rounded.ListAlt,
                            color = Color(0xFFFFD700)
                        )
                    }
                }
            }

            // 2. COLECCIONES CIRCULARES LLAMATIVAS
            item(span = { GridItemSpan(2) }) {
                Column(modifier = Modifier.padding(bottom = 20.dp)) {
                    Text(
                        text = "Colecciones",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(categories) { category ->
                            CategoryCircleEliteItem(
                                category = category,
                                isSelected = selectedCategory == category,
                                onSelect = { selectedCategory = category }
                            )
                        }
                    }
                }
            }

            item(span = { GridItemSpan(2) }) { PromosCarouselElite() }
            
            items(filteredProducts) { product ->
                StopShopEliteCard(product) {
                    productToSelectQuantity = product
                }
            }
        }
    }

    if (productToSelectQuantity != null) {
        QuantityDialog(
            product = productToSelectQuantity!!,
            onDismiss = { productToSelectQuantity = null },
            onConfirm = { quantity ->
                cartViewModel.addToCart(com.tuempresa.supermarket.domain.model.CartItem(productToSelectQuantity!!, quantity))
                productToSelectQuantity = null
            }
        )
    }

    if (showScanner) {
        Dialog(
            onDismissRequest = { showScanner = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                BarcodeScanner(onBarcodeDetected = { barcode ->
                    val foundProduct = allProducts.find { it.barcode == barcode }
                    if (foundProduct != null) {
                        productToSelectQuantity = foundProduct
                        showScanner = false
                    } else {
                        inventoryViewModel.onSearchQueryChange(barcode)
                        showScanner = false
                    }
                })
                IconButton(onClick = { showScanner = false }, modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun CategoryCircleEliteItem(category: String, isSelected: Boolean, onSelect: () -> Unit) {
    val emoji = category.take(2).trim()
    val name = category.drop(2).trim()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onSelect() }.width(85.dp)
    ) {
        Box(
            modifier = Modifier
                .size(75.dp)
                .clip(CircleShape)
                .background(if (isSelected) Color(0xFFFFD700) else Color(0xFF1A1A1A))
                .border(width = if (isSelected) 3.dp else 1.dp, color = if (isSelected) Color.White else Color(0xFF333333), shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 34.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = name,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun QuickAccessCard(modifier: Modifier = Modifier, title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Card(
        modifier = modifier.height(60.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(color.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
fun QuantityDialog(product: Product, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var quantity by remember { mutableIntStateOf(1) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Cuántos llevarás?", fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(product.name, color = Color.LightGray, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (quantity > 1) quantity-- }) { Icon(Icons.Rounded.Remove, contentDescription = null, tint = Color.Red) }
                    Text(quantity.toString(), fontSize = 24.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 24.dp), color = Color.White)
                    IconButton(onClick = { quantity++ }) { Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF007AFF)) }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(quantity) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700))) {
                Text("AÑADIR", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color(0xFF1A1A1A)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PromosCarouselElite() {
    val promos = listOf(
        "https://falabella.scene7.com/is/image/FalabellaPE/14104104_1",
        "https://plazavea.vteximg.com.br/arquivos/ids/27555315-1000-1000/20111414.jpg",
        "https://plazavea.vteximg.com.br/arquivos/ids/27555333-1000-1000/20111432.jpg"
    )
    val pagerState = rememberPagerState(pageCount = { promos.size })
    LaunchedEffect(Unit) {
        while(true) {
            delay(4000)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % promos.size)
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 24.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.height(180.dp).clip(RoundedCornerShape(24.dp)),
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp
        ) { page ->
            Card(
                modifier = Modifier.graphicsLayer {
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                    lerp(start = 0.92f, stop = 1f, fraction = 1f - pageOffset.coerceIn(0f, 1f)).also { scale ->
                        scaleX = scale
                        scaleY = scale
                    }
                },
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                AsyncImage(model = promos[page], contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
        }
        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(promos.size) { i ->
                Box(Modifier.size(if(pagerState.currentPage == i) 14.dp else 6.dp, 6.dp).clip(CircleShape).background(if(pagerState.currentPage == i) Color(0xFFFFD700) else Color.DarkGray))
            }
        }
    }
}

@Composable
fun SearchBarElite(query: String, onQueryChange: (String) -> Unit, onScanClick: () -> Unit) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(56.dp),
        placeholder = { Text("¿Qué producto buscas?", fontSize = 14.sp, color = Color.Gray) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF007AFF)) },
        trailingIcon = {
            IconButton(onClick = onScanClick) {
                Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan", tint = Color(0xFFFFD700))
            }
        },
        shape = RoundedCornerShape(28.dp),
        colors = TextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = Color(0xFF1A1A1A),
            unfocusedContainerColor = Color(0xFF1A1A1A),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        singleLine = true
    )
}

@Composable
fun StopShopEliteCard(product: Product, onAddClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(12.dp)) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(115.dp).clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2, minLines = 2, color = Color.White)
                Text(
                    text = "S/ ${String.format(Locale.US, "%.2f", product.price)}",
                    fontWeight = FontWeight.ExtraBold, 
                    fontSize = 18.sp, 
                    color = Color(0xFFFFD700)
                )
            }
            Surface(
                modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp).size(36.dp).clickable { onAddClick() },
                shape = CircleShape,
                color = Color(0xFF007AFF)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.padding(6.dp))
            }
        }
    }
}
