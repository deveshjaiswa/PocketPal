package com.example.poketpal.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.poketpal.ui.theme.PrimaryIndigo

@Composable
fun RoleSelectionScreen(onRoleSelected: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Who are you?", fontSize = 32.sp, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(48.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onRoleSelected("parent") }
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(text = "I am a Parent 👨‍👩‍👧", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(text = "Manage accounts, set allowances, and track progress.")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onRoleSelected("child") }
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(text = "I am a Kid 🧒", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(text = "Earn rewards, save for goals, and learn about money.")
            }
        }
    }
}
