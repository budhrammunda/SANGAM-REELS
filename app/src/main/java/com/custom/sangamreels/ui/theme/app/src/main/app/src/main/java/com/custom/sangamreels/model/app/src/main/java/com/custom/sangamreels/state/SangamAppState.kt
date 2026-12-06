package com.custom.sangamreels.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.custom.sangamreels.model.AppSettingsState
import com.custom.sangamreels.model.ChatMessage
import com.custom.sangamreels.model.CustomChannel
import com.custom.sangamreels.model.FeedItem
import com.custom.sangamreels.model.FriendConnection
import com.custom.sangamreels.model.PlatformStyle
import com.custom.sangamreels.model.StatusStory
import com.custom.sangamreels.model.UserProfile
import com.custom.sangamreels.model.VideoQuality

class SangamAppState {
    var userProfile by mutableStateOf(
        UserProfile(
            displayName = "Sangam Creator",
            loginMethod = "",
            dateOfBirth = "",
            passwordSet = false
        )
    )
        private set

    var isAuthenticated by mutableStateOf(false)
        private set

    var settings by mutableStateOf(AppSettingsState())
        private set

    var selectedQuality by mutableStateOf(VideoQuality.AUTO)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var activeCameraFacingFront by mutableStateOf(true)
        private set

    var channels by mutableStateOf(
        listOf(
            CustomChannel(
                id = "ch_yt_1",
                name = "Sangam Official",
                handle = "@sangamofficial",
                style = PlatformStyle.YOUTUBE,
                subscribersOrFollowers = 1240
            ),
            CustomChannel(
                id = "ch_ig_1",
                name = "Sangam Reels Hub",
                handle = "@sangamreelshub",
                style = PlatformStyle.INSTAGRAM,
                subscribersOrFollowers = 3890
            ),
            CustomChannel(
                id = "ch_fb_1",
                name = "Sangam Community",
                handle = "@sangamcommunity",
                style = PlatformStyle.FACEBOOK,
                subscribersOrFollowers = 2150
            )
        )
    )
        private set

    var activeChannelId by mutableStateOf("ch_yt_1")
        private set

    var feedItems by mutableStateOf(
        listOf(
            FeedItem(
                id = "f1",
                title = "4K Mountain Horizon & Music Showcase",
                creatorName = "Sangam Official",
                platformStyle = PlatformStyle.YOUTUBE,
                mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                isVerticalReel = false,
                likes = 420,
                comments = listOf("Super 4K clarity!", "Loved the soundtrack.")
            ),
            FeedItem(
                id = "r1",
                title = "Night Street Lights Reel",
                creatorName = "Sangam Reels Hub",
                platformStyle = PlatformStyle.INSTAGRAM,
                mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                isVerticalReel = true,
                likes = 980,
                comments = listOf("Smooth transition!", "Fire reel 🔥")
            ),
            FeedItem(
                id = "f2",
                title = "Community Gathering Highlights",
                creatorName = "Sangam Community",
                platformStyle = PlatformStyle.FACEBOOK,
                mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                isVerticalReel = false,
                likes = 310,
                comments = listOf("Great moments together.")
            )
        )
    )
        private set

    var statusStories by mutableStateOf(
        listOf(
            StatusStory(
                id = "s1",
                authorName = "Aarav Verma",
                relationTag = "Friend",
                mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4",
                musicTitle = "Evening Breeze Acoustic",
                likes = 64,
                comments = listOf("Nice vibe!")
            ),
            StatusStory(
                id = "s2",
                authorName = "Meera Nair",
                relationTag = "Follower",
                mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
                musicTitle = "Golden Hour Beat",
                likes = 112,
                comments = listOf("Awesome status!")
            )
        )
    )
        private set

    var friends by mutableStateOf(
        listOf(
            FriendConnection("fr1", "Aarav Verma", PlatformStyle.INSTAGRAM, isAccepted = true),
            FriendConnection("fr2", "Meera Nair", PlatformStyle.YOUTUBE, isAccepted = true),
            FriendConnection("fr3", "Rohan Das", PlatformStyle.FACEBOOK, isAccepted = false)
        )
    )
        private set

    var chatMessages by mutableStateOf(
        listOf(
            ChatMessage("m1", "Aarav Verma", "Hey! Ready for tonight's live session?", "9:15 PM", isOutgoing = false),
            ChatMessage("m2", "You", "Yes, let's do an audio or video call in a bit!", "9:16 PM", isOutgoing = true)
        )
    )
        private set

    fun completeLogin(
        displayName: String,
        loginMethod: String,
        dateOfBirth: String,
        password: String
    ): Boolean {
        if (loginMethod.isBlank() || dateOfBirth.isBlank() || password.length < 6) {
            return false
        }
        userProfile = userProfile.copy(
            displayName = displayName.ifBlank { "Sangam Creator" },
            loginMethod = loginMethod.trim(),
            dateOfBirth = dateOfBirth.trim(),
            passwordSet = true
        )
        isAuthenticated = true
        return true
    }

