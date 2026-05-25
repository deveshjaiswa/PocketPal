package com.example.poketpal.ui.analytics

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.poketpal.ui.theme.GreenAccent
import com.example.poketpal.ui.theme.IndigoPrimary
import com.example.poketpal.ui.theme.SlateCard
import com.example.poketpal.viewmodel.AnalyticsViewModel
import com.example.poketpal.viewmodel.AnalyticsUiState
import com.example.poketpal.viewmodel.AnalyticsPeriod

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsDashboard(
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Insights", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = { 
                        val newPeriod = if (uiState.selectedPeriod == AnalyticsPeriod.WEEKLY) 
                            AnalyticsPeriod.MONTHLY else AnalyticsPeriod.WEEKLY
                        viewModel.setPeriod(newPeriod)
                    }) {
                        Text(text = if (uiState.selectedPeriod == AnalyticsPeriod.WEEKLY) "Weekly" else "Monthly")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
        ) {
            item {
                Text(
                    text = "Financial Insights 📈",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // 1. Spending vs Savings Line Chart
            item {
                AnimatedChartCard(title = "Spending vs Savings") {
                    LineChart(
                        points = uiState.spendingHistory,
                        color = IndigoPrimary,
                        secondaryPoints = uiState.savingsHistory,
                        secondaryColor = GreenAccent
                    )
                }
            }

            // 2. Goal & Task Completion Stats
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StatDonutCard(
                        title = "Goal Progress",
                        progress = uiState.goalCompletionRate,
                        color = IndigoPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatDonutCard(
                        title = "Task Success",
                        progress = uiState.taskCompletionRate,
                        color = GreenAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Category Spending (Horizontal Bars)
            item {
                Text(text = "Category Analysis", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            
            items(uiState.insights) { insight ->
                CategoryProgressRow(
                    label = insight.category,
                    amount = "₹${insight.amount.toInt()}",
                    percentage = insight.percentage,
                    color = getCategoryColor(insight.category)
                )
            }
        }
    }
}

@Composable
fun AnimatedChartCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = SlateCard)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun LineChart(
    points: List<Float>,
    color: Color,
    secondaryPoints: List<Float>? = null,
    secondaryColor: Color? = null
) {
    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(points) {
        animationProgress.animateTo(1f, tween(1500, easing = FastOutSlowInEasing))
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        if (points.size < 2) return@Canvas
        
        val path = createAnimatedPath(points, size, animationProgress.value)
        val fillPath = android.graphics.Path(path.asAndroidPath()).asComposePath()
        fillPath.lineTo(size.width, size.height)
        fillPath.lineTo(0f, size.height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.3f), Color.Transparent)
            )
        )

        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 4.dp.toPx())
        )
        
        secondaryPoints?.let { sPoints ->
            secondaryColor?.let { sColor ->
                val sPath = createAnimatedPath(sPoints, size, animationProgress.value)
                drawPath(
                    path = sPath,
                    color = sColor,
                    style = Stroke(width = 4.dp.toPx())
                )
            }
        }
    }
}

fun createAnimatedPath(points: List<Float>, size: Size, progress: Float): Path {
    val path = Path()
    val xInterval = size.width / (points.size - 1)
    
    points.forEachIndexed { index, value ->
        val x = index * xInterval
        val y = size.height * (1 - value * progress)
        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    return path
}

@Composable
fun StatDonutCard(title: String, progress: Float, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier.height(180.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(16.dp))
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.size(70.dp),
                    color = color,
                    strokeWidth = 8.dp,
                    trackColor = color.copy(alpha = 0.1f)
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = color
                )
            }
        }
    }
}

@Composable
fun CategoryProgressRow(label: String, amount: String, percentage: Float, color: Color) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(text = amount, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { percentage },
            modifier = Modifier.fillMaxWidth().height(10.dp),
            color = color,
            trackColor = color.copy(alpha = 0.1f),
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

fun getCategoryColor(category: String): Color {
    return when(category) {
        "Food" -> Color(0xFFFF9800)
        "Games" -> IndigoPrimary
        "Study" -> GreenAccent
        "Travel" -> Color(0xFF03A9F4)
        else -> Color.Gray
    }
}
