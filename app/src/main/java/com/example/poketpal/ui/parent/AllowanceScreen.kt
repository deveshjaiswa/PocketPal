package com.example.poketpal.ui.parent

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.poketpal.viewmodel.AllowanceViewModel
import com.example.poketpal.ui.theme.IndigoPrimary
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllowanceScreen(
    childId: String,
    childName: String,
    parentId: String,
    onBack: () -> Unit,
    viewModel: AllowanceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    var amount by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("daily") }
    var isActive by remember { mutableStateOf(true) }

    LaunchedEffect(childId) {
        viewModel.loadAllowance(childId)
    }

    LaunchedEffect(uiState.allowance) {
        uiState.allowance?.let {
            amount = it.amount.toString()
            frequency = it.frequency
            isActive = it.isActive
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Allowance for $childName") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Next Payment", fontSize = 14.sp)
                    val nextDate = uiState.allowance?.nextGrantDate
                    Text(
                        text = if (nextDate != null && nextDate > 0) {
                            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(nextDate))
                        } else {
                            "Not scheduled"
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = IndigoPrimary
                    )
                }
            }

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Allowance Amount (₹)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                )
            )

            Text(text = "Frequency", fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("daily", "weekly", "monthly").forEach { freq ->
                    FilterChip(
                        selected = frequency == freq,
                        onClick = { frequency = freq },
                        label = { Text(freq.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Automatic Transfer", fontWeight = FontWeight.Bold)
                    Text(
                        text = if (isActive) "Enabled" else "Paused",
                        fontSize = 12.sp,
                        color = if (isActive) Color(0xFF22C55E) else Color.Red
                    )
                }
                Switch(checked = isActive, onCheckedChange = { isActive = it })
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    viewModel.saveAllowance(
                        parentId = parentId,
                        childId = childId,
                        amount = amount.toDoubleOrNull() ?: 0.0,
                        frequency = frequency,
                        isActive = isActive
                    )
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Save Settings", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            uiState.message?.let {
                Text(text = it, color = Color(0xFF22C55E), modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}