    fun updateProfilePhotos(profilePhotoUrl: String? = null, coverPhotoUrl: String? = null) {
        userProfile = userProfile.copy(
            profilePhotoUrl = profilePhotoUrl ?: userProfile.profilePhotoUrl,
            coverPhotoUrl = coverPhotoUrl ?: userProfile.coverPhotoUrl
        )
    }

    fun createChannel(name: String, style: PlatformStyle) {
        if (name.isBlank()) return
        val cleanHandle = "@" + name.lowercase().replace(Regex("[^a-z0-9]"), "")
        val newChannel = CustomChannel(
            id = "ch_${System.currentTimeMillis()}",
            name = name.trim(),
            handle = cleanHandle,
            style = style
        )
        channels = channels + newChannel
        activeChannelId = newChannel.id
    }

    fun switchChannel(channelId: String) {
        if (channels.any { it.id == channelId }) {
            activeChannelId = channelId
        }
    }

    fun updateChannelPhotos(channelId: String, avatarUrl: String? = null, coverUrl: String? = null) {
        channels = channels.map { ch ->
            if (ch.id == channelId) {
                ch.copy(
                    avatarUrl = avatarUrl ?: ch.avatarUrl,
                    coverUrl = coverUrl ?: ch.coverUrl
                )
            } else {
                ch
            }
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun switchCameraFacing() {
        activeCameraFacingFront = !activeCameraFacingFront
    }

    fun setVideoQuality(quality: VideoQuality) {
        selectedQuality = quality
    }

    fun toggleLikeFeed(itemId: String) {
        feedItems = feedItems.map { item ->
            if (item.id == itemId) item.copy(likes = item.likes + 1) else item
        }
    }

    fun addFeedComment(itemId: String, comment: String) {
        if (comment.isBlank()) return
        feedItems = feedItems.map { item ->
            if (item.id == itemId) item.copy(comments = item.comments + comment.trim()) else item
        }
    }

    fun toggleSaveFeed(itemId: String) {
        feedItems = feedItems.map { item ->
            if (item.id == itemId) item.copy(isSaved = !item.isSaved) else item
        }
    }

    fun addFeedItem(
        title: String,
        mediaUrl: String,
        style: PlatformStyle,
        isVerticalReel: Boolean,
        isPhoto: Boolean
    ) {
        val activeChannel = channels.find { it.id == activeChannelId }
        val creator = activeChannel?.name ?: userProfile.displayName
        val newItem = FeedItem(
            id = "feed_${System.currentTimeMillis()}",
            title = title.ifBlank { "New Sangam Upload" },
            creatorName = creator,
            platformStyle = style,
            mediaUrl = mediaUrl,
            isVerticalReel = isVerticalReel,
            isPhoto = isPhoto
        )
        feedItems = listOf(newItem) + feedItems
    }

    fun addStatusStory(mediaUrl: String, musicTitle: String, relationTag: String = "My Upload") {
        val story = StatusStory(
            id = "status_${System.currentTimeMillis()}",
            authorName = userProfile.displayName,
            relationTag = relationTag,
            mediaUrl = mediaUrl,
            musicTitle = musicTitle.ifBlank { "Original Audio" }
        )
        statusStories = listOf(story) + statusStories
    }

    fun likeStatus(storyId: String) {
        statusStories = statusStories.map { s ->
            if (s.id == storyId) s.copy(likes = s.likes + 1) else s
        }
    }

    fun commentStatus(storyId: String, comment: String) {
        if (comment.isBlank()) return
        statusStories = statusStories.map { s ->
            if (s.id == storyId) s.copy(comments = s.comments + comment.trim()) else s
        }
    }

    fun sendFriendRequest(name: String, style: PlatformStyle) {
        if (name.isBlank()) return
        friends = friends + FriendConnection(
            id = "fr_${System.currentTimeMillis()}",
            name = name.trim(),
            platformStyle = style,
            isAccepted = false
        )
    }

    fun acceptFriendRequest(friendId: String) {
        friends = friends.map { fr ->
            if (fr.id == friendId) fr.copy(isAccepted = true) else fr
        }
    }

    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        chatMessages = chatMessages + ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            senderName = "You",
            text = text.trim(),
            timestamp = "Now",
            isOutgoing = true
        )
    }

    fun updateSettings(
        darkMode: Boolean = settings.darkMode,
        autoPlay: Boolean = settings.autoPlay,
        autoScroll: Boolean = settings.autoScroll,
        backgroundPlay: Boolean = settings.backgroundPlay,
        pipMode: Boolean = settings.pipMode
    ) {
        settings = settings.copy(
            darkMode = darkMode,
            autoPlay = autoPlay,
            autoScroll = autoScroll,
            backgroundPlay = backgroundPlay,
            pipMode = pipMode
        )
    }
}
