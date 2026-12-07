package com.custom.sangamreels.ui.screens

import android.annotation.SuppressLint
import android.media.AudioManager
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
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
        videoUri = "https://www.youtube.com/embed/aqz-KE-bpKQ?autoplay=1&playsinline=1&rel=0",
        likes = 340
    ),
    SangamVideoPost(
        id = "ig_2",
        title = "Instagram Reel • Sangam Nagpuri Vibes",
        creator = "@sangam.reels",
        platform = PlatformStyle.INSTAGRAM,
        videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
        likes = 720
    ),
    SangamVideoPost(
        id = "fb_3",
        title = "Facebook Video • Sangam Community Live",
        creator = "@sangam_community",
        platform = PlatformStyle.FACEBOOK,
        videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
        likes = 215
    ),
    SangamVideoPost(
        id = "yt_4",
        title = "YouTube Shorts • Nature & Music HD",
        creator = "@budhram_vlogs_yt",
        platform = PlatformStyle.YOUTUBE,
        videoUri = "https://www.youtube.com/embed/LXb3EKWsInQ?autoplay=1&playsinline=1&rel=0",
        likes = 510
    ),
    SangamVideoPost(
        id = "fb_5",
        title = "Facebook Watch • Desi Beats & Status",
        creator = "@sangam_parivar_fb",
        platform = PlatformStyle.FACEBOOK,
        videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
        likes = 430
    )
)

private fun buildSmartPlayerHtml(url: String, isMuted: Boolean): String {
    val cleanUrl = url.trim()
    val isDirectVideo = cleanUrl.endsWith(".mp4", ignoreCase = true) || cleanUrl.endsWith(".m3u8", ignoreCase = true)
    val mutedAttr = if (isMuted) "muted" else ""
    return if (isDirectVideo) {
        """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=3.0, user-scalable=yes">
        <style>
          html, body { margin:0; padding:0; width:100%; height:100%; background:#000; display:flex; align-items:center; justify-content:center; overflow:hidden; }
          video { width:100%; height:100%; object-fit:contain; background:#000; }
        </style>
        </head>
        <body>
          <video src="$cleanUrl" autoplay loop playsinline controls $mutedAttr></video>
        </body>
        </html>
        """.trimIndent()
    } else {
        val embedUrl = when {
            cleanUrl.contains("youtube.com/watch?v=") -> {
                val vid = cleanUrl.substringAfter("v=").substringBefore("&")
                "https://www.youtube.com/embed/$vid?autoplay=1&playsinline=1&rel=0"
            }
            cleanUrl.contains("youtu.be/") -> {
                val vid = cleanUrl.substringAfter("youtu.be/").substringBefore("?")
                "https://www.youtube.com/embed/$vid?autoplay=1&playsinline=1&rel=0"
            }
            cleanUrl.contains("youtube.com/shorts/") -> {
                val vid = cleanUrl.substringAfter("shorts/").substringBefore("?")
                "https://www.youtube.com/embed/$vid?autoplay=1&playsinline=1&rel=0"
            }
            else -> cleanUrl
        }
        """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=3.0, user-scalable=yes">
        <style>
          html, body { margin:0; padding:0; width:100%; height:100%; background:#000; overflow:hidden; }
          iframe { width:100%; height:100%; border:0; }
        </style>
        </head>
        <body>
          <iframe src="$embedUrl" allow="autoplay; encrypted-media; fullscreen; picture-in-picture" allowfullscreen></iframe>
        </body>
        </html>
        """.trimIndent()
    }
}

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
            color = Color.Black.copy(alpha = 0.58f),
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

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PlatformVideoCard(
    post: SangamVideoPost,
    height: Dp,
    isPlayingNow: Boolean,
    onPlayClick: () -> Unit
) {
    val context = LocalContext.current
    var liked by remember { mutableStateOf(false) }
    var connected by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var quality by remember { mutableStateOf("Auto") }
    var showComments by remember { mutableStateOf(false) }
    var commentDraft by remember { mutableStateOf("") }
    val comments = remember { mutableStateListOf("Mast video hai bhai!", "Teeno platform ek saath chal rahe hain!") }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        if (isPlayingNow) {
            key(post.id, post.videoUri, isMuted) {
                val htmlContent = remember(post.videoUri, isMuted) {
                    buildSmartPlayerHtml(post.videoUri, isMuted)
                }
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            setBackgroundColor(android.graphics.Color.BLACK)
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            webViewClient = WebViewClient()
                            webChromeClient = WebChromeClient()
                            loadDataWithBaseURL("https://sangamreels.app", htmlContent, "text/html", "UTF-8", null)
                        }
                    },
                    onRelease = { webView ->
                        try {
                            webView.loadUrl("about:blank")
                            webView.stopLoading()
                            webView.destroy()
                        } catch (_: Exception) {
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 48.dp, bottom = 105.dp)
                )
            }
        } else {
            Surface(
                color = post.platform.badgeColor,
                shape = CircleShape,
                modifier = Modifier.size(64.dp).clickable { onPlayClick() }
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
                color = Color.Black.copy(alpha = 0.7f),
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

        // Right-Side Instagram-Style Action Buttons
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

        // Bottom-Left Creator & Title Overlay (Non-blocking for swipe)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                    )
                )
                .padding(start = 14.dp, end = 74.dp, bottom = 18.dp, top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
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
                text = "♫ Swipe Up / Down for Next Video",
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
