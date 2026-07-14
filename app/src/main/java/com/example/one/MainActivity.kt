package com.example.one

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.one.ui.screens.AboutScreen
import com.example.one.ui.screens.HazardFormScreen
import com.example.one.ui.screens.MapScreen
import com.example.one.ui.theme.OneTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkTheme by remember { mutableStateOf(false) }
            OneTheme(darkTheme = isDarkTheme) {
                MainScreen(
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(isDarkTheme: Boolean, onThemeToggle: () -> Unit) {
    val navController = rememberNavController()
    var selectedItem by remember { mutableIntStateOf(0) }
    val items = listOf("Report", "Map", "About")
    val icons = listOf(Icons.Filled.Add, Icons.Filled.Place, Icons.Filled.Info)

    val barColor = if (isDarkTheme) {
        Color(0xFF263D70) // Dark royal blue
    } else {
        Color(0xFFF5F5F7) // Soft white-grey
    }

    val barContentColor = if (isDarkTheme) {
        Color.White
    } else {
        Color(0xFF1D1B20)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hazard Report") },
                actions = {
                    IconButton(onClick = onThemeToggle) {
                        Text(if (isDarkTheme) "☀️" else "🌙")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = barColor,
                    titleContentColor = barContentColor,
                    actionIconContentColor = barContentColor
                )
            )
        },
        bottomBar = {
            NavigationBar (containerColor = barColor) {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = item) },
                        label = { Text(item) },
                        selected = selectedItem == index,
                        onClick = {
                            selectedItem = index
                            val route = if (item == "Report") "Report?lat=&lng=&address=" else item
                            navController.navigate(route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (isDarkTheme) {
                                Color.White
                            } else {
                                Color(0xFF304674)
                            },
                            selectedTextColor = if (isDarkTheme) {
                                Color.White
                            } else {
                                Color(0xFF304674)
                            },
                            indicatorColor = if (isDarkTheme) {
                                Color(0xFF49649B)
                            } else {
                                Color(0xFFDCE5F5)
                            },
                            unselectedIconColor = barContentColor.copy(alpha = 0.6f),
                            unselectedTextColor = barContentColor.copy(alpha = 0.6f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "Map",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(
                route = "Report?lat={lat}&lng={lng}&address={address}",
                arguments = listOf(
                    navArgument("lat") { 
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("lng") { 
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("address") { 
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val lat = backStackEntry.arguments?.getString("lat") ?: ""
                val lng = backStackEntry.arguments?.getString("lng") ?: ""
                val address = backStackEntry.arguments?.getString("address") ?: ""
                
                HazardFormScreen(
                    initialLat = lat,
                    initialLng = lng,
                    initialLocationName = address,
                    onReportSubmitted = {
                        selectedItem = 1
                        navController.navigate("Map") {
                            popUpTo("Report") { inclusive = true }
                        }
                    },
                    onCancel = {
                        selectedItem = 1
                        navController.popBackStack()
                    }
                )
            }
            composable("Map") {
                MapScreen(onMapLongClick = { latLng, address ->
                    selectedItem = 0
                    navController.navigate("Report?lat=${latLng.latitude}&lng=${latLng.longitude}&address=$address")
                })
            }
            composable("About") {
                AboutScreen()
            }
        }
    }
}
