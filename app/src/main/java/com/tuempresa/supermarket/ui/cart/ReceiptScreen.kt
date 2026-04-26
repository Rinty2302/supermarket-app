package com.tuempresa.supermarket.ui.cart

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuempresa.supermarket.domain.model.CartItem
import com.tuempresa.supermarket.ui.auth.AuthViewModel
import com.tuempresa.supermarket.ui.theme.PurpleYape
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptScreen(
    items: List<CartItem>,
    total: Double,
    authViewModel: AuthViewModel,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
    val subtotal = total / 1.18
    val igv = total - subtotal
    
    // Obtenemos los datos del usuario logueado (Jorge o el cliente)
    val userRole by authViewModel.userRole.collectAsState()
    val clientName = if (userRole == "ADMIN") "Jorge (Admin)" else "Cliente de Super Market"
    val clientEmail = if (userRole == "ADMIN") "jorge@supermarket.com" else "cliente@email.com"

    Scaffold(
        containerColor = Color.Black,
        bottomBar = {
            Column(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = {
                        val itemsText = items.joinToString("\n") { "${it.product.name} x${it.quantity} - S/ ${String.format("%.2f", it.total)}" }
                        val shareText = """
                            🛒 *SUPER MARKET JORGE - RECIBO*
                            👤 Cliente: $clientName
                            📧 Email: $clientEmail
                            🗓️ Fecha: $date
                            ----------------------------------
                            $itemsText
                            ----------------------------------
                            💰 *TOTAL: S/ ${String.format("%.2f", total)}*
                            ✅ ¡Gracias por preferirnos!
                        """.trimIndent()
                        
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Compartir Recibo"))
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PurpleYape),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("COMPARTIR RECIBO", fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                TextButton(
                    onClick = onFinished,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("VOLVER A LA TIENDA", color = Color.Gray)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(80.dp))
            
            Text("¡Pago Exitoso!", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 16.dp))
            Text("Super Market Jorge", color = Color.Gray, fontSize = 14.sp)

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("DATOS DEL CLIENTE", color = Color(0xFFFFD700), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Nombre: $clientName", color = Color.White, fontSize = 14.sp)
                    Text("Email: $clientEmail", color = Color.Gray, fontSize = 12.sp)
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFF333333))
                    
                    Text("DETALLE DE COMPRA", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyColumn(modifier = Modifier.heightIn(max = 180.dp)) {
                        items(items) { item ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${item.product.name} x${item.quantity}", color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                Text("S/ ${String.format("%.2f", item.total)}", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFF333333))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("TOTAL", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        Text("S/ ${String.format("%.2f", total)}", color = PurpleYape, fontWeight = FontWeight.Black, fontSize = 22.sp)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("El recibo digital ha sido generado para tu seguridad.", color = Color.DarkGray, fontSize = 12.sp, textAlign = TextAlign.Center)
        }
    }
}
