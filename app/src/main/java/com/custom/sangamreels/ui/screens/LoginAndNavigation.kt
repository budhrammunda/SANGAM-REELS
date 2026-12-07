package com.custom.sangamreels.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

private val NavDark = darkColorScheme(
    primary = Color(0xFF6366F1),
    secondary = Color(0xFFF59E0B),
    background = Color(0xFF0D0F17),
    surface = Color(0xFF171A26),
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

private val NavLight = lightColorScheme(
    primary = Color(0xFF6366F1),
    secondary = Color(0xFFF59E0B),
    background = Color(0xFFF8FAFC),
    surface = Color.White
)

@Composable
fun SangamLoginView(
    onLoginSuccess: (String, String, String) -> Unit
) {
    var authType by remember { mutableStateOf("Mobile") }
    var idInput by remember { mutableStateOf("") }
    var dobInput by remember { mutableStateOf("01/01/2004") }
    var passwordInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    MaterialTheme(colorScheme = NavDark) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "SANGAM REELS",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Login ID, DOB, Password aur OTP se aage badhein",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = authType == "Mobile",
                    onClick = { authType = "Mobile" },
                    label = { Text("Mobile Number") }
                )
                FilterChip(
                    selected = authType == "Google",
                    onClick = { authType = "Google" },
                    label = { Text("Google ID") }
                )
            }

            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = idInput,
                onValueChange = { idInput = it },
                label = { Text(if (authType == "Mobile") "Mobile Number *" else "Google Email ID *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = dobInput,
                onValueChange = { dobInput = it },
                label = { Text("Date of Birth (DD/MM/YYYY) *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = passwordInput,
                onValueChange = { passwordInput = it },
                label = { Text("Password (min 6 chars) *") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = otpInput,
                onValueChange = { otpInput = it },
                label = { Text("OTP (482910) *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorText != null) {
                Spacer(Modifier.height(8.dp))
                Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    val otpOk = authType != "Mobile" || otpInput.trim() == "482910"
                    if (idInput.isNotBlank() && dobInput.isNotBlank() && passwordInput.length >= 6 && otpOk) {
                        errorText = null
                        onLoginSuccess(idInput.trim(), dobInput.trim(), passwordInput)
                    } else {
                        errorText = "ID, DOB, kam se kam 6 aksharon ka Password aur sahi OTP (482910) zaroori hai."
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Save & Continue to SANGAM REELS")
            }
        }
    }
}

@Composable
fun SangamAppRoot(
    initialLoggedIn: Boolean = false,
    initialUserId: String = "",
    initialDarkMode: Boolean = true,
    onSaveSession: (Boolean, String, Boolean) -> Unit = { _, _, _ -> }
) {
    var isLoggedIn by remember { mutableStateOf(initialLoggedIn) }
    var savedId by remember { mutableStateOf(initialUserId) }
    var darkMode by remember { mutableStateOf(initialDarkMode) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf<PlatformStyle?>(null) }
    var activeVideoId by remember { mutableStateOf(SampleVideos.first().id) }
    val allVideos = remember { mutableStateListOf<SangamVideoPost>().apply { addAll(SampleVideos) } }

    val filteredVideos = remember(allVideos.size, searchQuery, selectedPlatform) {
        allVideos.filter { item ->
            val matchPlatform = selectedPlatform == null || item.platform == selectedPlatform
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.creator.lowercase().contains(q) ||
                item.platform.label.lowercase().contains(q)
            matchPlatform && matchQuery
        }
    }

    MaterialTheme(colorScheme = if (darkMode) NavDark else NavLight) {
        if (!isLoggedIn) {
            SangamLoginView { userId, _, _ ->
                savedId = userId
                isLoggedIn = true
                onSaveSession(true, userId, darkMode)
            }
        } else {
            SangamMainScreenContent(
                darkMode = darkMode,
                onToggleDarkMode = {
                    darkMode = !darkMode
                    onSaveSession(isLoggedIn, savedId, darkMode)
                },
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                selectedPlatformFilter = selectedPlatform,
                onSelectPlatformFilter = { selectedPlatform = it },
                videos = filteredVideos,
                allVideosCount = allVideos.size,
                onAddSampleClip = { p ->
                    val newId = "clip_${p.name}_${allVideos.size + 1}"
                    allVideos.add(
                        0,
                        SangamVideoPost(
                            id = newId,
                            title = "${p.label} Clip • ${savedId.ifBlank { "Sangam User" }}",
                            creator = "Sangam Creator",
                            platform = p,
                            videoUri = SampleVideos.first().videoUri,
                            likes = 1
                        )
                    )
                    activeVideoId = newId
                },
                activeVideoId = activeVideoId,
                onSelectActiveVideo = { activeVideoId = it },
                onLogout = {
                    isLoggedIn = false
                    onSaveSession(false, savedId, darkMode)
                }
            )
        }
    }
}
