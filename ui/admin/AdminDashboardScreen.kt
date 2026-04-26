package com.tuempresa.supermarket.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.tuempresa.supermarket.ui.navigation.Screen
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AccountingViewModel = hiltViewModel(),
    onNavigateToStock: () -> Unit,
    onNavigateToUsers: () -> Unit
) {
    val totalProfit = viewModel.getNetProfit()
    var showFinanceDialog by remember { mutableStateOf<String?>(null) } // "INCOME" o "EXPENSE"

    if (showFinanceDialog != null) {
        FinanceEntryDialog(
            type = showFinanceDialog!!,
            onDismiss = { showFinanceDialog = null },
            onConfirm = { cat, amount, desc ->
                viewModel.addEntry(showFinanceDialog!!, cat, amount, desc)
                showFinanceDialog = null
            }
        )
    }

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("MANDO PRO JORGE 🛡️", fontWeight = FontWeight.Black, fontSize = 20.sp) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Black,
                    titleContentColor = Color(0xFFFFD700)
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // TARJETA DE GANANCIAS ÉLITE
            Card(
                modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111111))
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("BALANCE NETO", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(
                        "S/ ${String.format(Locale.US, "%.2f", totalProfit)}",
                        color = if (totalProfit >= 0) Color(0xFF84BF41) else Color.Red,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        FinanceMiniCard("Ingresos", "+ S/ ${String.format("%.2f", viewModel.getTotalIncome())}", Color(0xFF007AFF))
                        FinanceMiniCard("Egresos", "- S/ ${String.format("%.2f", viewModel.getTotalExpense())}", Color.Red)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // MENÚ DE ACCIONES RÁPIDAS FUNCIONALES
            Text("Gestión de Negocio", color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AdminActionCard("Vendedores", Icons.Rounded.Group, Color(0xFF007AFF), Modifier.weight(1f)) { onNavigateToUsers() }
                AdminActionCard("Stock Tienda", Icons.Rounded.Inventory, Color(0xFFFFD700), Modifier.weight(1f)) { onNavigateToStock() }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AdminActionCard("Nuevo Gasto", Icons.Rounded.RemoveCircle, Color.Red, Modifier.weight(1f)) { showFinanceDialog = "EXPENSE" }
                AdminActionCard("Ingreso Manual", Icons.Rounded.AddCircle, Color(0xFF84BF41), Modifier.weight(1f)) { showFinanceDialog = "INCOME" }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Actividad Reciente", color = Color.White, fontWeight = FontWeight.Bold)
            // Aquí se pueden listar los últimos movimientos...
        }
    }
}

@Composable
fun FinanceEntryDialog(type: String, onDismiss: () -> Unit, onConfirm: (String, Double, String) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if(type == "INCOME") "Registrar Ingreso 🟢" else "Registrar Gasto 🔴", color = Color.White) },
        text = {
            Column {
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Monto S/") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm("General", amount.toDoubleOrNull() ?: 0.0, desc) }) { Text("REGISTRAR") }
        },
        containerColor = Color(0xFF1A1A1A)
    )
}

@Composable
fun AdminActionCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.height(100.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(color.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FinanceMiniCard(label: String, amount: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.Gray, fontSize = 10.sp)
        Text(amount, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
