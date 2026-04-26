package com.tuempresa.supermarket.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContactSupport
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String = "", val icon: ImageVector? = null) {
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Home : Screen("home", "Inicio", Icons.Rounded.Home)
    object Catalog : Screen("catalog", "Tienda", Icons.Rounded.Storefront)
    object Cart : Screen("cart", "Carrito", Icons.Rounded.ShoppingCart)
    object Support : Screen("support", "Soporte", Icons.Default.ContactSupport)
    object AdminDashboard : Screen("admin_dashboard", "Gastos", Icons.Default.Dashboard)
    object Inventory : Screen("inventory", "Stock", Icons.Default.Inventory)
    object Receipt : Screen("receipt", "Comprobante", Icons.Default.ReceiptLong)
    object Users : Screen("users", "Vendedores", Icons.Default.Group)
}
