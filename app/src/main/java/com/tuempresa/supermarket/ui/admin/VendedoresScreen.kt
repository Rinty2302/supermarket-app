package com.tuempresa.supermarket.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendedoresScreen(
    onNavigateBack: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val vendedores = remember { mutableStateListOf(
        Vendedor("1", "Admin Jorge", "jorge_admin", "jorge@supermarket.com", "********", "ADMIN"),
        Vendedor("2", "Carlos Vendedor", "vendedor_carlos", "carlos@email.com", "********", "VENDEDOR")
    )}

    if (showAddDialog) {
        AddVendedorDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, username, email, password, role ->
                vendedores.add(Vendedor(
                    id = System.currentTimeMillis().toString(),
                    name = name,
                    username = username,
                    email = email,
                    password = password,
                    role = role
                ))
                showAddDialog = false
            }
        )
    }

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Equipo", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Atrás", tint = Color(0xFFFFD700))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black, titleContentColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFFFFD700),
                contentColor = Color.Black
            ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = "Añadir Miembro")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            items(vendedores) { vendedor ->
                VendedorCard(vendedor)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun VendedorCard(vendedor: Vendedor) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        when(vendedor.role) {
                            "ADMIN" -> Color(0xFFFFD700)
                            "VENDEDOR" -> Color(0xFF007AFF)
                            else -> Color(0xFF84BF41) // EMPLEADO
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(vendedor.name.take(1), fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(vendedor.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("@${vendedor.username}", color = Color(0xFFFFD700), fontSize = 12.sp)
                Text(vendedor.email, color = Color.Gray, fontSize = 12.sp)
            }
            Surface(
                color = when(vendedor.role) {
                    "ADMIN" -> Color(0xFFFFD700).copy(alpha = 0.1f)
                    "VENDEDOR" -> Color(0xFF007AFF).copy(alpha = 0.1f)
                    else -> Color(0xFF84BF41).copy(alpha = 0.1f)
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = vendedor.role,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    color = when(vendedor.role) {
                        "ADMIN" -> Color(0xFFFFD700)
                        "VENDEDOR" -> Color(0xFF007AFF)
                        else -> Color(0xFF84BF41)
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AddVendedorDialog(onDismiss: () -> Unit, onConfirm: (String, String, String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("VENDEDOR") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text("Añadir al Equipo", fontWeight = FontWeight.Black, color = Color.White) 
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Nombre Completo") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD700))
                )
                OutlinedTextField(
                    value = username, onValueChange = { username = it.lowercase() },
                    label = { Text("Usuario") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD700))
                )
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Email (Opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD700))
                )
                OutlinedTextField(
                    value = password, onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFFFFD700))
                )
                
                Text("Asignar Rol:", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                
                Column {
                    RoleOption("VENDEDOR", role) { role = it }
                    RoleOption("EMPLEADO", role) { role = it }
                    RoleOption("ADMIN", role) { role = it }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, username, email, password, role) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                enabled = name.isNotBlank() && username.isNotBlank() && password.isNotBlank()
            ) {
                Text("CREAR ACCESO", color = Color.Black, fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCELAR", color = Color.Gray) }
        },
        containerColor = Color(0xFF1A1A1A),
        shape = RoundedCornerShape(28.dp)
    )
}

@Composable
fun RoleOption(label: String, selectedRole: String, onSelect: (String) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect(label) }
            .padding(vertical = 4.dp)
    ) {
        RadioButton(
            selected = selectedRole == label,
            onClick = { onSelect(label) },
            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFFFD700), unselectedColor = Color.Gray)
        )
        Text(label, color = Color.White, fontSize = 14.sp)
    }
}

data class Vendedor(
    val id: String, 
    val name: String, 
    val username: String, 
    val email: String, 
    val password: String, 
    val role: String
)
