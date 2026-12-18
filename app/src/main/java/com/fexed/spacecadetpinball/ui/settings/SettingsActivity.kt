package com.fexed.spacecadetpinball.ui.settings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.fexed.spacecadetpinball.ui.settings.composable.SettingsNavHost
import com.fexed.spacecadetpinball.ui.theme.PinballTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class SettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PinballTheme { SettingsNavHost(onClose = ::finish) } }
    }
}


