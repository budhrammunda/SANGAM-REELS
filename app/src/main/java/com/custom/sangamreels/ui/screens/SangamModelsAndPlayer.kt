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
import java.net.URLEncoder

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
        videoUri = "https://youtube.com",
        likes = 340
    ),
    SangamVideoPost(
        id = "ig_2",
        title = "Instagram Reel • Sangam Nagpuri Vibes",
        creator = "@sangam.reels",
        platform = PlatformStyle.INSTAGRAM,
        videoUri = "https://instagram.com",
        likes = 720
    ),
    SangamVideoPost(
        id = "fb_3",
        title = "Facebook Video • Sangam Community Live",
        creator = "@sangam_community",
        platform = PlatformStyle.FACEBOOK,
        videoUri = "https://facebook.com",
        likes = 215
    ),
    SangamVideoPost(
        id = "yt_4",
        title = "YouTube Shorts • Nature & Music HD",
        creator = "@budhram_vlogs_yt",
        platform = PlatformStyle.YOUTUBE,
        videoUri = "https://youtube.com",
        likes = 510
    ),
    SangamVideoPost(
        id = "fb_5",
        title = "Facebook Watch • Desi Beats & Status",
        creator = "@sangam_parivar_fb",
        platform = PlatformStyle.FACEBOOK,
        videoUri = "https://facebook.com",
        likes = 430
    )
)

private fun buildSmartPlayerHtml(url: String, isMuted: Boolean): String {
    val cleanUrl = url.trim()
    val isDirectVideo = cleanUrl.endsWith(".mp4", ignoreCase = true) || cleanUrl.endsWith(".m3u8", ignoreCase = true)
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
                else -> cleanUrl
            }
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
              <iframe src="https://youtube.com" 
                allow="autoplay; encrypted-media; fullscreen; picture-in-picture" allowfullscreen></iframe>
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
              <iframe src="https://facebook.com" 
                scrolling="no" allow="autoplay; clipboard-write; encrypted-media; picture-in-picture; web-share" allowfullscreen></iframe>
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
