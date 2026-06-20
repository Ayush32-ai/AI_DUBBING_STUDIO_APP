package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.AppCard
import com.example.myapplication.ui.theme.*

@Composable
fun ProfileScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))
        
        // Profile Image
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color.Gray),
            contentAlignment = Alignment.Center
        ) {
            Text("👤", fontSize = 48.sp)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(text = "Ayush Kumar", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(text = "ayush.kumar@example.com", fontSize = 14.sp, color = TextGray)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Pro Plan Card
        AppCard {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Pro Plan", fontWeight = FontWeight.Bold, color = Color.White)
                    Text(text = "Unlimited projects", fontSize = 12.sp, color = TextGray)
                }
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Upgrade")
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Menu Items
        ProfileMenuItem(Icons.Default.Folder, "My Projects")
        ProfileMenuItem(Icons.Default.Language, "Language Preferences")
        ProfileMenuItem(Icons.Default.RecordVoiceOver, "Voices")
        ProfileMenuItem(Icons.Default.Settings, "Settings")
        ProfileMenuItem(Icons.Default.Help, "Help & Support")
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E1A1A)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Logout", color = Color.Red)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun ProfileMenuItem(icon: ImageVector, title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = TextGray, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, color = Color.White, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextGray)
    }
}
