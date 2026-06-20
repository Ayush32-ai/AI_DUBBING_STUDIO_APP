package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.AppCard
import com.example.myapplication.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProcessingQueueScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Processing Queue", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg, titleContentColor = Color.White, navigationIconContentColor = Color.White)
            )
        },
        containerColor = DarkBg
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            TabRow(
                selectedTabIndex = 0,
                containerColor = DarkBg,
                contentColor = PrimaryPurple,
                divider = {},
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[0]),
                        color = PrimaryPurple
                    )
                }
            ) {
                Tab(selected = true, onClick = {}, text = { Text("In Progress") })
                Tab(selected = false, onClick = {}, text = { Text("Completed", color = TextGray) })
            }

            Spacer(modifier = Modifier.height(24.dp))

            val queueItems = listOf(
                QueueItem("Explainer Video", "Tamil", 0.65f, "2 mins left"),
                QueueItem("Marketing Ad", "Hindi", 0.32f, "5 mins left"),
                QueueItem("Training Video", "Telugu", 0.15f, "8 mins left")
            )

            LazyColumn {
                items(queueItems) { item ->
                    QueueItemRow(item)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(text = "System Status", fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(12.dp))
                    AppCard {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).background(StatusCompleted, CircleShape))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = "All Systems Operational", color = Color.White, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QueueItemRow(item: QueueItem) {
    AppCard {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(Color.DarkGray))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.title, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = "${item.language} • ${(item.progress * 100).toInt()}%", fontSize = 12.sp, color = TextGray)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { item.progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = PrimaryPurple,
                    trackColor = Color(0xFF2E2E38),
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = item.timeLeft, fontSize = 10.sp, color = TextGray)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextGray)
        }
    }
}

data class QueueItem(val title: String, val language: String, val progress: Float, val timeLeft: String)
