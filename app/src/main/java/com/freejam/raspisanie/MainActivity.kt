package com.freejam.raspisanie

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.freejam.raspisanie.ui.RaspScreen
import com.freejam.raspisanie.ui.ScheduleViewModel
import com.freejam.raspisanie.ui.theme.RaspTheme

class MainActivity : ComponentActivity() {

    private val vm: ScheduleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        enableEdgeToEdge()
        setContent {
            val state by vm.state.collectAsState()
            RaspTheme(theme = state.theme) {
                RaspScreen(vm)
            }
        }
    }
}
