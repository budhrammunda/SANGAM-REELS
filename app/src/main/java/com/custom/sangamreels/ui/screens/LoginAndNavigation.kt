package com.custom.sangamreels.ui.screens

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

data class SangamVideoPost(
    val id: String,
    val title: String,
    val creator: String,
    val videoUrl: String
)

private val SangamDarkScheme = darkColorScheme(
    primary = Color(0xFF6366F1),
    secondary = Color(0xFFF59E0B),
    background = Color(0xFF0D0F17),
    surface = Color(0xFF171A26),
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

private val SangamLightScheme = lightColorScheme(
    primary = Color(0xFF6366F1),
    secondary = Color(0xFFF59E0B),
    background = Color(0xFFF8FAFC),
    surface = Color.White
)

private val SampleVideos = listOf(
    SangamVideoPost(
        id = "v1",
        title = "Sangam Spotlight Video 1",
        creator = "Sangam Creator • YouTube Style",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
    ),
    SangamVideoPost(
        id = "v2",
        title = "Sangam Spotlight Video 2",
        creator = "Sangam Reel • Instagram Style",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
    ),
    SangamVideoPost(
        id = "v3",
        title = "Sangam Status Clip 3",
        creator = "Sangam Status • Facebook Style",
        videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4"
    )
)

@Composable
fun LoginGateScreen(
    onLoginSuccess: (String, String, String) -> Unit
) {
    var authType by remember { mutableStateOf("Mobile") }
    var idInput by remember { mutableStateOf("") }
    var dobInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    MaterialTheme(colorScheme = SangamDarkScheme) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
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
                text = "Ek baar login aur password save karein",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = authType == "Mobile",
                    onClick = { authType = "Mobile" },
                    label = { Text("Mobile Number") }
                )
                FilterChip(
                    selected = authType == "Google",
                    onClick = { authType = "Google ID" },
                    label = { Text("Google ID") }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = idInput,
                onValueChange = { idInput = it },
                label = { Text(if (authType == "Mobile") "Mobile Number *" else "Google Email ID *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = dobInput,
                onValueChange = { dobInput = it },
                label = { Text("Date of Birth (DD/MM/YYYY) *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = passwordInput,
                onValueChange = { passwordInput = it },
                label = { Text("Password (min 6 chars) *") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorText!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = {
                    if (idInput.isNotBlank() && dobInput.isNotBlank() && passwordInput.length >= 6) {
                        errorText = null
                        onLoginSuccess(idInput.trim(), dobInput.trim(), passwordInput)
                    } else {
                        errorText = "Mobile/Google ID, DOB aur kam se kam 6 aksharon ka Password zaroori hai."
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Save & Continue to SANGAM REELS")
            }
        }
    }
}

@Composable
private fun SangamVideoBox(
    videoUrl: String,
    height: Dp,
    autoStart: Boolean
) {
    AndroidView(
        factory = { ctx ->
            VideoView(ctx).apply {
                val controller = MediaController(ctx)
                controller.setAnchorView(this)
                setMediaController(controller)
                try {
                    setVideoURI(Uri.parse(videoUrl))
                    setOnPreparedListener { mp ->
                        mp.isLooping = true
                        if (autoStart) {
                            start()
                        }
                    }
                } catch (_: Exception) {
                }
            }
        },
        update = { view ->
            try {
                if (autoStart && !view.isPlaying) {
                    view.start()
                }
            } catch (_: Exception) {
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(Color.Black)
    )
}

@Composable
private fun VideoListFeed(
    posts: List<SangamVideoPost>,
    videoHeight: Dp
) {
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(posts, key = { it.id }) { post ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SangamVideoBox(
                        videoUrl = post.videoUrl,
                        height = videoHeight,
                        autoStart = true
                    )
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = post.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = post.creator,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SangamMainShell(
    onLogout: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var darkMode by remember { mutableStateOf(true) }

    MaterialTheme(colorScheme = if (darkMode) SangamDarkScheme else SangamLightScheme) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Movie, contentDescription = "Reels") },
                        label = { Text("Reels") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.Add, contentDescription = "Create") },
                        label = { Text("Create") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Default.PlayCircle, contentDescription = "Status") },
                        label = { Text("Status") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile") }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> VideoListFeed(posts = SampleVideos, videoHeight = 240.dp)
                    1 -> VideoListFeed(posts = SampleVideos.reversed(), videoHeight = 360.dp)
                    2 -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Create (+) & Live Ready",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    3 -> VideoListFeed(posts = SampleVideos, videoHeight = 260.dp)
                    else -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Profile & Settings",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { darkMode = !darkMode },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Text(if (darkMode) "Switch to Light Mode" else "Switch to Dark Mode")
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(onClick = onLogout) {
                            Text("Logout (Login Again)")
                        }
                    }
                }
            }
        }
    }
}
