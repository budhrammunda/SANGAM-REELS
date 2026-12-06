package com.custom.sangamreels.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale

private val FeedDark = darkColorScheme(primary = Color(0xFF6366F1), secondary = Color(0xFFF59E0B), background = Color(0xFF0D0F17), surface = Color(0xFF171A26), onPrimary = Color.White, onSecondary = Color.Black, onBackground = Color.White, onSurface = Color.White)
private val FeedLight = lightColorScheme(primary = Color(0xFF6366F1), secondary = Color(0xFFF59E0B), background = Color(0xFFF8FAFC), surface = Color.White)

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
    MaterialTheme(colorScheme = if (darkMode) FeedDark else FeedLight) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (selectedTab == 0 || selectedTab == 1) {
                    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(12.dp, 8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = { Text("Search YouTube / Instagram / Facebook...") },
                            leadingIcon = { Icon(Icons.Default.Search, null) },
                            trailingIcon = {
                                IconButton(onClick = {
                                    try {
                                        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                                        }
                                        if (context is Activity) context.startActivity(i) else { i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); context.startActivity(i) }
                                    } catch (_: Exception) {}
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
                    NavigationBarItem(selected = selectedTab == 4, onClick = { onSelectTab(4) }, icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profile") })
                }
            }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad)) {
                when (selectedTab) {
                    0 -> VideoListFeed(videos, activeVideoId, onSelectActiveVideo)
                    1 -> VideoListFeed(videos.filter { it.platform == PlatformStyle.INSTAGRAM }.ifEmpty { videos.reversed() }, activeVideoId, onSelectActiveVideo)
                    2 -> Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text("Select Platform & Add Clip ($allVideosCount)", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlatformStyle.entries.forEach { p -> FilterChip(selected = selectedPlatformFilter == p, onClick = { onSelectPlatformFilter(p) }, label = { Text(p.label) }) }
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = { onAddSampleClip(selectedPlatformFilter ?: PlatformStyle.YOUTUBE) }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth()) {
                            Text("Publish ${selectedPlatformFilter?.label ?: "YouTube"} Clip")
                        }
                    }
                    3 -> VideoListFeed(videos, activeVideoId, onSelectActiveVideo)
                    else -> Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text("Profile & Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = onToggleDarkMode, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                            Text(if (darkMode) "Switch to Light Mode" else "Switch to Dark Mode")
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(onClick = onLogout) { Text("Logout (Login Again)") }
                    }
                }
            }
        }
    }
}
