package com.custom.sangamreels.ui.screens

import android.media.AudioManager
import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
        title = "YouTube Video • Sangam Creator Studio",
        creator = "@sangam_studio_yt",
        platform = PlatformStyle.YOUTUBE,
        videoUri = "https://assets.mixkit.co/videos/preview/mixkit-waves-in-the-water-1164-large.mp4",
        likes = 340
    ),
    SangamVideoPost(
        id = "ig_2",
        title = "Instagram Reel • Sangam Nagpuri Vibes",
        creator = "@sangam.reels",
        platform = PlatformStyle.INSTAGRAM,
        videoUri = "https://assets.mixkit.co/videos/preview/mixkit-tree-with-yellow-flowers-1173-large.mp4",
        likes = 720
    ),
    SangamVideoPost(
        id = "fb_3",
        title = "Facebook Video • Sangam Community Live",
        creator = "@sangam_community",
        platform = PlatformStyle.FACEBOOK,
        videoUri = "https://assets.mixkit.co/videos/preview/mixkit-mother-with-her-little-daughter-eating-a-marshmallow-in-nature-39764-large.mp4",
        likes = 215
    ),
    SangamVideoPost(
        id = "yt_4",
        title = "YouTube Shorts • Nature & Music HD",
        creator = "@budhram_vlogs_yt",
        platform = PlatformStyle.YOUTUBE,
        videoUri = "https://assets.mixkit.co/videos/preview/mixkit-going-down-a-curved-highway-through-a-mountain-range-41576-large.mp4",
        likes = 510
    ),
    SangamVideoPost(
        id = "fb_5",
        title = "Facebook Watch • Sunset & Beats",
        creator = "@sangam_parivar_fb",
        platform = PlatformStyle.FACEBOOK,
        videoUri = "https://assets.mixkit.co/videos/preview/mixkit-aerial-view-of-city-traffic-at-night-11-large.mp4",
        likes = 430
    )
)

@Composable
private fun SideReelActionButton(
    icon: ImageVector,
    label: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            color = Color.Black.copy(alpha = 0.52f),
            shape = CircleShape,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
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
    var liked by remember { mutableStateOf(false) }
    var connected by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var quality by remember { mutableStateOf("Auto") }
    var isLoading by remember { mutableStateOf(true) }
    var playerError by remember { mutableStateOf<String?>(null) }
    var showComments by remember { mutableStateOf(false) }
    var commentDraft by remember { mutableStateOf("") }
    val comments = remember { mutableStateListOf("Mast video hai bhai!", "Full HD chal raha hai!") }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTransformGestures { _, _, zoom, _ ->
                    scale = (scale * zoom).coerceIn(1f, 3.5f)
                }
            }
            .clickable { onPlayClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isPlayingNow) {
            key(post.id, post.videoUri) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            setOnPreparedListener { mp ->
                                isLoading = false
                                playerError = null
                                mp.isLooping = true
                                val vol = if (isMuted) 0f else 1f
                                mp.setVolume(vol, vol)
                                start()
                            }
                            setOnErrorListener { _, what, extra ->
                                isLoading = false
                                playerError = "Stream Error ($what/$extra)"
                                true
                            }
                            setVideoURI(Uri.parse(post.videoUri))
                            requestFocus()
                        }
                    },
                    onRelease = { view ->
                        try {
                            view.stopPlayback()
                        } catch (_: Exception) {
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(scaleX = scale, scaleY = scale)
                )
            }

            if (isLoading && playerError == null) {
                CircularProgressIndicator(color = post.platform.badgeColor)
            }
            if (playerError != null) {
                Surface(color = Color.Black.copy(alpha = 0.78f), shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = playerError!!,
                        color = Color(0xFFF59E0B),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        } else {
            Surface(
                color = post.platform.badgeColor.copy(alpha = 0.85f),
                shape = CircleShape,
                modifier = Modifier.size(62.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.PlayArrow, "Play", tint = Color.White, modifier = Modifier.size(36.dp))
                }
            }
        }

        // Top Platform Badge + Quality Pill
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = post.platform.badgeColor, shape = RoundedCornerShape(8.dp)) {
                Text(
                    text = "${post.platform.label} Mode",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.clickable {
                    quality = when (quality) {
                        "Auto" -> "720p"
                        "720p" -> "1080p"
                        "1080p" -> "4K"
                        else -> "Auto"
                    }
                }
            ) {
                Text(
                    text = "HD: $quality",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Right-Side Instagram-Style Action Stack
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SideReelActionButton(
                icon = if (post.platform == PlatformStyle.YOUTUBE) Icons.Default.ThumbUp else Icons.Default.Favorite,
                label = "${post.likes + if (liked) 1 else 0}",
                tint = if (liked) Color(0xFFEF4444) else Color.White,
                onClick = { liked = !liked }
            )
            SideReelActionButton(
                icon = Icons.Default.ChatBubbleOutline,
                label = "${comments.size}",
                onClick = { showComments = !showComments }
            )
            SideReelActionButton(
                icon = Icons.Default.Share,
                label = if (post.platform == PlatformStyle.INSTAGRAM) "Repost" else "Share",
                onClick = { onPlayClick() }
            )
            SideReelActionButton(
                icon = if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                label = if (saved) "Saved" else "Save",
                tint = if (saved) Color(0xFFF59E0B) else Color.White,
                onClick = { saved = !saved }
            )
            SideReelActionButton(
                icon = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                label = if (isMuted) "Muted" else "Sound",
                onClick = {
                    isMuted = !isMuted
                    val am = context.getSystemService(android.content.Context.AUDIO_SERVICE) as AudioManager
                    am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
                }
            )
        }

        // Bottom-Left Creator & Title Overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                    )
                )
                .padding(start = 14.dp, end = 74.dp, bottom = 20.dp, top = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = post.creator,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall
                )
                Surface(
                    color = if (connected) Color.White.copy(alpha = 0.25f) else post.platform.badgeColor,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.clickable { connected = !connected }
                ) {
                    Text(
                        text = if (connected) post.platform.actionDone else post.platform.actionIdle,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = post.title,
                color = Color.White.copy(alpha = 0.92f),
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "♫ Original Sangam Audio • Swipe Up for Next",
                color = Color(0xFFF59E0B),
                style = MaterialTheme.typography.labelSmall
            )
        }

        if (showComments) {
            Surface(
                color = Color(0xFF171A26).copy(alpha = 0.96f),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${post.platform.label} Comments (${comments.size})", color = Color.White, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { showComments = false }) { Text("Close") }
                    }
                    comments.takeLast(3).forEach { msg ->
                        Text("• $msg", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it },
                            placeholder = { Text("Comment likhein...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            if (commentDraft.isNotBlank()) {
                                comments.add(commentDraft.trim())
                                commentDraft = ""
                            }
                        }) { Text("Post") }
                    }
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
    if (posts.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { posts.size })

    LaunchedEffect(pagerState.currentPage, posts) {
        val currentPost = posts.getOrNull(pagerState.currentPage)
        if (currentPost != null && currentPost.id != activeVideoId) {
            onSelectActiveVideo(currentPost.id)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        val fullScreenHeight = maxHeight
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val post = posts[page]
            PlatformVideoCard(
                post = post,
                height = fullScreenHeight,
                isPlayingNow = pagerState.currentPage == page,
                onPlayClick = { onSelectActiveVideo(post.id) }
            )
        }
    }
}
