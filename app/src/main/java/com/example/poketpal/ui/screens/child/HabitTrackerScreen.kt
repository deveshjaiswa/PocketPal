package com.example.poketpal.ui.screens.child

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.poketpal.ui.theme.GreenAccent

data class Habit(val name: String, val streak: Int, val isDoneToday: Boolean)

@Composable
fun HabitTrackerScreen() {
    val habits = listOf(
        Habit("Read 10 Pages", 7, true),
        Habit("Save ₹10", 3, false),
        Habit("Homework Done", 12, true),
        Habit("Help at Home", 2, false)
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Daily Streaks 🔥",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Complete habits to earn coins!",
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(habits) { habit ->
                HabitItem(habit)
            }
        }
    }
}

@Composable
fun HabitItem(habit: Habit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = habit.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFFF9800),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${habit.streak} Day Streak",
                        fontSize = 12.sp,
                        color = Color(0xFFFF9800)
                    )
                }
            }

            Checkbox(
                checked = habit.isDoneToday,
                onCheckedChange = { },
                colors = CheckboxDefaults.colors(checkedColor = GreenAccent)
            )
        }
    }
}
