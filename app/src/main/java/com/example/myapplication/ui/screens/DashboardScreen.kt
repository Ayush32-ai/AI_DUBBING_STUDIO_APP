package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.data.model.DubbingJob
import com.example.myapplication.ui.components.AppCard
import com.example.myapplication.ui.components.SectionHeader
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.DubbingUiState
import com.example.myapplication.viewmodel.DubbingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onCreateProject: () -> Unit,
    onProjectClick: (String) -> Unit, // This will be the project ID
    viewModel: DubbingViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableStateOf(0) }
    val jobs by viewModel.jobs.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            if (selectedTab == 0) {
                TopAppBar(
                    title = { Text("Dashboard", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                    navigationIcon = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.fetchJobs() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                        }
                        Box {
                            IconButton(onClick = {}) {
                                Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                            }
                            // Notification dot
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color.Red, CircleShape)
                                    .align(Alignment.TopEnd)
                                    .padding(top = 12.dp, end = 12.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DarkBg,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                tonalElevation = 0.dp
            ) {
                val navItems = listOf(
                    NavItem("Home", Icons.Default.Home, 0),
                    NavItem("Projects", Icons.Default.VideoLibrary, 1),
                    NavItem("Queue", Icons.Default.Queue, 2),
                    NavItem("Profile", Icons.Default.Person, 3)
                )
                
                navItems.forEach { item ->
                    NavigationBarItem(
                        selected = selectedTab == item.index,
                        onClick = { selectedTab = item.index },
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryPurple,
                            selectedTextColor = PrimaryPurple,
                            unselectedIconColor = TextGray,
                            unselectedTextColor = TextGray,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        },
        containerColor = DarkBg
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            Column {
                // Global status bar for errors/loading
                when (val state = uiState) {
                    is DubbingUiState.Error -> {
                        Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Error: ${state.message}",
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontSize = 12.sp
                                )
                                TextButton(onClick = { viewModel.fetchJobs() }) {
                                    Text("Retry", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                    is DubbingUiState.Loading -> {
                        Column {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = PrimaryPurple)
                            Surface(color = PrimaryPurple.copy(alpha = 0.1f), modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Uploading Video... Please wait.",
                                    modifier = Modifier.padding(8.dp),
                                    color = PrimaryPurple,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    else -> {}
                }

                when (selectedTab) {
                    0 -> DashboardHome(onCreateProject, onProjectClick, jobs)
                    2 -> ProcessingQueueHome(jobs)
                    3 -> ProfileScreen()
                    else -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Projects List Coming Soon", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardHome(
    onCreateProject: () -> Unit,
    onProjectClick: (String) -> Unit,
    jobs: List<DubbingJob> = emptyList()
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            CreateProjectCardGradient(onClick = onCreateProject)
            Spacer(modifier = Modifier.height(24.dp))
            SectionHeader(title = "Recent Projects", actionText = "View All")
        }

        if (jobs.isEmpty()) {
            val mockProjects = listOf(
                RecentProject("Startup Pitch Video", "Hindi", "Completed", 1.0f, id = "mock-1"),
                RecentProject("Product Explainer", "Tamil", "In Progress", 0.65f, id = "mock-2"),
                RecentProject("Interview Session", "English", "Completed", 1.0f, id = "mock-3"),
                RecentProject("Course Trailer", "Telugu", "Failed", 0.4f, id = "mock-4")
            )
            items(mockProjects) { project ->
                RecentProjectItemRefined(project, onClick = { onProjectClick(project.id) })
                Spacer(modifier = Modifier.height(12.dp))
            }
        } else {
            items(jobs) { job ->
                val project = RecentProject(
                    job.title, 
                    job.targetLanguage, 
                    job.status, 
                    job.progressPercentage / 100f,
                    job.currentStep
                )
                RecentProjectItemRefined(project, onClick = { onProjectClick(job.id) })
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun CreateProjectCardGradient(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(AccentGradientStart, AccentGradientEnd)
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Create New Project",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Upload a video or audio file",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
            Surface(
                modifier = Modifier.size(44.dp),
                color = Color.White.copy(alpha = 0.2f),
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.padding(10.dp))
            }
        }
    }
}

@Composable
fun RecentProjectItemRefined(project: RecentProject, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = CardBg,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF2E2E38)),
                contentAlignment = Alignment.Center
            ) {
                Text("🖼️", fontSize = 24.sp)
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = project.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = project.language, fontSize = 12.sp, color = TextGray)
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.size(3.dp).background(TextGray, CircleShape))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = project.status,
                        fontSize = 12.sp,
                        color = when(project.status.lowercase()) {
                            "completed" -> StatusCompleted
                            "failed" -> StatusFailed
                            else -> StatusProcessing
                        }
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                if (project.status.lowercase() == "processing" || project.status.lowercase() == "pending") {
                    val stepDisplay = project.currentStep.ifBlank { "Initializing" }
                    Text(
                        text = "Current: ${stepDisplay.lowercase().replaceFirstChar { it.uppercase() }}", 
                        fontSize = 10.sp, 
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { project.progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                    color = if (project.status.lowercase() == "failed") StatusFailed else PrimaryPurple,
                    trackColor = Color(0xFF14141A)
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            if (project.status.lowercase() == "failed") {
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E2E38)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(28.dp),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("Retry", fontSize = 11.sp, color = Color.White)
                }
            } else {
                Text(text = "${(project.progress * 100).toInt()}%", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ProcessingQueueHome(jobs: List<DubbingJob> = emptyList()) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(modifier = Modifier.height(16.dp))
        Text("Processing Queue", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(24.dp))
        
        val activeJobs = jobs.filter { 
            val status = it.status.lowercase()
            status == "pending" || status == "processing"
        }

        if (activeJobs.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No active jobs in queue", color = TextGray)
            }
        } else {
            LazyColumn {
                items(activeJobs) { job ->
                    QueueItemRow(
                        QueueItem(
                            title = job.title,
                            language = job.targetLanguage,
                            progress = job.progressPercentage / 100f,
                            timeLeft = "Processing..." // Backend doesn't provide time left yet
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "System Status", fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(12.dp))
        AppCard {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(StatusCompleted, CircleShape))
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "All Systems Operational", color = Color.White, fontSize = 14.sp)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

data class NavItem(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val index: Int)

data class RecentProject(
    val title: String,
    val language: String,
    val status: String,
    val progress: Float,
    val currentStep: String = "",
    val id: String = ""
)
