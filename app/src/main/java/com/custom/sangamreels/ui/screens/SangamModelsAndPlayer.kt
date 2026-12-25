package com.custom.sangamreels.ui.screens

import android.annotation.SuppressLint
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.custom.sangamreels.model.PlatformStyle
import java.net.URLEncoder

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
        videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
        likes = 340
    ),
    SangamVideoPost(
        id = "ig_2",
        title = "Instagram Reel • Sangam Nagpuri Vibes",
        creator = "@sangam.reels",
        platform = PlatformStyle.INSTAGRAM,
        videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
        likes = 720
    ),
    SangamVideoPost(
        id = "fb_3",
        title = "Facebook Video • Sangam Community Live",
        creator = "@sangam_community",
        platform = PlatformStyle.FACEBOOK,
        videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
        likes = 215
    ),
    SangamVideoPost(
        id = "yt_4",
        title = "YouTube Shorts • Nature & Music HD",
        creator = "@budhram_vlogs_yt",
        platform = PlatformStyle.YOUTUBE,
        videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
        likes = 510
    ),
    SangamVideoPost(
        id = "fb_5",
        title = "Facebook Watch • Desi Beats & Status",
        creator = "@sangam_parivar_fb",
        platform = PlatformStyle.FACEBOOK,
        videoUri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
        likes = 430
    )
)

