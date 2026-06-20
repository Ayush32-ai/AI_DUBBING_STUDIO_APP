package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.DarkBg
import com.example.myapplication.ui.theme.DarkSurface
import com.example.myapplication.ui.theme.PrimaryPurple
import com.example.myapplication.ui.theme.TextGray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectLanguageScreen(onBack: () -> Unit, onSelected: (String) -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf("Tamil") }

    val recentLanguages = listOf("Tamil", "Hindi", "Telugu")
    val allLanguages = listOf("English", "Kannada", "Malayalam", "Bengali", "Marathi")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Language", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search language", color = TextGray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextGray) },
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

            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn {
                item {
                    Text(text = "Recent", fontWeight = FontWeight.Bold, color = TextGray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                items(recentLanguages) { lang ->
                    LanguageItem(lang, lang == selectedLanguage) {
                        selectedLanguage = lang
                        onSelected(lang)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(text = "All Languages", fontWeight = FontWeight.Bold, color = TextGray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                }

                items(allLanguages) { lang ->
                    LanguageItem(lang, lang == selectedLanguage) {
                        selectedLanguage = lang
                        onSelected(lang)
                    }
                }
            }
        }
    }
}

@Composable
fun LanguageItem(name: String, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Flag placeholder
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(Color.DarkGray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🇮🇳", fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = name, color = Color.White, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
        }

        RadioButton(
            selected = isSelected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = PrimaryPurple, unselectedColor = TextGray)
        )
    }
}
