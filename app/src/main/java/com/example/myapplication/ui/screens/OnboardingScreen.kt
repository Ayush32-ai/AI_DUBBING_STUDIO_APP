package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.PrimaryButton
import com.example.myapplication.ui.theme.*

@Composable
fun OnboardingScreen(onGetStarted: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        // Abstract Glow Background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
                .align(Alignment.Center)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            PrimaryPurple.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "AI Dubbing\nStudio",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    lineHeight = 48.sp
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Text(
                    text = "Translate. Dub. Connect.\nBreak language barriers with\nAI-powered dubbing.",
                    fontSize = 16.sp,
                    color = TextGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
            }

            // Microphone Visual (Mocking the complex 3D asset with Compose)
            Box(
                modifier = Modifier.size(280.dp),
                contentAlignment = Alignment.Center
            ) {
                // Glassy Cylinder base
                Surface(
                    modifier = Modifier.size(180.dp, 220.dp),
                    color = Color.White.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(90.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {}
                
                // Mic Icon with Glow
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(PrimaryPurple, Color.Transparent)
                            ),
                            alpha = 0.3f
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🎙️", fontSize = 80.sp)
                }
                
                // Floating labels (Hello, Namaste, etc)
                Text("Hello", color = TextGray, modifier = Modifier.align(Alignment.TopStart).padding(top = 40.dp))
                Text("नमस्ते", color = PrimaryPurple, modifier = Modifier.align(Alignment.TopEnd).padding(top = 20.dp))
                Text("Vanakam", color = TextGray, modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 40.dp))
            }

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                PrimaryButton(
                    text = "Get Started",
                    onClick = onGetStarted
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                TextButton(onClick = { /* Sign In */ }) {
                    Text("Sign In", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
