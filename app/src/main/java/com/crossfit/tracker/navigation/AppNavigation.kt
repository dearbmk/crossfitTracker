package com.crossfit.tracker.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.crossfit.tracker.ui.screen.*
import com.crossfit.tracker.ui.viewmodel.PrViewModel
import com.crossfit.tracker.ui.viewmodel.TimerViewModel
import com.crossfit.tracker.ui.viewmodel.WodViewModel

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Home : Screen("home", "HOME", Icons.Default.Home)
    object History : Screen("history", "HISTORY", Icons.Default.History)
    object Pr : Screen("pr", "PRs", Icons.Default.EmojiEvents)
    object Timer : Screen("timer", "TIMER", Icons.Default.Timer)
    object AddWod : Screen("add_wod", "Log WOD", Icons.Default.FitnessCenter)
}

val bottomNavItems = listOf(Screen.Home, Screen.History, Screen.Pr, Screen.Timer)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val wodViewModel: WodViewModel = viewModel()
    val prViewModel: PrViewModel = viewModel()
    val timerViewModel: TimerViewModel = viewModel()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (currentRoute != Screen.AddWod.route) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.background,
                    tonalElevation = 0.dp
                ) {
                    bottomNavItems.forEach { screen ->
                        val selected = currentRoute == screen.route
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.label,
                                    tint = if (selected) MaterialTheme.colorScheme.primary
                                           else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            label = {
                                Text(
                                    text = screen.label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            selected = selected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            )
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
                    onAddWod = { navController.navigate(Screen.AddWod.route) },
                    onOpenTimer = { navController.navigate(Screen.Timer.route) },
                    wodViewModel = wodViewModel,
                    prViewModel = prViewModel
                )
            }
            composable(Screen.History.route) {
                HistoryScreen(
                    onAddWod = { navController.navigate(Screen.AddWod.route) },
                    wodViewModel = wodViewModel
                )
            }
            composable(Screen.Pr.route) {
                PrScreen(prViewModel = prViewModel)
            }
            composable(Screen.Timer.route) {
                TimerScreen(timerViewModel = timerViewModel)
            }
            composable(Screen.AddWod.route) {
                AddWodScreen(
                    onNavigateBack = { navController.popBackStack() },
                    wodViewModel = wodViewModel
                )
            }
        }
    }
}
