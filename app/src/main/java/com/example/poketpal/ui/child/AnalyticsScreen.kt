package com.example.poketpal.ui.child

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.poketpal.ai.recommendations.SpendingInsight
import com.example.poketpal.ui.theme.GreenAccent
import com.example.poketpal.ui.theme.IndigoPrimary
import com.example.poketpal.ui.theme.SlateCard
import com.example.poketpal.viewmodel.AnalyticsViewModel

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
        item {
            Text(
                text = "Smart Analytics 📊",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // 1. Weekly Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth().height(220.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SlateCard)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(text = "Weekly Activity", fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    SimpleBarChart()
                }
            }
        }

        // 2. Overspending Warnings
        if (uiState.warnings.isNotEmpty()) {
            items(uiState.warnings) { warning ->
                WarningCard(warning)
            }
        }

        // 3. Category Breakdown
        item {
            Text(text = "Category Insights", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        
        items(uiState.insights) { insight ->
            InsightRow(insight)
        }

        // 4. AI Savings Tips
        item {
            Text(text = "PoketBot's Advice 🤖", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        
        items(uiState.recommendations) { tip ->
            RecommendationCard(tip)
        }
    }
}

@Composable
fun SimpleBarChart() {
    val data = listOf(0.4f, 0.7f, 0.3f, 0.9f, 0.5f, 0.2f, 0.8f)
    Canvas(modifier = Modifier.fillMaxSize()) {
        val barWidth = size.width / (data.size * 2)
        data.forEachIndexed { index, value ->
            drawRect(
                color = IndigoPrimary,
                topLeft = Offset(
                    x = (index * 2 * barWidth) + barWidth / 2,
                    y = size.height * (1 - value)
                ),
                size = Size(barWidth, size.height * value)
            )
        }
    }
}

@Composable
fun InsightRow(insight: SpendingInsight) {
    val color = when(insight.category) {
        "Food" -> Color(0xFFFF9800)
        "Games" -> IndigoPrimary
        "Study" -> GreenAccent
        else -> Color.Gray
    }

    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = insight.category, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = "₹${insight.amount.toInt()}", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { insight.percentage },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = color,
            trackColor = color.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun WarningCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red)
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = message, color = Color.Red, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun RecommendationCard(tip: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Text(
            text = tip,
            modifier = Modifier.padding(16.dp),
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
    }
}
