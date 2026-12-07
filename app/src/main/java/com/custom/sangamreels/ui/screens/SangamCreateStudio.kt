package com.custom.sangamreels.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.provider.MediaStore
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private fun openStudioIntent(context: Context, intent: Intent) {
    try {
        if (context is Activity) context.startActivity(intent)
        else {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    } catch (_: Exception) {
    }
}

@Composable
fun SangamCreateStudioView(
    context: Context,
    allVideosCount: Int,
    selectedPlatformFilter: PlatformStyle?,
    onSelectPlatformFilter: (PlatformStyle?) -> Unit,
    onPublishPost: (SangamVideoPost, Boolean) -> Unit
) {
    var createType by remember { mutableStateOf("Video Create") }
    var videoTitle by remember { mutableStateOf("") }
    var videoDescription by remember { mutableStateOf("") }
    var selectedSong by remember { mutableStateOf("Nagpuri Mandar Beat") }
    var selectedFilter by remember { mutableStateOf("Beauty Glow") }
    var cropMode by remember { mutableStateOf("9:16 Reels") }
    var durationMode by remember { mutableStateOf("30 Sec Short") }
    var trimRange by remember { mutableStateOf("00:00 - 00:30") }
    var helperMsg by remember { mutableStateOf("Naam, Description, Gaana aur Platform chun kar post karein.") }

    val activePlatform = selectedPlatformFilter ?: PlatformStyle.INSTAGRAM
    val platformFeel = when (activePlatform) {
        PlatformStyle.YOUTUBE -> "YouTube Shorts & Studio Feel"
        PlatformStyle.INSTAGRAM -> "Instagram Story & Reel Feel"
        PlatformStyle.FACEBOOK -> "Facebook Story & Video Feel"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Create Studio ($allVideosCount)", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("$platformFeel • $helperMsg", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Video Create", "Story Create").forEach { mode ->
                FilterChip(
                    selected = createType == mode,
                    onClick = { createType = mode },
                    label = { Text(mode) }
                )
            }
        }

        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Video / Post Ka Naam & Description", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = videoTitle,
                    onValueChange = { videoTitle = it },
                    label = { Text("Video / Post Ka Naam (Title)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = videoDescription,
                    onValueChange = { videoDescription = it },
                    label = { Text("Description Likhein") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { openStudioIntent(context, Intent(MediaStore.ACTION_IMAGE_CAPTURE)) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) { Text("Camera") }
            OutlinedButton(
                onClick = { openStudioIntent(context, Intent(MediaStore.ACTION_VIDEO_CAPTURE)) }
            ) { Text("Video Camera") }
        }

        Text("Platform Style (YT / IG / FB):", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PlatformStyle.entries.forEach { p ->
                FilterChip(
                    selected = selectedPlatformFilter == p,
                    onClick = { onSelectPlatformFilter(if (selectedPlatformFilter == p) null else p) },
                    label = { Text(p.label) }
                )
            }
        }

        Text("Gaana / Music:", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Nagpuri Mandar Beat", "Hindi Vibe Track", "Sangam Song").forEach { song ->
                FilterChip(selected = selectedSong == song, onClick = { selectedSong = song }, label = { Text(song) })
            }
        }

        Text("Filter, Crop & Duration:", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Beauty Glow", "Warm HD", "Vivid").forEach { f ->
                FilterChip(selected = selectedFilter == f, onClick = { selectedFilter = f }, label = { Text(f) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("9:16 Reels", "16:9 Full", "1:1 Crop").forEach { c ->
                FilterChip(selected = cropMode == c, onClick = { cropMode = c }, label = { Text(c) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("30 Sec Short", "Full Video").forEach { d ->
                FilterChip(
                    selected = durationMode == d,
                    onClick = {
                        durationMode = d
                        trimRange = if (d == "30 Sec Short") "00:00 - 00:30" else "00:00 - Full"
                    },
                    label = { Text(d) }
                )
            }
        }
        OutlinedTextField(
            value = trimRange,
            onValueChange = { trimRange = it },
            label = { Text("Cut / Trim Range") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        fun buildPost(goToReels: Boolean): SangamVideoPost {
            val finalTitle = videoTitle.trim().ifBlank { "${activePlatform.label} $createType • $selectedSong" }
            val finalDesc = videoDescription.trim().ifBlank { "${activePlatform.label} Creator • $cropMode" }
            return SangamVideoPost(
                id = "studio_${activePlatform.name}_${allVideosCount + 1}",
                title = finalTitle,
                creator = "$finalDesc • $selectedSong",
                platform = activePlatform,
                videoUri = "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                likes = 1,
                isReel = goToReels,
                filterTag = selectedFilter,
                durationMode = durationMode
            )
        }

        Button(
            onClick = {
                onPublishPost(buildPost(false), false)
                helperMsg = "Home Video mein post ho gaya."
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Post to Home Video ($selectedFilter)")
        }

        Button(
            onClick = {
                onPublishPost(buildPost(true), true)
                helperMsg = "Reels Video mein post ho gaya."
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Post to Reels Video ($durationMode)")
        }
    }
}
