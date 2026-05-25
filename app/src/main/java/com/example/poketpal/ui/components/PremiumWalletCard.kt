package com.example.poketpal.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.poketpal.ui.theme.IndigoPrimary
import com.example.poketpal.ui.theme.IndigoSecondary

@Composable
fun PremiumWalletCard(
    balance: Double,
    cardHolder: String,
    modifier: Modifier = Modifier
) {
    var isFlipped by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "flip"
    )

    val animatedBalance by animateFloatAsState(
        targetValue = balance.toFloat(),
        animationSpec = tween(durationMillis = 1500),
        label = "balance"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable { isFlipped = !isFlipped },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(IndigoPrimary, IndigoSecondary, Color(0xFF4338CA))
                    )
                )
        ) {
            if (rotation <= 90f) {
                // Front Side
                CardFront(animatedBalance.toDouble(), cardHolder)
            } else {
                // Back Side
                CardBack(modifier = Modifier.graphicsLayer { rotationY = 180f })
            }
        }
    }
}

@Composable
fun CardFront(balance: Double, cardHolder: String) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Column(modifier = Modifier.align(Alignment.TopStart)) {
            Text(
                text = "PoketPal Card",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Icon(
                Icons.Default.Contactless,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(modifier = Modifier.align(Alignment.CenterStart)) {
            Text(
                text = "₹${String.format("%.2f", balance)}",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Black
            )
        }

        Row(
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = cardHolder.uppercase(),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            
            // Subtle "VISA/Mastercard" style logo placeholder
            Box(
                modifier = Modifier
                    .size(width = 50.dp, height = 30.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.1f))
            )
        }
    }
}

@Composable
fun CardBack(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center
    ) {
        // Magnetic Stripe
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(45.dp)
                .background(Color.Black.copy(alpha = 0.8f))
        )
        Spacer(modifier = Modifier.height(24.dp))
        // Signature Strip
        Box(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(35.dp)
                .padding(start = 24.dp)
                .background(Color.White.copy(alpha = 0.8f))
        ) {
            Text(
                text = "123",
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
