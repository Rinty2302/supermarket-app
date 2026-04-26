package com.tuempresa.supermarket

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tuempresa.supermarket.ui.admin.AdminDashboardScreen
import com.tuempresa.supermarket.ui.admin.InventoryScreen
import com.tuempresa.supermarket.ui.admin.VendedoresScreen
import com.tuempresa.supermarket.ui.admin.ReportsScreen
import com.tuempresa.supermarket.ui.pos.POSScreen
import com.tuempresa.supermarket.ui.auth.AuthViewModel
import com.tuempresa.supermarket.ui.auth.LoginScreen
import com.tuempresa.supermarket.ui.auth.SignUpScreen
import com.tuempresa.supermarket.ui.cart.CartScreen
import com.tuempresa.supermarket.ui.cart.CartViewModel
import com.tuempresa.supermarket.ui.cart.ReceiptScreen
import com.tuempresa.supermarket.ui.catalog.CatalogScreen
import com.tuempresa.supermarket.ui.home.HomeScreen
import com.tuempresa.supermarket.ui.home.EditProfileScreen
import com.tuempresa.supermarket.ui.navigation.Screen
import com.tuempresa.supermarket.ui.support.SupportScreen
import com.tuempresa.supermarket.ui.theme.SuperMarketTheme
import dagger.hilt.android.AndroidEntryPoint
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    private lateinit var firebaseAuth: FirebaseAuth

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            FirebaseApp.initializeApp(this)
            firebaseAuth = FirebaseAuth.getInstance()
        } catch (e: Exception) {
            Log.e("DEBUG_SUPERMARKET", "Error en inicio: ", e)
        }

        setContent {
            SuperMarketTheme {
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                val authViewModel: AuthViewModel = hiltViewModel()
                val cartViewModel: CartViewModel = hiltViewModel()
                
                val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
                val userRole by authViewModel.userRole.collectAsState()
                val cartItems by cartViewModel.cartItems.collectAsState()
                val cartCount = cartItems.sumOf { it.quantity }

                val isAdmin = isLoggedIn && userRole == "ADMIN"

                val adminItems = listOf(Screen.Inventory, Screen.AdminDashboard)
                val clientItems = listOf(Screen.Home, Screen.Catalog, Screen.Cart)

                val showBottomBar = currentDestination?.route in (adminItems + clientItems).map { it.route }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            drawerContainerColor = Color.Black,
                            drawerContentColor = Color.White,
                            modifier = Modifier.width(300.dp)
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                Text("Super Market", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD700))
                                Text("JORGE", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                
                                Spacer(modifier = Modifier.height(32.dp))
                                
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { navController.navigate(Screen.Login.route); scope.launch { drawerState.close() } },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700))
                                    ) {
                                        Text("LOGIN", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { navController.navigate(Screen.SignUp.route); scope.launch { drawerState.close() } },
                                        modifier = Modifier.weight(1f),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)
                                    ) {
                                        Text("SIGN UP", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(24.dp))
                                HorizontalDivider(color = Color.DarkGray)
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                NavigationDrawerItem(
                                    icon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFFFFD700)) },
                                    label = { Text("Edit Profile", fontWeight = FontWeight.Medium) },
                                    selected = false,
                                    onClick = { 
                                        navController.navigate("edit_profile")
                                        scope.launch { drawerState.close() }
                                    },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        unselectedContainerColor = Color.Transparent,
                                        unselectedTextColor = Color.White
                                    )
                                )

                                val drawerOptions = listOf(
                                    Triple("Help", Icons.AutoMirrored.Filled.HelpOutline, {}),
                                    Triple("Chat with us", Icons.AutoMirrored.Filled.Chat, {}),
                                    Triple("Privacy & Terms", Icons.Default.PrivacyTip, {}),
                                    Triple("Scan it!", Icons.Default.QrCodeScanner, {}),
                                    Triple("Store Locator", Icons.Default.LocationOn, {}),
                                    Triple("Shopping List", Icons.AutoMirrored.Filled.ListAlt, {}),
                                    Triple("Reportes", Icons.Default.BarChart, { navController.navigate("reports") })
                                )
                                
                                drawerOptions.forEach { (title, icon, action) ->
                                    NavigationDrawerItem(
                                        icon = { Icon(icon, contentDescription = null, tint = Color(0xFFFFD700)) },
                                        label = { Text(title, fontWeight = FontWeight.Medium) },
                                        selected = false,
                                        onClick = { action(); scope.launch { drawerState.close() } },
                                        colors = NavigationDrawerItemDefaults.colors(
                                            unselectedContainerColor = Color.Transparent,
                                            unselectedTextColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) {
                    Scaffold(
                        containerColor = Color.Black,
                        topBar = {
                            if (isAdmin) {
                                CenterAlignedTopAppBar(
                                    title = { Text("Panel Admin Pro 🛡️", style = MaterialTheme.typography.titleMedium) },
                                    actions = {
                                        IconButton(onClick = { 
                                            authViewModel.logout()
                                            navController.navigate(Screen.Login.route) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        }) {
                                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Salir", tint = Color.Red)
                                        }
                                    },
                                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                        containerColor = Color.Black,
                                        titleContentColor = Color.White
                                    )
                                )
                            } else if (currentDestination?.route in listOf(Screen.Home.route, Screen.Catalog.route, Screen.SignUp.route, Screen.Login.route, "edit_profile", "reports")) {
                                TopAppBar(
                                    title = { Text("Super Market", fontWeight = FontWeight.Black) },
                                    navigationIcon = {
                                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                            Icon(Icons.Rounded.Menu, contentDescription = "Menu", tint = Color(0xFFFFD700))
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black, titleContentColor = Color.White)
                                )
                            }
                        },
                        bottomBar = {
                            if (showBottomBar && currentDestination?.route != Screen.Receipt.route) {
                                NavigationBar(
                                    containerColor = Color.Black,
                                    contentColor = Color.White
                                ) {
                                    val currentItems = if (isAdmin) adminItems else clientItems

                                    currentItems.forEach { screen ->
                                        val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                                        NavigationBarItem(
                                            icon = { 
                                                BadgedBox(
                                                    badge = { 
                                                        if (screen == Screen.Cart && cartCount > 0) {
                                                            Badge { Text(cartCount.toString()) }
                                                        }
                                                    }
                                                ) {
                                                    screen.icon?.let { Icon(it, contentDescription = screen.title) }
                                                }
                                            },
                                            label = { Text(screen.title) },
                                            selected = isSelected,
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = if (isAdmin) Color.White else Color(0xFFFFD700),
                                                selectedTextColor = if (isAdmin) Color.White else Color(0xFFFFD700),
                                                unselectedIconColor = Color.Gray,
                                                unselectedTextColor = Color.Gray,
                                                indicatorColor = Color(0xFF1A1A1A)
                                            ),
                                            onClick = {
                                                navController.navigate(screen.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = Screen.Home.route,
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable(Screen.Home.route) {
                                HomeScreen(
                                    onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                                    onNavigateToCatalog = { navController.navigate(Screen.Catalog.route) },
                                    onNavigateToPOS = { navController.navigate("pos") }
                                )
                            }
                            composable("pos") {
                                POSScreen(onNavigateBack = { navController.popBackStack() })
                            }
                            composable("reports") {
                                ReportsScreen()
                            }
                            composable(Screen.SignUp.route) {
                                SignUpScreen(
                                    viewModel = authViewModel,
                                    onSignUpSuccess = {
                                        navController.navigate(Screen.Home.route) {
                                            popUpTo(Screen.SignUp.route) { inclusive = true }
                                        }
                                    },
                                    onNavigateToLogin = {
                                        navController.navigate(Screen.Login.route)
                                    }
                                )
                            }
                            composable("edit_profile") {
                                EditProfileScreen(onNavigateBack = { navController.popBackStack() })
                            }
                            composable(Screen.Login.route) {
                                LoginScreen(
                                    viewModel = authViewModel,
                                    onLoginSuccess = { role ->
                                        val destination = if (role == "ADMIN") Screen.Inventory.route else Screen.Catalog.route
                                        navController.navigate(destination) {
                                            popUpTo(Screen.Login.route) { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable(Screen.Catalog.route) {
                                CatalogScreen(
                                    inventoryViewModel = hiltViewModel(),
                                    cartViewModel = cartViewModel,
                                    authViewModel = authViewModel,
                                    onNavigateToCart = { navController.navigate(Screen.Cart.route) }
                                )
                            }
                            composable(Screen.Cart.route) {
                                CartScreen(
                                    viewModel = cartViewModel,
                                    onCheckoutSuccess = {
                                        navController.navigate(Screen.Receipt.route)
                                    }
                                )
                            }
                            composable(Screen.Receipt.route) {
                                ReceiptScreen(
                                    items = cartViewModel.lastOrderItems,
                                    total = cartViewModel.lastOrderTotal,
                                    authViewModel = authViewModel,
                                    onFinished = {
                                        navController.navigate(Screen.Home.route) {
                                            popUpTo(Screen.Home.route) { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable(Screen.AdminDashboard.route) {
                                AdminDashboardScreen(
                                    onNavigateToStock = { navController.navigate(Screen.Inventory.route) },
                                    onNavigateToUsers = { navController.navigate(Screen.Users.route) }
                                )
                            }
                            composable(Screen.Inventory.route) {
                                InventoryScreen()
                            }
                            composable(Screen.Users.route) {
                                VendedoresScreen(onNavigateBack = { navController.popBackStack() })
                            }
                            composable(Screen.Support.route) {
                                SupportScreen()
                            }
                        }
                    }
                }
            }
        }
    }
}
