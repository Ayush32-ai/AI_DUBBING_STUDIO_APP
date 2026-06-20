package com.example.myapplication.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.data.model.DubbingJob
import com.example.myapplication.data.model.JobLog
import com.example.myapplication.ui.components.AppCard
import com.example.myapplication.ui.components.PrimaryButton
import com.example.myapplication.ui.theme.*
import com.example.myapplication.utils.Constants
import com.example.myapplication.viewmodel.DubbingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailsScreen(
    projectId: String, 
    onBack: () -> Unit,
    viewModel: DubbingViewModel = hiltViewModel()
) {
    val currentJob by viewModel.currentJob.collectAsState()
    val logs by viewModel.activeJobLogs.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(projectId) {
        viewModel.fetchJobDetails(projectId)
        viewModel.fetchLogs(projectId)
        viewModel.startPollingJob(projectId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Project Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        viewModel.fetchJobDetails(projectId)
                        viewModel.fetchLogs(projectId)
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg, titleContentColor = Color.White, navigationIconContentColor = Color.White, actionIconContentColor = Color.White)
            )
        },
        containerColor = DarkBg
    ) { padding ->
        val job = currentJob
        if (job == null && !projectId.startsWith("mock-")) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryPurple)
            }
        } else {
            // Use mock data if ID is mock-
            val displayJob = job ?: if (projectId.startsWith("mock-")) {
                DubbingJob(
                    id = projectId,
                    title = "Mock Project",
                    originalFilename = "video.mp4",
                    status = "Completed",
                    sourceLanguage = "en",
                    targetLanguage = "hi",
                    currentStep = "merge",
                    progressPercentage = 100f,
                    createdAt = ""
                )
            } else null

            if (displayJob != null) {
                LazyColumn(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    item {
                        // Video Player Placeholder
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("▶️", fontSize = 48.sp)
                            
                            LinearProgressIndicator(
                                progress = { displayJob.progressPercentage / 100f },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                color = PrimaryPurple,
                                trackColor = Color.Gray.copy(alpha = 0.5f)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = displayJob.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(text = "ID: #${displayJob.id.take(8)}", fontSize = 12.sp, color = TextGray)
                            }
                            Surface(
                                color = when(displayJob.status.lowercase()) {
                                    "completed" -> StatusCompleted
                                    "failed" -> StatusFailed
                                    else -> StatusProcessing
                                }.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = displayJob.status.uppercase(),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    color = when(displayJob.status.lowercase()) {
                                        "completed" -> StatusCompleted
                                        "failed" -> StatusFailed
                                        else -> StatusProcessing
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (displayJob.errorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Error: ${displayJob.errorMessage}",
                                color = StatusFailed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Pipeline Steps - Dynamic based on current_step
                        val steps = listOf("UPLOAD", "EXTRACTION", "TRANSCRIPTION", "TRANSLATION", "SYNTHESIS", "MERGING")
                        
                        val currentStepKey = displayJob.currentStep.uppercase()
                        val currentStepIndex = steps.indexOf(currentStepKey).let { 
                            if (it == -1) {
                                steps.indexOfFirst { s -> s.contains(currentStepKey) || currentStepKey.contains(s) }
                            } else it
                        }

                        steps.forEachIndexed { index, step ->
                            PipelineStep(
                                title = step.lowercase().replaceFirstChar { it.uppercase() },
                                subtitle = if (index < currentStepIndex) "Completed" 
                                          else if (index == currentStepIndex && displayJob.status.lowercase() != "failed" && displayJob.status.lowercase() != "completed") "In Progress..." 
                                          else if (index == currentStepIndex && displayJob.status.lowercase() == "completed") "Completed"
                                          else "Pending",
                                isCompleted = index < currentStepIndex || (index == currentStepIndex && displayJob.status.lowercase() == "completed"),
                                isProcessing = index == currentStepIndex && displayJob.status.lowercase() != "completed" && displayJob.status.lowercase() != "failed",
                                isLast = index == steps.size - 1
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Text(text = "Pipeline Logs", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (logs.isEmpty() && !projectId.startsWith("mock-")) {
                        item {
                            Text(text = "No logs yet...", color = TextGray, fontSize = 14.sp)
                        }
                    } else if (projectId.startsWith("mock-")) {
                        item {
                            Text(text = "Logs not available for mock projects", color = TextGray, fontSize = 14.sp)
                        }
                    } else {
                        items(logs.reversed()) { log ->
                            LogItem(log)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                        PrimaryButton(
                            text = "Download Dubbing",
                            enabled = displayJob.status.lowercase() == "completed",
                            onClick = {
                                val downloadUrl = "${Constants.BASE_URL}download/${displayJob.id}"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl))
                                context.startActivity(intent)
                            }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun PipelineStep(title: String, subtitle: String, isCompleted: Boolean, isProcessing: Boolean, isLast: Boolean) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (isProcessing) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = PrimaryPurple)
            } else {
                Icon(
                    if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isCompleted) StatusCompleted else TextGray,
                    modifier = Modifier.size(24.dp)
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(if (isCompleted) StatusCompleted.copy(alpha = 0.3f) else TextGray.copy(alpha = 0.3f))
                )
            }
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.padding(bottom = 24.dp).weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, color = if (isCompleted || isProcessing) Color.White else TextGray)
            Text(text = subtitle, fontSize = 14.sp, color = if (isProcessing) PrimaryPurple else TextGray)
        }
    }
}

@Composable
fun LogItem(log: JobLog) {
    AppCard {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = log.step.replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold, color = PrimaryPurple, fontSize = 12.sp)
                val time = try {
                    if (log.timestamp.contains("T")) {
                        log.timestamp.split("T").last().take(8)
                    } else {
                        log.timestamp.takeLast(8)
                    }
                } catch (e: Exception) {
                    "--:--:--"
                }
                Text(text = time, color = TextGray, fontSize = 10.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = log.message, color = Color.White, fontSize = 13.sp)
        }
    }
}
