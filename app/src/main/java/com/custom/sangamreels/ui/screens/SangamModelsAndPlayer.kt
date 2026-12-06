package com.custom.sangamreels.ui.screens

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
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

enum class PlatformStyle(val label: String, val badgeColor: Color, val actionIdle: String, val actionDone: String) {
    YOUTUBE("YouTube", Color(0xFFEF4444), "Subscribe", "Subscribed"),
    INSTAGRAM("Instagram", Color(0xFFEC4899), "Follow", "Following"),
    FACEBOOK("Facebook", Color(0xFF3B82F6), "Add Friend", "Friends")
}

data class SangamVideoPost(val id: String, val title: String, val creator: String, val platform: PlatformStyle, val videoUri: String, val likes: Int = 120)

val SangamDarkScheme = darkColorScheme(primary = Color(0xFF6366F1), secondary = Color(0xFFF59E0B), background = Color(0xFF0D0F17), surface = Color(0xFF171A26), onPrimary = Color.White, onSecondary = Color.Black, onBackground = Color.White, onSurface = Color.White)
val SangamLightScheme = lightColorScheme(primary = Color(0xFF6366F1), secondary = Color(0xFFF59E0B), background = Color(0xFFF8FAFC), surface = Color.White)

val SampleVideos = listOf(
    SangamVideoPost("yt_1", "YouTube Style Video • Sangam Creator", "Sangam Studio YT", PlatformStyle.YOUTUBE, "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4", 340),
    SangamVideoPost("ig_2", "Instagram Style Reel • Sangam Vibes", "@sangam.reels", PlatformStyle.INSTAGRAM, "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4", 720),
    SangamVideoPost("fb_3", "Facebook Style Post • Sangam Parivar", "Sangam Community Page", PlatformStyle.FACEBOOK, "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4", 215)
)

@Composable
fun SangamLoginView(onLoginSuccess: (String, String, String) -> Unit) {
    var authType by remember { mutableStateOf("Mobile") }
    var idInput by remember { mutableStateOf("") }
    var dobInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    MaterialTheme(colorScheme = SangamDarkScheme) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(20.dp), verticalArrangement = Arrangement.Center) {
            Text("SANGAM REELS", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("एक बार लॉगिन और पासवर्ड सेव करें", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(selected = authType == "Mobile", onClick = { authType = "Mobile" }, label = { Text("Mobile Number") })
                FilterChip(selected = authType == "Google", onClick = { authType = "Google ID" }, label = { Text("Google ID") })
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(value = idInput, onValueChange = { idInput = it }, label = { Text(if (authType == "Mobile") "Mobile Number *" else "Google Email ID *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(value = dobInput, onValueChange = { dobInput = it }, label = { Text("Date of Birth (DD/MM/YYYY) *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(value = passwordInput, onValueChange = { passwordInput = it }, label = { Text("Password (min 6 chars) *") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
            if (errorText != null) {
                Spacer(Modifier.height(8.dp))
                Text(errorText!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = {
                    if (idInput.isNotBlank() && dobInput.isNotBlank() && passwordInput.length >= 6) {
                        errorText = null
                        onLoginSuccess(idInput.trim(), dobInput.trim(), passwordInput)
                    } else errorText = "Mobile/Google ID, DOB और कम से कम 6 अक्षरों का Password ज़रूरी है।"
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Save & Continue to SANGAM REELS") }
        }
    }
}

@Composable
private fun PlatformVideoCard(post: SangamVideoPost, height: Dp, isPlayingNow: Boolean, onPlayClick: () -> Unit) {
    var scale by remember { mutableFloatStateOf(1f) }
    var showControls by remember { mutableStateOf(false) }
    var selectedQuality by remember { mutableStateOf("4K") }
    var isBuffering by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var liked by remember { mutableStateOf(false) }
    var connected by remember { mutableStateOf(false) }

    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column {
            Box(
                modifier = Modifier.fillMaxWidth().height(height).background(Brush.verticalGradient(listOf(Color(0xFF1E2235), Color(0xFF0D0F17)))).pointerInput(Unit) { detectTransformGestures { _, _, zoom, _ -> scale = (scale * zoom).coerceIn(1f, 3.5f) } }.clickable { if (!isPlayingNow) onPlayClick() else showControls = !showControls },
                contentAlignment = Alignment.Center
            ) {
                Surface(color = post.platform.badgeColor, shape = RoundedCornerShape(8.dp), modifier = Modifier.align(Alignment.TopStart).padding(10.dp)) {
                    Text("${post.platform.label} Mode", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
                if (isPlayingNow) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                val controller = MediaController(ctx); controller.setAnchorView(this); setMediaController(controller)
                                setOnPreparedListener { mp -> isBuffering = false; errorMsg = null; mp.isLooping = true; start() }
                                setOnErrorListener { _, what, extra -> isBuffering = false; errorMsg = "वीडियो प्ले नहीं हो पाया ($what/$extra)।"; true }
                                setVideoURI(Uri.parse(post.videoUri))
                            }
                        },
                        modifier = Modifier.fillMaxSize().graphicsLayer(scaleX = scale, scaleY = scale)
                    )
                    if (isBuffering && errorMsg == null) Surface(color = Color.Black.copy(alpha = 0.7f), shape = RoundedCornerShape(10.dp)) { Text("Starting ${post.platform.label} Player...", color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) }
                    if (errorMsg != null) Text(errorMsg!!, color = Color(0xFFF59E0B), modifier = Modifier.padding(16.dp))
                    if (showControls) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)) {
                            listOf("4K", "1080p", "720p", "Auto").forEach { q -> FilterChip(selected = selectedQuality == q, onClick = { selectedQuality = q }, label = { Text(q) }) }
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(color = post.platform.badgeColor, shape = RoundedCornerShape(50), modifier = Modifier.size(64.dp)) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.PlayArrow, "Play", tint = Color.White, modifier = Modifier.size(36.dp)) } }
                        Spacer(Modifier.height(8.dp))
                        Text("Play ${post.platform.label} Video ($selectedQuality)", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            if (!isPlayingNow || showControls) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Text(post.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(post.creator, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        Button(onClick = { connected = !connected }, colors = ButtonDefaults.buttonColors(containerColor = post.platform.badgeColor)) {
                            Text(if (connected) post.platform.actionDone else post.platform.actionIdle)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilterChip(selected = liked, onClick = { liked = !liked }, label = { Text("Like (${post.likes + if (liked) 1 else 0})") }, leadingIcon = { Icon(Icons.Default.Favorite, "Like") })
                        Text("Pinch to Zoom", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }
}

@Composable
fun VideoListFeed(posts: List<SangamVideoPost>, activeVideoId: String, onSelectActiveVideo: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxSize()) {
        items(posts, key = { it.id }) { post ->
            val cardHeight = when (post.platform) {
                PlatformStyle.YOUTUBE -> 230.dp
                PlatformStyle.INSTAGRAM -> 420.dp
                PlatformStyle.FACEBOOK -> 280.dp
            }
            PlatformVideoCard(post, cardHeight, activeVideoId == post.id) { onSelectActiveVideo(post.id) }
        }
    }
}
