package com.example.gramawastetracker.ui.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gramawastetracker.ui.component.BottomNavBar
import com.example.gramawastetracker.ui.component.BottomNavItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    val bottomNavItems = listOf(
        BottomNavItem("Live Map", Icons.Default.Map, "live_map"),
        BottomNavItem("Blackspot", Icons.Default.Report, "blackspot"),
        BottomNavItem("Waste Guide", Icons.Default.Delete, "waste_guide"),
        BottomNavItem("Admin", Icons.Default.AdminPanelSettings, "admin")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Grama Waste Tracker") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2E7D32),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController, items = bottomNavItems)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "live_map",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("live_map") { LiveMapScreen() }
            composable("blackspot") { BlackspotScreen() }
            composable("waste_guide") { WasteGuideScreen() }
            composable("admin") { AdminMapScreen() }
        }
    }
}
