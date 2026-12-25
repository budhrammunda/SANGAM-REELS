package com.custom.sangamreels

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.custom.sangamreels.ui.screens.SangamAppRoot

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val prefs = getSharedPreferences(
            "sangam_reels_prefs",
            Context.MODE_PRIVATE
        )

        val savedLoggedIn =
            prefs.getBoolean("logged_in", false)

        val savedUserId =
            prefs.getString("user_id", "") ?: ""

        val savedDarkMode =
            prefs.getBoolean("dark_mode", true)

        setContent {
            SangamAppRoot(
                initialLoggedIn = savedLoggedIn,
                initialUserId = savedUserId,
                initialDarkMode = savedDarkMode,
                onSaveSession = { loggedIn, userId, darkMode ->
                    prefs.edit()
                        .putBoolean("logged_in", loggedIn)
                        .putString("user_id", userId)
                        .putBoolean("dark_mode", darkMode)
                        .apply()
                }
            )
        }
    }
}