private fun buildSmartPlayerHtml(url: String, isMuted: Boolean): String {
    val cleanUrl = url.trim()
    val isDirectVideo = cleanUrl.endsWith(".mp4", ignoreCase = true) ||
        cleanUrl.endsWith(".m3u8", ignoreCase = true)
    val mutedAttr = if (isMuted) "muted" else ""
    val muteParam = if (isMuted) "1" else "0"

    return when {
        isDirectVideo -> {
            """
            <!DOCTYPE html>
            <html>
            <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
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
        }

        cleanUrl.contains("youtube.com") || cleanUrl.contains("youtu.be") -> {
            val vid = when {
                cleanUrl.contains("watch?v=") -> cleanUrl.substringAfter("v=").substringBefore("&")
                cleanUrl.contains("youtu.be/") -> cleanUrl.substringAfter("youtu.be/").substringBefore("?")
                cleanUrl.contains("/shorts/") -> cleanUrl.substringAfter("/shorts/").substringBefore("?")
                cleanUrl.contains("/embed/") -> cleanUrl.substringAfter("/embed/").substringBefore("?")
                else -> ""
            }
            val embedUrl = "https://www.youtube.com/embed/$vid?autoplay=1&mute=$muteParam"
            """
            <!DOCTYPE html>
            <html>
            <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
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

        cleanUrl.contains("instagram.com") -> {
            val baseInstaUrl = cleanUrl.substringBefore("?").removeSuffix("/")
            val embedInstaUrl = if (baseInstaUrl.endsWith("/embed")) baseInstaUrl else "$baseInstaUrl/embed"
            """
            <!DOCTYPE html>
            <html>
            <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
            <style>
              html, body { margin:0; padding:0; width:100%; height:100%; background:#000; display:flex; align-items:center; justify-content:center; overflow:hidden; }
              iframe { width:100%; height:100%; border:0; background:#000; }
            </style>
            </head>
            <body>
              <iframe src="$embedInstaUrl" scrolling="no" allowtransparency="true" allow="autoplay; encrypted-media; fullscreen" allowfullscreen></iframe>
            </body>
            </html>
            """.trimIndent()
        }

        cleanUrl.contains("facebook.com") || cleanUrl.contains("fb.watch") -> {
            val encodedFbUrl = URLEncoder.encode(cleanUrl, "UTF-8")
            val embedFbUrl = "https://www.facebook.com/plugins/video.php?href=$encodedFbUrl&show_text=false"
            """
            <!DOCTYPE html>
            <html>
            <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
            <style>
              html, body { margin:0; padding:0; width:100%; height:100%; background:#000; display:flex; align-items:center; justify-content:center; overflow:hidden; }
              iframe { width:100%; height:100%; border:0; background:#000; }
            </style>
            </head>
            <body>
              <iframe src="$embedFbUrl" scrolling="no" allow="autoplay; clipboard-write; encrypted-media; picture-in-picture; web-share" allowfullscreen></iframe>
            </body>
            </html>
            """.trimIndent()
        }

        else -> {
            """
            <!DOCTYPE html>
            <html>
            <head><meta name="viewport" content="width=device-width, initial-scale=1.0"></head>
            <body style="margin:0;padding:0;background:#000;">
              <iframe src="$cleanUrl" style="width:100%;height:100vh;border:0;" allowfullscreen></iframe>
            </body>
            </html>
            """.trimIndent()
        }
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
    var liked by remember(post.id) { mutableStateOf(false) }
    var connected by remember(post.id) { mutableStateOf(false) }
    var saved by remember(post.id) { mutableStateOf(false) }
    var isMuted by remember(post.id) { mutableStateOf(false) }
    var showComments by remember { mutableStateOf(false) }
    var commentDraft by remember { mutableStateOf("") }
    val comments = remember(post.id) {
        mutableStateListOf(
            "Mast video hai bhai!",
            "Teeno platform ek saath chal rahe hain!"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(Color.Black)
    ) {
        if (isPlayingNow) {
            key(post.id, post.videoUri, isMuted) {
                val htmlContent = remember(post.videoUri, isMuted) {
                    buildSmartPlayerHtml(post.videoUri, isMuted)
                }

                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        WebView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

                            webChromeClient = WebChromeClient()
                            webViewClient = WebViewClient()
                            setBackgroundColor(android.graphics.Color.BLACK)

                            loadDataWithBaseURL(
                                "https://www.youtube.com",
                                htmlContent,
                                "text/html",
                                "UTF-8",
                                null
                            )
                        }
                    },
                    update = { webView ->
                        webView.loadDataWithBaseURL(
                            "https://www.youtube.com",
                            htmlContent,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    },
                    onRelease = { webView ->
                        webView.stopLoading()
                        webView.loadUrl("about:blank")
                        webView.destroy()
                    }
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF171A26))
                    .clickable { onPlayClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircle,
                    contentDescription = "Play video",
                    tint = Color.White,
                    modifier = Modifier.size(72.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
                .padding(14.dp)
                .padding(end = 62.dp)
        ) {
            Text(
                text = post.platform.label,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = post.title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = post.creator,
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = { connected = !connected },
                colors = ButtonDefaults.buttonColors(
                    containerColor = post.platform.badgeColor
                )
            ) {
                Text(
                    if (connected) post.platform.actionDone
                    else post.platform.actionIdle
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SideReelActionButton(
                icon = if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                label = if (liked) "Liked" else "${post.likes}",
                tint = if (liked) Color.Red else Color.White
            ) {
                liked = !liked
            }

            SideReelActionButton(
                icon = Icons.Default.Comment,
                label = "${comments.size}"
            ) {
                showComments = true
            }

            SideReelActionButton(
                icon = if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                label = if (saved) "Saved" else "Save"
            ) {
                saved = !saved
            }

            SideReelActionButton(
                icon = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                label = if (isMuted) "Muted" else "Sound"
            ) {
                isMuted = !isMuted
            }

            SideReelActionButton(
                icon = Icons.Default.PlayArrow,
                label = "Play"
            ) {
                onPlayClick()
            }
        }
    }

    if (showComments) {
        AlertDialog(
            onDismissRequest = { showComments = false },
            title = { Text("Comments") },
            text = {
                Column {
                    comments.forEach { comment ->
                        Text(
                            text = "• $comment",
                            modifier = Modifier.padding(vertical = 5.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = commentDraft,
                        onValueChange = { commentDraft = it },
                        label = { Text("Write a comment") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (commentDraft.isNotBlank()) {
                            comments.add(commentDraft.trim())
                            commentDraft = ""
                        }
                    }
                ) {
                    Text("Send")
                }
            },
            dismissButton = {
                TextButton(onClick = { showComments = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun VideoListFeed(
    videos: List<SangamVideoPost>,
    modifier: Modifier = Modifier
) {
    if (videos.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Abhi koi video available nahi hai",
                color = Color.White
            )
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { videos.size })
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp

    VerticalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize(),
        key = { index -> videos[index].id }
    ) { page ->
        PlatformVideoCard(
            post = videos[page],
            height = screenHeight,
            isPlayingNow = pagerState.currentPage == page,
            onPlayClick = { }
        )
    }
}
