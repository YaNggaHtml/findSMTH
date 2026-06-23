package com.findsmth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.findsmth.domain.model.AppThemeMode
import com.findsmth.ui.FindSMTHApp
import com.findsmth.ui.theme.CosmicBackground
import com.findsmth.ui.theme.FindSMTHTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as FindSMTHApplication

        setContent {
            val themeKey by app.settingsRepository.appTheme.collectAsState(
                initial = AppThemeMode.DARK.storageKey
            )
            val darkTheme = AppThemeMode.fromKey(themeKey) != AppThemeMode.LIGHT

            FindSMTHTheme(darkTheme = darkTheme) {
                CosmicBackground(modifier = Modifier.fillMaxSize()) {
                    FindSMTHApp()
                }
            }
        }
    }
}
