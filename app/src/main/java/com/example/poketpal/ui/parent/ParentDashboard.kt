package com.example.poketpal.ui.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.poketpal.model.Transaction
import com.example.poketpal.model.Task
import com.example.poketpal.ui.components.PremiumWalletCard
import com.example.poketpal.ui.theme.GreenAccent
import com.example.poketpal.ui.theme.IndigoPrimary
import com.example.poketpal.ui.theme.IndigoSecondary
import com.example.poketpal.viewmodel.ParentViewModel

import androidx.compose.ui.tooling.preview.Preview
import com.example.poketpal.ui.theme.PoketpalTheme

@Preview(showBackground = true)
@Composable
fun ParentDashboardPreview() {
    PoketpalTheme {
        val mockChild = com.example.poketpal.viewmodel.ChildData(
            user = com.example.poketpal.model.User(uid = "1", name = "Alex", role = "child"),
            wallet = com.example.poketpal.model.Wallet(userId = "1", balance = 1250.0),
            pendingRequests = listOf(
                com.example.poketpal.model.Transaction(id = "r1", description = "New Game", amount = 25.0)
            ),
            activeTasks = listOf(
                com.example.poketpal.model.Task(id = "t1", title = "Clean Room", rewardAmount = 5.0, status = "completed", assignedTo = "1")
            )
        )
        ParentDashboardContent(
            uiState = com.example.poketpal.viewmodel.ParentUiState(children = listOf(mockChild)),
            onApproveRequest = {},
            onRejectRequest = {},
            onApproveTask = {},
            onFreezeToggle = {},
            onLimitClick = {}
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentDashboard(
    viewModel: ParentViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    ParentDashboardContent(
        uiState = uiState,
        onApproveRequest = { viewModel.approveRequest(it) },
        onRejectRequest = { viewModel.rejectRequest(it) },
        onApproveTask = { viewModel.approveTask(it) },
        onFreezeToggle = { }, // Handle in VM
        onLimitClick = { } // Navigate
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentDashboardContent(
    uiState: com.example.poketpal.viewmodel.ParentUiState,
    onApproveRequest: (String) -> Unit,
    onRejectRequest: (String) -> Unit,
    onApproveTask: (com.example.poketpal.model.Task) -> Unit,
    onFreezeToggle: (Boolean) -> Unit,
    onLimitClick: () -> Unit
) {
    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = { 
                    Text(
                        "Parent Dashboard", 
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    ) 
                },
                actions = {
                    IconButton(onClick = { /* Open Notifications */ }) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* Navigate to Send Money */ },
                containerColor = IndigoPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                uiState.children.firstOrNull()?.let { child ->
                    ChildOverviewSection(child.user.name, child.wallet.balance)
                }
            }

            item {
                ControlGridSection(
                    isFrozen = false, // Placeholder
                    onFreezeToggle = onFreezeToggle,
                    onLimitClick = onLimitClick
                )
            }

            item {
                uiState.children.firstOrNull()?.let { child ->
                    PendingRequestsSection(
                        requests = child.pendingRequests,
                        onApprove = onApproveRequest,
                        onReject = onRejectRequest
                    )
                }
            }

            item {
                uiState.children.firstOrNull()?.let { child ->
                    PendingTasksSection(
                        tasks = child.activeTasks.filter { it.status == "completed" },
                        onApprove = onApproveTask
                    )
                }
            }

            item {
                QuickAnalyticsSection()
            }
        }
    }
}

@Composable
fun PendingTasksSection(
    tasks: List<Task>,
    onApprove: (Task) -> Unit
) {
    Column {
        Text(text = "Tasks to Approve", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        if (tasks.isEmpty()) {
            EmptyStateCard(
                message = "No tasks waiting for approval",
                icon = Icons.Default.AssignmentTurnedIn
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                tasks.forEach { task ->
                    TaskApprovalItem(task = task, onApprove = { onApprove(task) })
                }
            }
        }
    }
}

@Composable
fun TaskApprovalItem(task: Task, onApprove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(GreenAccent.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GreenAccent)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = task.title, fontWeight = FontWeight.Bold)
                Text(text = "Reward: $${task.rewardAmount}", fontSize = 12.sp, color = IndigoPrimary)
            }
            Button(
                onClick = onApprove,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("Approve", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun ChildOverviewSection(name: String, balance: Double) {
    Column {
        Text(
            text = "Child's Balance",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        PremiumWalletCard(balance = balance, cardHolder = name)
    }
}

@Composable
fun ControlGridSection(
    isFrozen: Boolean,
    onFreezeToggle: (Boolean) -> Unit,
    onLimitClick: () -> Unit
) {
    Column {
        Text(
            text = "Quick Controls",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ControlCard(
                title = if (isFrozen) "Unfreeze" else "Freeze Wallet",
                icon = if (isFrozen) Icons.Default.LockOpen else Icons.Default.Lock,
                color = if (isFrozen) GreenAccent else Color.Red,
                modifier = Modifier.weight(1f),
                onClick = { onFreezeToggle(!isFrozen) }
            )
            ControlCard(
                title = "Set Limit",
                icon = Icons.Default.SettingsSuggest,
                color = IndigoPrimary,
                modifier = Modifier.weight(1f),
                onClick = onLimitClick
            )
        }
    }
}

@Composable
fun ControlCard(
    title: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(100.dp),
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = color)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = color)
        }
    }
}

@Composable
fun PendingRequestsSection(
    requests: List<Transaction>,
    onApprove: (String) -> Unit,
    onReject: (String) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Pending Requests", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            if (requests.isNotEmpty()) {
                Text(text = "View All", color = IndigoPrimary, fontSize = 14.sp)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        
        if (requests.isEmpty()) {
            EmptyStateCard(
                message = "No pending requests from Alex",
                icon = Icons.Default.DoneAll
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                requests.forEach { request ->
                    RequestItem(
                        request = request,
                        onApprove = { onApprove(request.id) },
                        onReject = { onReject(request.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun RequestItem(
    request: Transaction,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(IndigoPrimary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Payments, contentDescription = null, tint = IndigoPrimary)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = request.description, fontWeight = FontWeight.Bold)
                Text(text = "$${request.amount}", fontSize = 14.sp, color = IndigoPrimary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onReject) {
                    Icon(Icons.Default.Close, contentDescription = "Reject", tint = Color.Red)
                }
                IconButton(onClick = onApprove) {
                    Icon(Icons.Default.Check, contentDescription = "Approve", tint = GreenAccent)
                }
            }
        }
    }
}

@Composable
fun QuickAnalyticsSection() {
    Column {
        Text(text = "Spending Overview", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "Weekly Chart Placeholder", 
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                // Here you would integrate a Chart library like MPAndroidChart or custom Compose Canvas chart
            }
        }
    }
}

@Composable
fun EmptyStateCard(message: String, icon: ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = GreenAccent)
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = message, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
    }
}
