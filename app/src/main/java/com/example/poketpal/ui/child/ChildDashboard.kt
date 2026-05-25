package com.example.poketpal.ui.child

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.poketpal.model.Goal
import com.example.poketpal.model.Transaction
import com.example.poketpal.ui.components.PremiumWalletCard
import com.example.poketpal.ui.components.GlassmorphicCard
import com.example.poketpal.ui.theme.*
import com.example.poketpal.viewmodel.ChildViewModel
import kotlinx.coroutines.delay

import androidx.compose.ui.draw.blur

@Composable
fun ChildDashboard(
    viewModel: ChildViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    val visibleItems = remember { mutableStateListOf<Int>() }
    LaunchedEffect(Unit) {
        for (i in 0..6) {
            delay(100)
            visibleItems.add(i)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSlate)
    ) {
        // Subtle Background Gradients
        Box(
            modifier = Modifier
                .size(400.dp)
                .offset(x = (-150).dp, y = (-100).dp)
                .background(PrimaryIndigo.copy(alpha = 0.15f), CircleShape)
                .blur(80.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
            contentPadding = PaddingValues(top = 24.dp, bottom = 100.dp)
        ) {
            // 1. Header (Pop-in)
            item {
                AnimatedVisibility(visible = visibleItems.contains(0), enter = scaleIn() + fadeIn()) {
                    PremiumHeader(name = uiState.user?.name ?: "Alex", level = uiState.user?.level ?: 8)
                }
            }

            // 2. Main Wallet Card (Slide-in)
            item {
                AnimatedVisibility(visible = visibleItems.contains(1), enter = slideInHorizontally() + fadeIn()) {
                    PremiumWalletCard(
                        balance = uiState.wallet?.balance ?: 1250.50,
                        cardHolder = uiState.user?.name ?: "Alex"
                    )
                }
            }

            // 3. AI Insights (Glassmorphic)
            item {
                AnimatedVisibility(visible = visibleItems.contains(2), enter = slideInVertically { it } + fadeIn()) {
                    GlassmorphicCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(PrimaryIndigo.copy(0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AutoAwesome, "", tint = PrimaryIndigo)
                            }
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(text = "PoketBot Insight", fontWeight = FontWeight.Bold, color = PrimaryIndigo, fontSize = 12.sp)
                                Text(text = uiState.dailyTip, color = TextHighEmphasis, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // 4. Quick Actions
            item {
                AnimatedVisibility(visible = visibleItems.contains(3), enter = fadeIn()) {
                    QuickActionsGrid()
                }
            }

            // 5. Goals Section
            item {
                AnimatedVisibility(visible = visibleItems.contains(4), enter = fadeIn()) {
                    PremiumGoalsSection(goals = uiState.goals)
                }
            }
        }
    }
}

@Composable
fun PremiumGoalsSection(goals: List<Goal>) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Savings Goals", fontWeight = FontWeight.Black, fontSize = 20.sp, color = TextHighEmphasis)
            Text("See All", color = PrimaryIndigo, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Spacer(Modifier.height(16.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(goals) { goal ->
                PremiumGoalCard(goal)
            }
        }
    }
}

@Composable
fun PremiumGoalCard(goal: Goal) {
    val progress = (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
    Card(
        modifier = Modifier.width(170.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CardSlate)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Box(modifier = Modifier.size(44.dp).background(PrimaryIndigo.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) {
                Text(if(goal.title.contains("Bicycle")) "🚲" else "🎮", fontSize = 20.sp)
            }
            Spacer(Modifier.height(16.dp))
            Text(goal.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextHighEmphasis, maxLines = 1)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = PrimaryIndigo,
                trackColor = PrimaryIndigo.copy(alpha = 0.1f)
            )
            Spacer(Modifier.height(8.dp))
            Text("${(progress * 100).toInt()}%", fontWeight = FontWeight.Black, fontSize = 12.sp, color = PrimaryIndigo)
        }
    }
}

@Composable
fun PremiumHeader(name: String, level: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(60.dp).border(2.dp, PrimaryIndigo, CircleShape),
                shape = CircleShape,
                color = CardSlate
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "🦁", fontSize = 34.sp) // Custom avatar emoji
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = "Hey, $name!", fontWeight = FontWeight.Black, fontSize = 24.sp, color = TextHighEmphasis)
                Text(text = "Level $level Financial Ninja", color = EmeraldAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
        
        IconButton(
            onClick = { },
            modifier = Modifier.background(CardSlate, CircleShape)
        ) {
            Icon(Icons.Default.Notifications, "", tint = TextHighEmphasis)
        }
    }
}

@Composable
fun QuickActionsGrid() {
    val items = listOf(
        Triple("Request", Icons.Default.AddCard, PrimaryIndigo),
        Triple("Task", Icons.Default.Task, EmeraldAccent),
        Triple("Scan", Icons.Default.QrCodeScanner, Color(0xFF6366F1)),
        Triple("Shop", Icons.Default.Storefront, WarningAmber)
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        items.forEach { (label, icon, color) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = color.copy(alpha = 0.15f),
                    onClick = { }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, "", tint = color, modifier = Modifier.size(28.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextHighEmphasis)
            }
        }
    }
}
