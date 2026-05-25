package com.example.poketpal.ui.screens.parent

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.poketpal.ui.components.WalletCard

@Composable
fun ParentDashboard() {
    var isAllowanceEnabled by remember { mutableStateOf(true) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { /* Navigate to Send Money */ }) {
                Icon(Icons.Default.Send, contentDescription = "Send Money")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Text(
                    text = "Parent Control Center",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                WalletCard(balance = 50000.0)
            }

            item {
                AllowanceControl(
                    isEnabled = isAllowanceEnabled,
                    onToggle = { isAllowanceEnabled = it }
                )
            }

            item {
                ChildListSection()
            }

            item {
                SecurityControlsSection()
            }
        }
    }
}

@Composable
fun AllowanceControl(isEnabled: Boolean, onToggle: (Boolean) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Daily Allowance", fontWeight = FontWeight.Bold)
                Text(
                    text = "Auto-transfer ₹50 daily to Alex",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Switch(checked = isEnabled, onCheckedChange = onToggle)
        }
    }
}

@Composable
fun ChildListSection() {
    Column {
        Text(text = "Children", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(12.dp))
        ChildItem("Alex", 1250.50, 5)
    }
}

@Composable
fun ChildItem(name: String, balance: Double, level: Int) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar Placeholder
            Surface(
                modifier = Modifier.size(48.dp),
                shape = androidx.compose.foundation.shape.CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = name.take(1), color = MaterialTheme.colorScheme.onPrimary)
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, fontWeight = FontWeight.Bold)
                Text(text = "Level $level Explorer", fontSize = 12.sp)
            }
            
            Text(text = "₹$balance", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun SecurityControlsSection() {
    Column {
        Text(text = "Security & Controls", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ControlCard("Spending Limit", Icons.Default.Security)
            ControlCard("Freeze Wallet", Icons.Default.Add) // Placeholder icon
        }
    }
}

@Composable
fun ControlCard(label: String, icon: ImageVector) {
    Card(
        modifier = Modifier.width(160.dp),
        onClick = { }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}
