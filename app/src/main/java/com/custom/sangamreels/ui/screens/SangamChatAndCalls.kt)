package com.custom.sangamreels.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class SangamChatThread(
    val id: String,
    val userName: String,
    val platform: PlatformStyle,
    val lastMessage: String,
    val unreadCount: Int = 1,
    val isFriendRequest: Boolean = false
)

private fun openCallDialer(context: Context) {
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))
        if (context is Activity) context.startActivity(intent)
        else {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    } catch (_: Exception) {
    }
}

@Composable
fun SangamChatAndCallsHub(
    context: Context,
    keepVideoOnCall: Boolean,
    onBack: () -> Unit
) {
    val threads = remember {
        mutableStateListOf(
            SangamChatThread("c1", "Sangam Studio YT", PlatformStyle.YOUTUBE, "Naya 4K video live ho gaya hai!", 2, false),
            SangamChatThread("c2", "Riya Vibes", PlatformStyle.INSTAGRAM, "Reels par duet karein?", 1, true),
            SangamChatThread("c3", "Aman Korba", PlatformStyle.FACEBOOK, "Friend request bheja hai", 1, true)
        )
    }
    var selectedChat by remember { mutableStateOf<SangamChatThread?>(null) }
    var draftMsg by remember { mutableStateOf("") }
    var activeCallBanner by remember { mutableStateOf<String?>(null) }
    val sentMessages = remember { mutableStateListOf("Namaste! Sangam Chat chalu hai.") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Unified Chat, Alerts & Calls", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = onBack) { Text("Back") }
        }

        if (activeCallBanner != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(activeCallBanner!!, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        if (keepVideoOnCall) "Call ke dauraan Video & Awaaz chalu hai (Mini-Player Active)."
                        else "Call active hai.",
                        color = Color(0xFFF59E0B),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = { activeCallBanner = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                    ) { Text("End Call") }
                }
            }
        }

        threads.forEach { item ->
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("${item.userName} (${item.platform.label})", fontWeight = FontWeight.Bold)
                            Text(item.lastMessage, style = MaterialTheme.typography.bodySmall)
                        }
                        if (item.unreadCount > 0) {
                            Surface(color = item.platform.badgeColor, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    "${item.unreadCount} Alert",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { selectedChat = item },
                            colors = ButtonDefaults.buttonColors(containerColor = item.platform.badgeColor)
                        ) { Text("Chat") }

                        OutlinedButton(onClick = {
                            activeCallBanner = "Audio Call: ${item.userName} (${item.platform.label})"
                        }) { Text("Audio Call") }

                        OutlinedButton(onClick = {
                            activeCallBanner = "Video Call: ${item.userName} (${item.platform.label})"
                        }) { Text("Video Call") }
                    }

                    if (item.isFriendRequest) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                val idx = threads.indexOfFirst { it.id == item.id }
                                if (idx >= 0) threads[idx] = item.copy(isFriendRequest = false, lastMessage = "Friend Request Accepted")
                            }) { Text("Accept Request") }
                            OutlinedButton(onClick = { openCallDialer(context) }) { Text("Phone Call") }
                        }
                    }
                }
            }
        }

        if (selectedChat != null) {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Chat with ${selectedChat!!.userName}", fontWeight = FontWeight.Bold)
                    sentMessages.takeLast(4).forEach { msg ->
                        Text("• $msg", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = draftMsg,
                            onValueChange = { draftMsg = it },
                            placeholder = { Text("Message likhein...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            if (draftMsg.isNotBlank()) {
                                sentMessages.add("${selectedChat!!.platform.label} → ${draftMsg.trim()}")
                                draftMsg = ""
                            }
                        }) { Text("Send") }
                    }
                }
            }
        }
    }
}
