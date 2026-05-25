package com.example.poketpal.ui.child

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.poketpal.model.Badge
import com.example.poketpal.model.Reward
import com.example.poketpal.ui.theme.GreenAccent
import com.example.poketpal.ui.theme.IndigoPrimary
import com.example.poketpal.ui.theme.SlateCard
import com.example.poketpal.viewmodel.RewardViewModel

@Composable
fun RewardsScreen(
    viewModel: RewardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
        // 1. Stats Bar (Coins & XP)
        item {
            RewardsStatsRow(coins = uiState.user?.coins ?: 0, xp = uiState.user?.xp ?: 0)
        }

        // 2. Badges Section
        item {
            BadgesSection(earned = uiState.earnedBadges, locked = uiState.lockedBadges)
        }

        // 3. Redeemable Rewards
        item {
            Text(text = "Marketplace 🛍️", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        
        items(uiState.availableRewards) { reward ->
            MarketplaceCard(reward = reward, userCoins = uiState.user?.coins ?: 0) {
                viewModel.redeemReward(reward)
            }
        }
    }

    if (uiState.rewardRedeemed) {
        RedeemSuccessOverlay { viewModel.dismissRedeemSuccess() }
    }
}

@Composable
fun RewardsStatsRow(coins: Int, xp: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            label = "My Coins",
            value = coins.toString(),
            icon = Icons.Default.MonetizationOn,
            color = Color(0xFFFFD700),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Total XP",
            value = xp.toString(),
            icon = Icons.Default.Star,
            color = GreenAccent,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = value, color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                Text(text = label, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun BadgesSection(earned: List<Badge>, locked: List<Badge>) {
    Column {
        Text(text = "My Achievements 🏆", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(earned) { badge ->
                BadgeIcon(badge = badge, isLocked = false)
            }
            items(locked) { badge ->
                BadgeIcon(badge = badge, isLocked = true)
            }
        }
    }
}

@Composable
fun BadgeIcon(badge: Badge, isLocked: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(if (isLocked) Color.Gray.copy(alpha = 0.1f) else IndigoPrimary.copy(alpha = 0.1f))
                .border(2.dp, if (isLocked) Color.Gray else IndigoPrimary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isLocked) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(24.dp))
            } else {
                Text(text = badge.iconEmoji, fontSize = 32.sp)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = badge.name,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (isLocked) Color.Gray else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun MarketplaceCard(reward: Reward, userCoins: Int, onRedeem: () -> Unit) {
    val canAfford = userCoins >= reward.costInCoins
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(IndigoPrimary.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = IndigoPrimary)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = reward.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = reward.description, fontSize = 12.sp, color = Color.Gray)
            }
            Button(
                onClick = onRedeem,
                enabled = canAfford,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = IndigoPrimary,
                    disabledContainerColor = Color.Gray.copy(alpha = 0.2f)
                )
            ) {
                Text(text = "₹${reward.costInCoins}", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RedeemSuccessOverlay(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "UNLOCKED! 🎉", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onDismiss) {
                Text("Collect Reward")
            }
        }
    }
}
