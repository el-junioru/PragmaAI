package com.pragma.agent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pragma.agent.ui.dashboard.DashboardScreen
import com.pragma.agent.ui.settings.SettingsScreen
import com.pragma.agent.ui.splash.SplashScreen
import com.pragma.agent.ui.theme.PragmaTheme

class MainActivity : ComponentActivity() {

    private sealed class Screen {
        data object Splash : Screen()
        data object Dashboard : Screen()
        data object Settings : Screen()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PragmaTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    var currentScreen by remember { mutableStateOf<Screen>(Screen.Splash) }

                    when (val screen = currentScreen) {
                        is Screen.Splash -> SplashScreen(
                            onFinished = { currentScreen = Screen.Dashboard }
                        )
                        is Screen.Dashboard -> DashboardScreen(
                            onSettings = { currentScreen = Screen.Settings }
                        )
                        is Screen.Settings -> SettingsScreen(
                            onBack = { currentScreen = Screen.Dashboard }
                        )
                    }
                }
            }
        }
    }
}
