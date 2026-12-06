package com.custom.sangamreels

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.custom.sangamreels.ui.screens.LoginGateScreen
import com.custom.sangamreels.ui.screens.SangamMainShell

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("sangam_reels_prefs", Context.MODE_PRIVATE)
        val initiallyLoggedIn = prefs.getBoolean("is_logged_in", false)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var isLoggedIn by remember { mutableStateOf(initiallyLoggedIn) }

                    if (!isLoggedIn) {
                        LoginGateScreen(
                            onLoginSuccess = { mobileOrId, dob, password ->
                                prefs.edit()
                                    .putBoolean("is_logged_in", true)
                                    .putString("saved_id", mobileOrId)
                                    .putString("saved_dob", dob)
                                    .putString("saved_password", password)
                                    .apply()
                                isLoggedIn = true
                            }
                        )
                    } else {
                        SangamMainShell(
                            onLogout = {
                                prefs.edit().putBoolean("is_logged_in", false).apply()
                                isLoggedIn = false
                            }
                        )
                    }
                }
            }
        }
    }
}
