package com.jaxx.onlinetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.jaxx.onlinetracker.ui.navigation.JaxxNavHost
import com.jaxx.onlinetracker.ui.theme.JaxxObsidian
import com.jaxx.onlinetracker.ui.theme.JaxxOnlineTrackerTheme
import com.jaxx.onlinetracker.ui.viewmodel.JaxxViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(JaxxObsidian.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color(0xFF0A0A10).toArgb())
        )

        val app = application as JaxxApplication
        val factory = JaxxViewModelFactory(app, app.repository)

        setContent {
            JaxxOnlineTrackerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = JaxxObsidian
                ) {
                    JaxxNavHost(factory = factory)
                }
            }
        }
    }
}
