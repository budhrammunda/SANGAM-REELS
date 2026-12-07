package com.custom.sangamreels.ui.screens

import android.media.AudioManager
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

enum class PlatformStyle(val label: String, val badgeColor: Color, val actionIdle: String, val actionDone: String) {
    YOUTUBE("YouTube", Color(0xFFEF4444), "Subscribe", "Subscribed"),
    INSTAGRAM("Instagram", Color(0xFFEC4899), "Follow", "Following"),
    FACEBOOK("Facebook", Color(0xFF3B82F6), "Add Friend", "Friends")
}

data class SangamVideoPost(
    val id: String,
    val title: String,
    val creator: String,
    val platform: PlatformStyle,
    val videoUri: String,
    val likes: Int = 120
)

val SampleVideos = listOf(
    SangamVideoPost(
        id = "yt_1",
        title = "YouTube Video • Sangam Creator",
        creator = "Channel: Sangam Studio YT",
        platform = PlatformStyle.YOUTUBE,
        videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        likes = 340
    ),
    SangamVideoPost(
        id = "ig_2",
        title = "Instagram Reel • Sangam Vibes",
        creator = "ID/Channel: @sangam.reels",
        platform = PlatformStyle.INSTAGRAM,
        videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
        likes = 720
    ),
    SangamVideoPost(
        id = "fb_3",
        title = "Facebook Video • Sangam Parivar",
        creator = "Page/Channel: Sangam Community",
        platform = PlatformStyle.FACEBOOK,
        videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
        likes = 215
    )
)

@Composable
private fun VideoPosterBanner(
    post: SangamVideoPost,
    quality: String,
    isPlaying: Boolean,
    statusText: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        post.platform.badgeColor.copy(alpha = 0.45f),
                        Color(0xFF171A26),
                        Color(0xFF0D0F17)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 18.dp)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.65f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "${post.platform.label} • $quality • $statusText",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Text(
                text = post.title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = post.creator,
                color = Color(0xFFF59E0B),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun PlatformVideoCard(
    post: SangamVideoPost,
    height: Dp,
    isPlayingNow: Boolean,
    onPlayClick: () -> Unit
) {
    val context = LocalContext.current
    var scale by remember { mutableFloatStateOf(1f) }
    var showControls by remember { mutableStateOf(false) }
    var selectedQuality by remember { mutableStateOf("Auto") }
    var videoStarted by remember { mutableStateOf(false) }
    var playerNote by remember { mutableStateOf("Tap Play") }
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
                    .background(Color(0xFF0D0F17))
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 3.5f)
                        }
                    }
                    .clickable {
                        if (!isPlayingNow) {
                            videoStarted = false
                            playerNote = "Loading Stream..."
                            onPlayClick()
                        } else {
                            showControls = !showControls
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                VideoPosterBanner(
                    post = post,
                    quality = selectedQuality,
                    isPlaying = isPlayingNow,
                    statusText = if (isPlayingNow) playerNote else "Ready"
                )

                if (isPlayingNow) {
                    key(post.id, post.videoUri) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setZOrderMediaOverlay(true)
                                    val controller = MediaController(ctx)
                                    controller.setAnchorView(this)
                                    setMediaController(controller)
                                    setOnPreparedListener { mp ->
                                        videoStarted = true
                                        playerNote = "Playing"
                                        mp.isLooping = true
                                        mp.setVolume(1f, 1f)
                                        start()
                                    }
                                    setOnErrorListener { _, _, _ ->
                                        videoStarted = false
                                        playerNote = "Stream Unavailable (Info Shown)"
                                        true
                                    }
                                    setVideoURI(Uri.parse(post.videoUri))
                                    requestFocus()
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    alpha = if (videoStarted) 1f else 0f
                                )
                        )
                    }
                } else {
                    Surface(
                        color = post.platform.badgeColor,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 64.dp)
                            .size(56.dp)
                            .clickable {
                                videoStarted = false
                                playerNote = "Loading Stream..."
                                onPlayClick()
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.PlayArrow, "Play", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }
                }

                Surface(
                    color = post.platform.badgeColor,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                ) {
                    Text(
                        text = post.platform.label,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp)
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .size(40.dp)
                            .clickable {
                                val audioManager = context.getSystemService(android.content.Context.AUDIO_SERVICE) as AudioManager
                                audioManager.adjustStreamVolume(
                                    AudioManager.STREAM_MUSIC,
                                    AudioManager.ADJUST_RAISE,
                                    AudioManager.FLAG_SHOW_UI
                                )
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.VolumeUp, "Volume", tint = Color.White)
                        }
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .size(40.dp)
                            .clickable {
                                videoStarted = false
                                onPlayClick()
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlayingNow) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.White
                            )
                        }
                    }
                }

                if (showControls) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                    ) {
                        listOf("Auto", "720p", "1080p", "4K").forEach { q ->
                            FilterChip(
                                selected = selectedQuality == q,
                                onClick = { selectedQuality = q },
                                label = { Text(q) }
                            )
                        }
                    }
                }
            }

            Column(Modifier.padding(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(post.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(post.creator, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    Button(
                        onClick = { connected = !connected },
                        colors = ButtonDefaults.buttonColors(containerColor = post.platform.badgeColor)
                    ) {
                        Text(if (connected) post.platform.actionDone else post.platform.actionIdle)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilterChip(
                        selected = liked,
                        onClick = { liked = !liked },
                        label = { Text("Like (${post.likes + if (liked) 1 else 0})") },
                        leadingIcon = { Icon(Icons.Default.Favorite, "Like") }
                    )
                    Text("Pinch to Zoom", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
            }
        }
    }
}

@Composable
fun VideoListFeed(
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
            PlatformVideoCard(post, cardHeight, activeVideoId == post.id) { onSelectActiveVideo(post.id) }
        }
    }
}
