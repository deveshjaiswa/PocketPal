package com.example.poketpal.ui.screens.child

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.poketpal.ui.theme.GreenAccent
import com.example.poketpal.ui.theme.IndigoPrimary

@Composable
fun AnalyticsScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Your Spending Insights",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth().height(250.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(text = "Weekly Spending", fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(16.dp))
                SimpleBarChart()
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(text = "Where your money goes", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(12.dp))
        
        CategoryRow("Games & Fun", "₹450", 0.6f, IndigoPrimary)
        CategoryRow("Snacks", "₹200", 0.3f, GreenAccent)
        CategoryRow("Learning", "₹100", 0.1f, Color.Yellow)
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
fun CategoryRow(label: String, amount: String, percentage: Float, color: Color) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 14.sp)
            Text(text = amount, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = percentage,
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = color,
            trackColor = color.copy(alpha = 0.1f)
        )
    }
}
