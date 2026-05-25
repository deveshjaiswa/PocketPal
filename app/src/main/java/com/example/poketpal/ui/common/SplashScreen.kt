package com.example.poketpal.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.poketpal.ui.theme.IndigoPrimary

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier.fillMaxSize().background(IndigoPrimary),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "PoketPal",
            color = Color.White,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
