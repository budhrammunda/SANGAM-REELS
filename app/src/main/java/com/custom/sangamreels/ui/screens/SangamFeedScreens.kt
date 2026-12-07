package com.custom.sangamreels.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.Settings
import android.speech.RecognizerIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

private val FeedDark = darkColorScheme(primary = Color(0xFF6366F1), secondary = Color(0xFFF59E0B), background = Color(0xFF0D0F17), surface = Color(0xFF171A26), onPrimary = Color.White, onSecondary = Color.Black, onBackground = Color.White, onSurface = Color.White)
private val FeedLight = lightColorScheme(primary = Color(0xFF6366F1), secondary = Color(0xFFF59E0B), background = Color(0xFFF8FAFC), surface = Color.White)

private fun isNetConnected(context: Context): Boolean {
    return try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val cap = cm.getNetworkCapabilities(net) ?: return false
        cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (_: Exception) { false }
}

private fun launchSafe(context: Context, intent: Intent) {
    try {
        if (context is Activity) context.startActivity(intent)
        else { intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); context.startActivity(intent) }
    } catch (_: Exception) {}
}

@Composable
private fun SettingSwitchRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingActionRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        }
        Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
    }
}

@Composable
private fun FriendsAndCommunityStatusHub(
    videos: List<SangamVideoPost>,
    activeVideoId: String,
    onSelectActiveVideo: (String) -> Unit
) {
    val friendStatuses = remember {
        listOf(
            SangamVideoPost("st_f1", "Friend Video Status • Korba Meet", "Friend: Aman Korba", PlatformStyle.FACEBOOK, SampleVideos[2].videoUri, 84),
            SangamVideoPost("st_f2", "Follower Reel Status • Nagpuri Beat", "Follower: Riya Vibes", PlatformStyle.INSTAGRAM, SampleVideos[1].videoUri, 156),
            SangamVideoPost("st_f3", "Subscriber Video Status • Live Studio", "Subscriber: Sangam Studio YT", PlatformStyle.YOUTUBE, SampleVideos[0].videoUri, 210)
        )
    }
    var statusNote by remember { mutableStateOf("") }
    val statusList = remember { mutableStateListOf("Aaj ka Status: Sangam Reels live chal raha hai!") }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Friends, Followers & Subscribers Status", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Apna Status Update Likhein", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = statusNote,
                        onValueChange = { statusNote = it },
                        placeholder = { Text("Status / comment likhein...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = {
                        if (statusNote.isNotBlank()) {
                            statusList.add(0, statusNote.trim())
                            statusNote = ""
                        }
                    }) { Text("Post") }
                }
                statusList.take(3).forEach { line ->
                    Text("• $line", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        (friendStatuses + videos).forEach { post ->
            PlatformVideoCard(
                post = post,
                height = 240.dp,
                isPlayingNow = activeVideoId == post.id,
                onPlayClick = { onSelectActiveVideo(post.id) }
            )
        }
    }
}

