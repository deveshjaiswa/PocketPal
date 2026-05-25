package com.example.poketpal.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.poketpal.ui.screens.login.LoginScreen
import com.example.poketpal.ui.screens.login.RegisterScreen
import com.example.poketpal.ui.parent.ParentDashboard
import com.example.poketpal.ui.child.ChildDashboard
import com.example.poketpal.ui.screens.SuccessScreen
import com.example.poketpal.ui.child.TaskListScreen
import com.example.poketpal.ui.child.TransactionHistoryScreen
import com.example.poketpal.ui.screens.parent.AssignTaskScreen
import com.example.poketpal.ui.screens.parent.SendMoneyScreen
import com.example.poketpal.ui.child.AIAssistantScreen
import com.example.poketpal.ui.analytics.AnalyticsDashboard
import com.example.poketpal.ui.child.QRScannerScreen
import com.example.poketpal.ui.child.RewardsScreen
import com.example.poketpal.ui.parent.AllowanceScreen
import com.example.poketpal.ui.onboarding.*

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomNavItems = listOf(
        Screen.ChildDashboard,
        Screen.Analytics,
        Screen.AIAssistant,
        Screen.TaskList,
        Screen.Profile
    )

    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { screen.icon?.let { Icon(it, contentDescription = screen.title) } },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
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
            startDestination = "intro1",
            modifier = Modifier.padding(innerPadding)
        ) {
            // Onboarding
            composable("intro1") { IntroScreen1 { navController.navigate("intro2") } }
            composable("intro2") { IntroScreen2 { navController.navigate("intro3") } }
            composable("intro3") { IntroScreen3 { navController.navigate("role_selection") } }
            composable("role_selection") { RoleSelectionScreen { role -> navController.navigate(Screen.Login.route) } }

            composable(Screen.Login.route) { 
                LoginScreen(
                    onLoginSuccess = { 
                        // In a real app, check user role from DB
                        navController.navigate(Screen.ChildDashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { 
                        navController.navigate(Screen.Register.route) 
                    }
                ) 
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate(Screen.ChildDashboard.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    },
                    onBackToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.ParentDashboard.route) { ParentDashboard() }
            composable(Screen.ChildDashboard.route) { ChildDashboard() }
            composable(Screen.Analytics.route) { AnalyticsDashboard() }
            composable(Screen.AIAssistant.route) { AIAssistantScreen() }
            composable(Screen.TaskList.route) { TaskListScreen() }
            composable(Screen.Goals.route) { RewardsScreen() }
            composable(Screen.Profile.route) { SuccessScreen {} }
            
            // Sub-screens
            composable(Screen.SendMoney.route) { SendMoneyScreen() }
            composable(Screen.AssignTask.route) { AssignTaskScreen() }
            composable(Screen.QRScanner.route) { QRScannerScreen() }
            
            composable(
                route = Screen.Allowance.route,
                arguments = listOf(
                    navArgument("childId") { type = NavType.StringType },
                    navArgument("childName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val childId = backStackEntry.arguments?.getString("childId") ?: ""
                val childName = backStackEntry.arguments?.getString("childName") ?: ""
                AllowanceScreen(
                    childId = childId,
                    childName = childName,
                    parentId = "parent_123",
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
