package com.custom.sangamreels.model

enum class PlatformStyle(val label: String) {
    YOUTUBE("YouTube"),
    INSTAGRAM("Instagram"),
    FACEBOOK("Facebook")
}

enum class VideoQuality(val label: String) {
    AUTO("Auto"),
    Q_720P("720p"),
    Q_1080P("1080p"),
    Q_4K("4K")
}

data class UserProfile(
    val displayName: String = "Sangam Creator",
    val loginMethod: String = "",
    val dateOfBirth: String = "",
    val passwordSet: Boolean = false,
    val profilePhotoUrl: String = "",
    val coverPhotoUrl: String = ""
)

data class CustomChannel(
    val id: String,
    val name: String,
    val handle: String,
    val style: PlatformStyle,
    val avatarUrl: String = "",
    val coverUrl: String = "",
    val subscribersOrFollowers: Int = 0
)

data class FeedItem(
    val id: String,
    val title: String,
    val creatorName: String,
    val platformStyle: PlatformStyle,
    val mediaUrl: String,
    val isVerticalReel: Boolean = false,
    val isPhoto: Boolean = false,
    val likes: Int = 0,
    val comments: List<String> = emptyList(),
    val isSaved: Boolean = false
)

data class StatusStory(
    val id: String,
    val authorName: String,
    val relationTag: String,
    val mediaUrl: String,
    val musicTitle: String,
    val likes: Int = 0,
    val comments: List<String> = emptyList()
)

data class FriendConnection(
    val id: String,
    val name: String,
    val platformStyle: PlatformStyle,
    val isAccepted: Boolean
)

data class ChatMessage(
    val id: String,
    val senderName: String,
    val text: String,
    val timestamp: String,
    val isOutgoing: Boolean
)

data class AppSettingsState(
    val darkMode: Boolean = true,
    val autoPlay: Boolean = true,
    val autoScroll: Boolean = false,
    val backgroundPlay: Boolean = true,
    val pipMode: Boolean = true,
    val feedbackEmail: String = "6206054@gmail.com"
)
