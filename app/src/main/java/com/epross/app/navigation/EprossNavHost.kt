package com.epross.app.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.epross.app.ui.*
import com.epross.app.ui.ai.AiAssistantScreen
import com.epross.app.ui.auth.LoginScreen
import com.epross.app.ui.map.ParcelMapScreen
import com.epross.app.ui.pest.PestDetectionScreen
import com.epross.app.ui.qr.TraceabilityQRScreen

sealed class Screen(val route: String, val title: String) {
    object Login : Screen("login", "Login")
    object Tasks : Screen("tasks", "Tareas")
    object Inventory : Screen("inventory", "Inventario")
    object Weather : Screen("weather", "Clima")
    object Analytics : Screen("analytics", "Analítica")
    object Assistant : Screen("ai_assistant", "Asistente")
    object Profile : Screen("profile", "Perfil")
}

@Composable
fun EprossNavHost(navController: NavHostController) {
    val items = listOf(
        Screen.Tasks,
        Screen.Inventory,
        Screen.Weather,
        Screen.Analytics,
        Screen.Assistant,
        Screen.Profile
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute != Screen.Login.route

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    items.forEach { screen ->
                        NavigationBarItem(
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(Screen.Tasks.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            icon = {
                                when (screen) {
                                    Screen.Assistant -> Text("🤖")
                                    Screen.Tasks -> Text("📋")
                                    Screen.Inventory -> Text("📦")
                                    Screen.Weather -> Text("☀️")
                                    Screen.Analytics -> Text("📊")
                                    Screen.Profile -> Text("👤")
                                    else -> Text("📄")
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
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(if (showBottomBar) innerPadding else PaddingValues())
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.Tasks.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Tasks.route) { TasksScreen(navController) }
            composable(Screen.Inventory.route) { InventoryScreen() }
            composable(Screen.Weather.route) { WeatherScreen() }
            composable(Screen.Analytics.route) { AnalyticsScreen() }
            composable(
                route = "ai_assistant?prompt={prompt}",
                arguments = listOf(navArgument("prompt") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { backStackEntry ->
                val prompt = backStackEntry.arguments?.getString("prompt")
                AiAssistantScreen(initialPrompt = prompt)
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onLoggedOut = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable("pest_guide") { PestGuideScreen(navController = navController) }
            composable("new_report") { NewReportScreen(navController) }
            composable("report_detail/{reportId}") { backStackEntry ->
                val reportId = backStackEntry.arguments?.getString("reportId") ?: ""
                ReportDetailScreen(reportId = reportId)
            }
            composable("pest_detection") {
                PestDetectionScreen(onPestIdentified = { pestName ->
                    navController.navigate("pest_guide?pest=$pestName")
                })
            }
            composable("parcel_map") {
                ParcelMapScreen(onParcelSelected = { parcelName ->
                    navController.navigate("traceability_qr/$parcelName")
                })
            }
            composable("traceability_qr/{parcelName}") { backStackEntry ->
                val parcelName = backStackEntry.arguments?.getString("parcelName") ?: "Lote General"
                TraceabilityQRScreen(parcelId = "LOT-102", lotName = parcelName)
            }
        }
    }
}
