package com.custom.sangamreels.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun LoginGateScreen(
    onLoginSuccess: (String, String, String) -> Unit
) {
    SangamLoginView(onLoginSuccess = onLoginSuccess)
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

    val filteredVideos = remember(searchQuery, selectedPlatformFilter, videoList.size) {
        videoList.filter { post ->
            val okPlatform = selectedPlatformFilter == null || post.platform == selectedPlatformFilter
            val okQuery = searchQuery.isBlank() ||
                post.title.contains(searchQuery, ignoreCase = true) ||
                post.creator.contains(searchQuery, ignoreCase = true) ||
                post.platform.label.contains(searchQuery, ignoreCase = true)
            okPlatform && okQuery
        }
    }

    SangamMainScreenContent(
        darkMode = darkMode,
        onToggleDarkMode = { darkMode = !darkMode },
        selectedTab = selectedTab,
        onSelectTab = { selectedTab = it },
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        selectedPlatformFilter = selectedPlatformFilter,
        onSelectPlatformFilter = { selectedPlatformFilter = it },
        videos = filteredVideos,
        allVideosCount = videoList.size,
        onAddSampleClip = { chosen ->
            val id = "clip_${chosen.name}_${videoList.size + 1}"
            videoList.add(0, SangamVideoPost(id, "${chosen.label} Clip #${videoList.size + 1}", "You • ${chosen.label}", chosen, "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4", 1))
            activeVideoId = id
            selectedTab = 0
        },
        activeVideoId = activeVideoId,
        onSelectActiveVideo = { activeVideoId = it },
        onLogout = onLogout
    )
}
