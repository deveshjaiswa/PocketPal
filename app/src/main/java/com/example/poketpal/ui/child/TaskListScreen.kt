package com.example.poketpal.ui.child

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.poketpal.model.Task
import com.example.poketpal.ui.theme.GreenAccent
import com.example.poketpal.ui.theme.IndigoPrimary
import com.example.poketpal.viewmodel.TaskViewModel

@Composable
fun TaskListScreen(
    viewModel: TaskViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "My Tasks 📋",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            if (uiState.tasks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No tasks assigned yet. Enjoy your day!", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(uiState.tasks) { task ->
                        TaskCard(
                            task = task,
                            onComplete = { viewModel.completeTask(task.id) }
                        )
                    }
                }
            }
        }

        // Animated Reward Popup
        if (uiState.showRewardAnimation) {
            RewardPopup(
                amount = uiState.earnedAmount,
                xp = uiState.earnedXp,
                onDismiss = { viewModel.dismissReward() }
            )
        }
    }
}

@Composable
fun TaskCard(task: Task, onComplete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isApproved) GreenAccent.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = task.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(text = task.description, fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(16.dp))
                    Text(text = " ₹${task.rewardAmount}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(Icons.Default.Star, contentDescription = null, tint = GreenAccent, modifier = Modifier.size(16.dp))
                    Text(text = " ${task.xpReward} XP", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            IconButton(
                onClick = onComplete,
                enabled = !task.isCompleted && !task.isApproved,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = if (task.isCompleted) IndigoPrimary.copy(alpha = 0.1f) else IndigoPrimary,
                    contentColor = if (task.isCompleted) IndigoPrimary else Color.White,
                    disabledContainerColor = if (task.isCompleted) IndigoPrimary.copy(alpha = 0.1f) else Color.Gray.copy(alpha = 0.2f),
                    disabledContentColor = if (task.isCompleted) IndigoPrimary else Color.Gray
                )
            ) {
                Icon(
                    imageVector = if (task.isApproved) Icons.Default.CheckCircle 
                                 else if (task.isCompleted) Icons.Default.HourglassEmpty 
                                 else Icons.Default.CheckCircle,
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
fun RewardPopup(amount: Double, xp: Int, onDismiss: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "reward_anim")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.scale(scale),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "GREAT JOB! 🎉", fontSize = 24.sp, fontWeight = FontWeight.Black, color = IndigoPrimary)
                Spacer(modifier = Modifier.height(24.dp))
                Icon(
                    Icons.Default.EmojiEvents, 
                    contentDescription = null, 
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "You earned:", fontWeight = FontWeight.Medium)
                Text(text = "₹$amount + $xp XP", fontSize = 32.sp, fontWeight = FontWeight.Black, color = GreenAccent)
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Awesome!")
                }
            }
        }
    }
}
