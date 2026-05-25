package com.example.poketpal.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Login : Screen("login", "Login")
    object Register : Screen("register", "Register")
    object ParentDashboard : Screen("parent_dashboard", "Home", Icons.Default.Home)
    object ChildDashboard : Screen("child_dashboard", "Home", Icons.Default.Home)
    object Wallet : Screen("wallet", "Wallet", Icons.Default.AccountBalanceWallet)
    object Tasks : Screen("tasks", "Tasks", Icons.Default.List)
    object Goals : Screen("goals", "Goals", Icons.Default.Star)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object TaskList : Screen("task_list", "My Tasks", Icons.Default.List)
    
    // Advanced Features
    object AIAssistant : Screen("ai_assistant", "PoketBot")
    object Analytics : Screen("analytics", "Insights")
    object QRScanner : Screen("qr_scanner", "Scan & Pay")
    object HabitTracker : Screen("habit_tracker", "Habits")

    // Parent specific
    object SendMoney : Screen("send_money", "Send Money")
    object AssignTask : Screen("assign_task", "Assign Task")
    object Allowance : Screen("allowance/{childId}/{childName}", "Allowance")
}
