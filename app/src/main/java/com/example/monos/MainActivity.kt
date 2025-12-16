package com.example.monos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.monos.ui.theme.MONOSTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MONOSTheme {
                // Navegación simple
                var currentScreen by remember { mutableStateOf("login") }

                when (currentScreen) {
                    "login" -> LoginScreen(onLoginSuccess = { currentScreen = "home" })
                    "home" -> HomeScreen(onNavigateToSell = { currentScreen = "publish" })
                    "publish" -> PublishScreen(onBack = { currentScreen = "home" })
                }
            }
        }
    }
}