@Composable
fun SangamMainScreenContent(
    darkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedPlatformFilter: PlatformStyle?,
    onSelectPlatformFilter: (PlatformStyle?) -> Unit,
    videos: List<SangamVideoPost>,
    allVideosCount: Int,
    onAddSampleClip: (PlatformStyle) -> Unit,
    activeVideoId: String,
    onSelectActiveVideo: (String) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var profileData by remember { mutableStateOf(SangamUserProfileData()) }
    var showProfileEditor by remember { mutableStateOf(false) }
    var showChatHub by remember { mutableStateOf(false) }
    var autoPlay by remember { mutableStateOf(true) }
    var bgPlay by remember { mutableStateOf(true) }
    var pipMode by remember { mutableStateOf(true) }
    var keepVideoDuringCall by remember { mutableStateOf(true) }
    var keepAudioRunning by remember { mutableStateOf(true) }
    val netOn = isNetConnected(context)

    MaterialTheme(colorScheme = if (darkMode) FeedDark else FeedLight) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (selectedTab == 0 || selectedTab == 1) {
                    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(12.dp, 8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = { Text("Search name, channel, YT / IG / FB...") },
                            leadingIcon = { Icon(Icons.Default.Search, null) },
                            trailingIcon = {
                                IconButton(onClick = {
                                    val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                                    }
                                    launchSafe(context, i)
                                }) { Icon(Icons.Default.Mic, null, tint = MaterialTheme.colorScheme.secondary) }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = selectedPlatformFilter == null, onClick = { onSelectPlatformFilter(null) }, label = { Text("All") })
                            PlatformStyle.entries.forEach { p ->
                                FilterChip(selected = selectedPlatformFilter == p, onClick = { onSelectPlatformFilter(if (selectedPlatformFilter == p) null else p) }, label = { Text(p.label) })
                            }
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(selected = selectedTab == 0, onClick = { onSelectTab(0) }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") })
                    NavigationBarItem(selected = selectedTab == 1, onClick = { onSelectTab(1) }, icon = { Icon(Icons.Default.Movie, null) }, label = { Text("Reels") })
                    NavigationBarItem(selected = selectedTab == 2, onClick = { onSelectTab(2) }, icon = { Icon(Icons.Default.Add, null) }, label = { Text("Create") })
                    NavigationBarItem(selected = selectedTab == 3, onClick = { onSelectTab(3) }, icon = { Icon(Icons.Default.PlayCircle, null) }, label = { Text("Status") })
                    NavigationBarItem(selected = selectedTab == 4, onClick = { showProfileEditor = false; showChatHub = false; onSelectTab(4) }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") })
                }
            }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad)) {
                when (selectedTab) {
                    0 -> VideoListFeed(videos, activeVideoId, onSelectActiveVideo)
                    1 -> VideoListFeed(videos.filter { it.platform == PlatformStyle.INSTAGRAM }.ifEmpty { videos.reversed() }, activeVideoId, onSelectActiveVideo)
                    2 -> SangamCreateStudioView(
                        context = context,
                        allVideosCount = allVideosCount,
                        selectedPlatformFilter = selectedPlatformFilter,
                        onSelectPlatformFilter = onSelectPlatformFilter,
                        onPublishPost = { post, goToReels ->
                            onAddSampleClip(post.platform)
                            if (goToReels) onSelectTab(1) else onSelectTab(0)
                        }
                    )
                    3 -> FriendsAndCommunityStatusHub(videos, activeVideoId, onSelectActiveVideo)
                    else -> {
                        when {
                            showProfileEditor -> SangamProfileEditorSheet(
                                initialData = profileData,
                                onSaveProfile = { profileData = it },
                                onClose = { showProfileEditor = false }
                            )
                            showChatHub -> SangamChatAndCallsHub(
                                context = context,
                                keepVideoOnCall = keepVideoDuringCall,
                                onBack = { showChatHub = false }
                            )
                            else -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("${profileData.displayName} (${profileData.secondName})", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                                Text("${profileData.channelName} • ${profileData.category} • ${profileData.belongsTo} (${profileData.location})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(onClick = { showProfileEditor = true }, modifier = Modifier.weight(1f)) { Text("Edit Profile / ID") }
                                    Button(onClick = { showChatHub = true }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary), modifier = Modifier.weight(1f)) { Text("Chat & Calls") }
                                }

                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(14.dp)) {
                                        Text("Net, Call & Device Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        SettingActionRow("Net Status: ${if (netOn) "ON" else "OFF"}", "Open Internet / Data Settings") { launchSafe(context, Intent(Settings.ACTION_WIRELESS_SETTINGS)) }
                                        SettingActionRow("Phone Call Dialer", "Open phone dialer") { launchSafe(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))) }
                                        SettingActionRow("Device Permissions", "Camera, Mic & App permissions") { launchSafe(context, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) }
                                    }
                                }

                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(14.dp)) {
                                        Text("Platform Customizer & Playback", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        SettingSwitchRow("YouTube Mode (${if (profileData.ytEnabled) "ON" else "OFF"})", "Customize YouTube feed & buttons", profileData.ytEnabled) { profileData = profileData.copy(ytEnabled = it) }
                                        SettingSwitchRow("Instagram Mode (${if (profileData.igEnabled) "ON" else "OFF"})", "Customize Instagram reels & buttons", profileData.igEnabled) { profileData = profileData.copy(igEnabled = it) }
                                        SettingSwitchRow("Facebook Mode (${if (profileData.fbEnabled) "ON" else "OFF"})", "Customize Facebook feed & buttons", profileData.fbEnabled) { profileData = profileData.copy(fbEnabled = it) }
                                        SettingSwitchRow("Watch Video While on Call", "Keep video active during call", keepVideoDuringCall) { keepVideoDuringCall = it }
                                        SettingSwitchRow("Keep Video Audio Playing", "Keep sound running on call/chat", keepAudioRunning) { keepAudioRunning = it }
                                        SettingSwitchRow("Auto-Play / BG / PiP", "Auto: $autoPlay • BG: $bgPlay • PiP: $pipMode", autoPlay) { autoPlay = it; bgPlay = it; pipMode = it }
                                        SettingSwitchRow("Dark Mode", "Slate theme toggle", darkMode) { onToggleDarkMode() }
                                        Spacer(Modifier.height(6.dp))
                                        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Log out") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
