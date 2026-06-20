package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.theme.MyApplicationTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Onboarding) }
                var selectedProjectId by remember { mutableStateOf("") }

                when (val screen = currentScreen) {
                    is Screen.Onboarding -> OnboardingScreen(
                        onGetStarted = { currentScreen = Screen.Dashboard }
                    )
                    is Screen.Dashboard -> MainScreen(
                        onNavigateToCreate = { currentScreen = Screen.CreateProject },
                        onNavigateToDetails = { id ->
                            selectedProjectId = id
                            currentScreen = Screen.ProjectDetails
                        }
                    )
                    is Screen.CreateProject -> CreateProjectScreen(
                        onBack = { currentScreen = Screen.Dashboard },
                        onCreate = { currentScreen = Screen.Dashboard }
                    )
                    is Screen.ProjectDetails -> ProjectDetailsScreen(
                        projectId = selectedProjectId,
                        onBack = { currentScreen = Screen.Dashboard }
                    )
                }
            }
        }
    }
}

sealed class Screen {
    object Onboarding : Screen()
    object Dashboard : Screen()
    object CreateProject : Screen()
    object ProjectDetails : Screen()
}
