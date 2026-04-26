package com.tuempresa.supermarket.ui.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuempresa.supermarket.domain.model.CartItem
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: CartViewModel,
    onCheckoutSuccess: () -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val total = cartItems.sumOf { it.product.price * it.quantity }
    var selectedMethod by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp)
    ) {
        Text(
            text = "Mi Carrito",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        if (cartItems.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("Tu carrito está vacío", color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(cartItems) { item ->
                    CartItemRow(item)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SECCIÓN DE PAGO: COLORES VIVOS Y LLAMATIVOS
        Text("Forma de pago", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PaymentMethodButton(
                name = "YAPE",
                icon = Icons.Rounded.AccountBalanceWallet,
                isSelected = selectedMethod == "YAPE",
                color = Color(0xFF8C3185), // Morado Vivo
                modifier = Modifier.weight(1f)
            ) { selectedMethod = "YAPE" }

            PaymentMethodButton(
                name = "CREDICARD",
                icon = Icons.Rounded.CreditCard,
                isSelected = selectedMethod == "CREDICARD",
                color = Color(0xFF007AFF), // Azul Vivo
                modifier = Modifier.weight(1f)
            ) { selectedMethod = "CREDICARD" }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111111)),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF222222))
        ) {
            Row(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("TOTAL", color = Color.Gray, fontWeight = FontWeight.Bold)
                Text(
                    text = "S/ ${String.format(Locale.US, "%.2f", total)}",
                    color = Color(0xFFFFD700), // Dorado
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // BOTÓN DE ACCIÓN VERDE NEÓN LLAMATIVO
        Button(
            onClick = { viewModel.checkout(onCheckoutSuccess) },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedMethod != null) Color(0xFF84BF41) else Color(0xFF222222), // Verde Lima
                contentColor = if (selectedMethod != null) Color.Black else Color.Gray
            ),
            shape = RoundedCornerShape(16.dp),
            enabled = cartItems.isNotEmpty() && selectedMethod != null
        ) {
            Text(
                "PAGAR AHORA", 
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun PaymentMethodButton(
    name: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(60.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) color else Color(0xFF111111)
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) Color.White else Color(0xFF333333)
        )
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                icon, 
                contentDescription = null, 
                tint = if (isSelected) Color.White else color, 
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                name, 
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f), 
                fontWeight = FontWeight.Black, 
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun CartItemRow(item: CartItem) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111111)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.product.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("S/ ${String.format(Locale.US, "%.2f", item.product.price)} c/u", color = Color.Gray, fontSize = 12.sp)
            }
            Text(
                text = "x${item.quantity}",
                color = Color(0xFF84BF41), // Verde Lima
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
        }
    }
}
