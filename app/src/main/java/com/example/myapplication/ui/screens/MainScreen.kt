package com.example.myapplication.ui.screens

import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.viewmodel.DubbingViewModel
import com.example.myapplication.MainActivity
import com.example.myapplication.Screen

@Composable
fun MainScreen(
    viewModel: DubbingViewModel = hiltViewModel(),
    onNavigateToCreate: () -> Unit = {},
    onNavigateToDetails: (String) -> Unit = {} // Expecting ID
) {
    val uiState by viewModel.uiState.collectAsState()
    val jobs by viewModel.jobs.collectAsState()

    // Since DashboardScreen is our main entry point now, we handle navigation here or 
    // simply let MainActivity manage the Screen state.
    // In this project, MainActivity manages the Screen state, so we just use the DashboardScreen UI.
    
    DashboardScreen(
        onCreateProject = onNavigateToCreate,
        onProjectClick = onNavigateToDetails
    )
}
