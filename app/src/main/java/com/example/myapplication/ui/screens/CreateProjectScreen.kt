package com.example.myapplication.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.ui.components.PrimaryButton
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.DubbingViewModel
import com.example.myapplication.data.remote.UriRequestBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.InputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProjectScreen(
    onBack: () -> Unit,
    onCreate: () -> Unit,
    viewModel: DubbingViewModel = hiltViewModel()
) {
    var projectName by remember { mutableStateOf("") }
    var sourceLanguage by remember { mutableStateOf("English") }
    var targetLanguage by remember { mutableStateOf("Hindi") }
    var selectedVoice by remember { mutableStateOf("Aria (Female)") }
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedFileUri = uri
    }

    val languages = listOf("English" to "en", "Hindi" to "hi", "Tamil" to "ta")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Project", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBg,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = DarkBg
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(text = "Upload Media", fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(12.dp))
            
            // Upload Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(DarkSurface, RoundedCornerShape(16.dp))
                    .border(1.dp, if(selectedFileUri != null) PrimaryPurple else Color(0xFF2E2E38), RoundedCornerShape(16.dp))
                    .clickable { launcher.launch("video/*") },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.CloudUpload,
                        contentDescription = null,
                        tint = if(selectedFileUri != null) PrimaryPurple else TextGray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    if (selectedFileUri != null) {
                        Text("File Selected", color = Color.White, fontWeight = FontWeight.Bold)
                        Text(selectedFileUri?.lastPathSegment ?: "video.mp4", color = TextGray, fontSize = 12.sp)
                    } else {
                        Text("Click to select a video file", color = TextGray)
                        Text("or drag & drop here", color = TextGray, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { launcher.launch("video/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
                    ) {
                        Text(if(selectedFileUri != null) "Change File" else "Browse Files")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Project Name", fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            TextField(
                value = projectName,
                onValueChange = { projectName = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Product Explainer Video", color = TextGray) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Source Language", fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    LanguageDropdown(sourceLanguage, languages.map { it.first }) { sourceLanguage = it }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Target Language", fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    LanguageDropdown(targetLanguage, languages.map { it.first }) { targetLanguage = it }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Voice", fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            VoiceSelector(selectedVoice) { selectedVoice = it }

            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                text = "Create Project",
                enabled = selectedFileUri != null,
                onClick = {
                    selectedFileUri?.let { uri ->
                        // Using UriRequestBody to stream the file instead of reading all bytes into memory
                        // This prevents HTTP 500/Crash due to OutOfMemory or buffer issues
                        val requestFile = UriRequestBody(context, uri, "video/mp4")
                        val multipartBody = MultipartBody.Part.createFormData("file", "video.mp4", requestFile)
                        
                        val srcCode = languages.find { it.first == sourceLanguage }?.second ?: "en"
                        val tgtCode = languages.find { it.first == targetLanguage }?.second ?: "hi"

                        viewModel.createJob(
                            multipartBody,
                            projectName.ifBlank { "New Project" },
                            srcCode,
                            tgtCode
                        )
                        onCreate()
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageDropdown(selected: String, options: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        Surface(
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            color = DarkSurface,
            shape = RoundedCornerShape(12.dp),
            onClick = { expanded = true }
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = selected, color = Color.White)
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextGray)
            }
        }

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(DarkSurface)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, color = Color.White) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                    modifier = Modifier.background(DarkSurface)
                )
            }
        }
    }
}

@Composable
fun VoiceSelector(selected: String, onSelect: (String) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DarkSurface,
        shape = RoundedCornerShape(12.dp),
        onClick = { /* Open selection */ }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = selected, color = Color.White)
            Text(text = "+", color = PrimaryPurple, fontSize = 20.sp)
        }
    }
}
