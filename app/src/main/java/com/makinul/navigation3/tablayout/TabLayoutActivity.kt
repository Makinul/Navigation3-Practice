package com.makinul.navigation3.tablayout

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.rememberNavController
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.makinul.navigation3.content.ContentBlue
import com.makinul.navigation3.content.ContentGreen

private data object RouteA

private data class RouteB(val id: String)

// 1. Define your screens/routes using a sealed class or enum
sealed class Screen(val route: String, val icon: ImageVector, val label: String) {
    object Home : Screen("home", Icons.Default.Home, "Home")
    object Profile : Screen("profile", Icons.Default.Person, "Profile")
    object Settings : Screen("settings", Icons.Default.Settings, "Settings")
}

class TabLayoutActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavigation()
        }
    }
}

val items = listOf(Screen.Home, Screen.Profile, Screen.Settings)

@Composable
fun AppNavigation() {
    // In Navigation 3, the navController manages the back stack
    val navController = rememberNavController() // Nav3 specific controller
    // ... inside your Activity's setContent { ... }
    val backStack = remember {
        mutableStateListOf<Any>(Screen.Home) // Start with the Home screen
    }
    Scaffold(
        bottomBar = {
            NavigationBar {
                var selectedItem by remember { mutableStateOf(0) }
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = selectedItem == index,
                        onClick = {
                            selectedItem = index
                            // Navigate to the selected destination
                            navController.navigate(item.route) {
                                // Pop up to the start destination of the graph to
                                // avoid building up a large stack of destinations
                                // on the back stack as the user selects tabs
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                // Avoid multiple copies of the same destination when
                                // reselecting the same item
                                launchSingleTop = true
                                // Restore state when reselecting a previously selected item
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(paddingValues = innerPadding)) {
            NavDisplay(
                backStack = backStack,
                onBack = { backStack.removeLastOrNull() },
                entryProvider = { key ->
                    when (key) {
                        is RouteA -> NavEntry(key) {
                            ContentGreen("Welcome to Nav3") {
                                Button(onClick = {
                                    backStack.add(RouteB("123"))
                                }) {
                                    Text("Click to navigate")
                                }
                            }
                        }

                        is RouteB -> NavEntry(key) {
                            ContentBlue("Route id: ${key.id} ")
                        }

                        else -> {
                            error("Unknown route: $key")
                        }
                    }
                }
            )
        }
    }
}


// Placeholder Composable Screens
@Composable
fun HomeScreen(paddingValues: PaddingValues) {
    // Screen content here
    Text("Home Screen Content", modifier = Modifier.padding(paddingValues))
}

@Composable
fun ProfileScreen(paddingValues: PaddingValues) {
    // Screen content here
    Text("Profile Screen Content", modifier = Modifier.padding(paddingValues))
}

@Composable
fun SettingsScreen(paddingValues: PaddingValues) {
    // Screen content here
    Text("Settings Screen Content", modifier = Modifier.padding(paddingValues))
}