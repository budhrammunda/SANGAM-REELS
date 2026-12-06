package com.custom.sangamreels

import android.app.PictureInPictureParams
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.custom.sangamreels.model.PlatformStyle
import com.custom.sangamreels.state.SangamAppState
import com.custom.sangamreels.ui.screens.LoginGateScreen
import com.custom.sangamreels.ui.screens.SangamMainShell
import com.custom.sangamreels.ui.theme.SangamReelsTheme

class MainActivity : ComponentActivity() {

    private lateinit var appState: SangamAppState

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appState = SangamAppState()
        handleIncomingShare(intent)

        setContent {
            var loggedIn by remember { mutableStateOf(appState.isAuthenticated) }

            SangamReelsTheme(darkTheme = appState.settings.darkMode) {
                if (!loggedIn) {
                    LoginGateScreen(
                        appState = appState,
                        onLoginSuccess = { loggedIn = true }
                    )
                } else {
                    SangamMainShell(appState = appState)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingShare(intent)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (::appState.isInitialized && appState.settings.pipMode && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            enterPictureInPictureMode(params)
        }
    }

    private fun handleIncomingShare(incomingIntent: Intent?) {
        if (incomingIntent?.action == Intent.ACTION_SEND && ::appState.isInitialized) {
            val sharedText = incomingIntent.getStringExtra(Intent.EXTRA_TEXT)
            val sharedStream = incomingIntent.getParcelableExtra<android.net.Uri>(Intent.EXTRA_STREAM)
            val resolvedUri = sharedStream?.toString() ?: sharedText
            if (!resolvedUri.isNullOrBlank()) {
                val isImage = incomingIntent.type?.startsWith("image/") == true
                appState.addFeedItem(
                    title = "Shared to SANGAM REELS",
                    mediaUrl = resolvedUri,
                    style = PlatformStyle.FACEBOOK,
                    isVerticalReel = false,
                    isPhoto = isImage
                )
            }
        }
    }
}
