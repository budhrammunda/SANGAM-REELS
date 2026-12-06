package com.custom.sangamreels.ui.screens

import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.util.Locale

enum class PlatformStyle(
    val label: String,
    val badgeColor: Color,
    val actionIdle: String,
    val actionDone: String
) {
    YOUTUBE("YouTube", Color(0xFFEF4444), "Subscribe", "Subscribed"),
    INSTAGRAM("Instagram", Color(0xFFEC4899), "Follow", "Following"),
    FACEBOOK("Facebook", Color(0xFF3B82F6), "Add Friend", "Friends")
}

data class SangamVideoPost(
    val id: String,
    val title: String,
    val creator: String,
    val platform: PlatformStyle,
    val videoUrl: String,
    val likes: Int = 120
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
        id = "yt_1",
        title = "YouTube Style Video • Sangam Creator",
        creator = "Sangam Studio YT",
        platform = PlatformStyle.YOUTUBE,
        videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
        likes = 340
    ),
    SangamVideoPost(
        id = "ig_2",
        title = "Instagram Style Reel • Sangam Vibes",
        creator = "@sangam.reels",
        platform = PlatformStyle.INSTAGRAM,
        videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
        likes = 720
    ),
    SangamVideoPost(
        id = "fb_3",
        title = "Facebook Style Post • Sangam Parivar",
        creator = "Sangam Community Page",
        platform = PlatformStyle.FACEBOOK,
        videoUrl = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
        likes = 215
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
private fun PlatformVideoCard(
    post: SangamVideoPost,
    height: Dp,
    isPlayingNow: Boolean,
    onPlayClick: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var showControls by remember { mutableStateOf(false) }
    var selectedQuality by remember { mutableStateOf("4K") }
    var isBuffering by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var liked by remember { mutableStateOf(false) }
    var connected by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1E2235), Color(0xFF0D0F17))
                        )
                    )
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 3.5f)
                        }
                    }
                    .clickable {
                        if (!isPlayingNow) {
                            onPlayClick()
                        } else {
                            showControls = !showControls
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = post.platform.badgeColor,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${post.platform.label} Mode",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                if (isPlayingNow) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                val controller = MediaController(ctx)
                                controller.setAnchorView(this)
                                setMediaController(controller)
                                setOnPreparedListener { mp ->
                                    isBuffering = false
                                    errorMsg = null
                                    mp.isLooping = true
                                    start()
                                }
                                setOnErrorListener { _, what, extra ->
                                    isBuffering = false
                                    errorMsg = "Video play nahi ho paaya ($what/$extra). Phone gallery se video chunein ya data check karein."
                                    true
                                }
                                setVideoURI(Uri.parse(post.videoUrl))
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(scaleX = scale, scaleY = scale)
                    )

                    if (isBuffering && errorMsg == null) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Starting ${post.platform.label} Player...",
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }

                    if (errorMsg != null) {
                        Text(
                            text = errorMsg!!,
                            color = Color(0xFFF59E0B),
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    if (showControls) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            listOf("4K", "1080p", "720p", "Auto").forEach { q ->
                                FilterChip(
                                    selected = selectedQuality == q,
                                    onClick = { selectedQuality = q },
                                    label = { Text(q) }
                                )
                            }
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            color = post.platform.badgeColor,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Play ${post.platform.label} Video ($selectedQuality)",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (!isPlayingNow || showControls) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = post.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = post.creator,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Button(
                            onClick = { connected = !connected },
                            colors = ButtonDefaults.buttonColors(containerColor = post.platform.badgeColor)
                        ) {
                            Text(if (connected) post.platform.actionDone else post.platform.actionIdle)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilterChip(
                            selected = liked,
                            onClick = { liked = !liked },
                            label = { Text("Like (${post.likes + if (liked) 1 else 0})") },
                            leadingIcon = {
                                Icon(Icons.Default.Favorite, contentDescription = "Like")
                            }
                        )
                        Text(
                            text = "Pinch to Zoom",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoListFeed(
    posts: List<SangamVideoPost>,
    activeVideoId: String,
    onSelectActiveVideo: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(posts, key = { it.id }) { post ->
            val cardHeight = when (post.platform) {
                PlatformStyle.YOUTUBE -> 230.dp
                PlatformStyle.INSTAGRAM -> 420.dp
                PlatformStyle.FACEBOOK -> 280.dp
            }
            PlatformVideoCard(
                post = post,
                height = cardHeight,
                isPlayingNow = activeVideoId == post.id,
                onPlayClick = { onSelectActiveVideo(post.id) }
            )
        }
    }
}

@Composable
fun SangamMainShell(
    onLogout: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var darkMode by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPlatformFilter by remember { mutableStateOf<PlatformStyle?>(null) }
    val videoList = remember { mutableStateListOf<SangamVideoPost>().apply { addAll(SampleVideos) } }
    var activeVideoId by remember { mutableStateOf("yt_1") }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            searchQuery = spoken
        }
    }

    val pickLocalVideoLauncher = rememberLauncherForActivityResult(
  
