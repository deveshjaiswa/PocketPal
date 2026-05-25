package com.example.poketpal.ui.screens.child

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.poketpal.ui.components.WalletCard
import com.example.poketpal.ui.theme.GreenAccent
import com.example.poketpal.ui.theme.IndigoPrimary

@Composable
fun ChildDashboard() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            HeaderSection(name = "Alex", level = 5, xp = 450, totalXp = 1000)
        }
        
        item {
            WalletCard(balance = 1250.50)
        }
        
        item {
            QuickActionsSection()
        }
        
        item {
            RecentTasksSection()
        }

        item {
            HabitPreviewSection()
        }
    }
}

@Composable
fun HabitPreviewSection() {
    Column {
        Text(text = "Daily Streaks 🔥", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "You have a 7-day saving streak!", modifier = Modifier.weight(1f))
                Text(text = "View All", color = IndigoPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun HeaderSection(name: String, level: Int, xp: Int, totalXp: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Hello, $name! 👋",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Level $level Explorer",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
        
        // XP Badge
        Surface(
            color = IndigoPrimary.copy(alpha = 0.1f),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "XP", color = IndigoPrimary, fontWeight = FontWeight.Black)
                Text(text = "$xp/$totalXp", fontSize = 10.sp)
            }
        }
    }
    
    Spacer(modifier = Modifier.height(8.dp))
    
    LinearProgressIndicator(
        progress = xp.toFloat() / totalXp,
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp),
        color = GreenAccent,
        trackColor = GreenAccent.copy(alpha = 0.2f)
    )
}

@Composable
fun QuickActionsSection() {
    Column {
        Text(text = "Quick Actions", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionChip("Request Money")
            ActionChip("Savings Goal")
        }
    }
}

@Composable
fun ActionChip(label: String) {
    AssistChip(
        onClick = { },
        label = { Text(label) },
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun RecentTasksSection() {
    Column {
        Text(text = "Recent Tasks", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(12.dp))
        // Placeholder for tasks
        repeat(2) {
            TaskItem("Clean the room", 50.0, true)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun TaskItem(title: String, reward: Double, isCompleted: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = title, fontWeight = FontWeight.Medium)
                Text(text = "Reward: ₹$reward", fontSize = 12.sp, color = GreenAccent)
            }
            Checkbox(checked = isCompleted, onCheckedChange = {})
        }
    }
}
