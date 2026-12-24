package com.rynekryz.graphyte

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rynekryz.graphyte.data.ThemeMode
import com.rynekryz.graphyte.ui.MapViewModel
import com.rynekryz.graphyte.ui.GraphyteApp
import com.rynekryz.graphyte.ui.theme.GraphyteTheme
import com.rynekryz.graphyte.util.Units
import org.maplibre.android.MapLibre

class MainActivity : ComponentActivity() {
    private val vm: MapViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        MapLibre.getInstance(this)
        handle(intent)
        setContent {
            val settings by vm.settings.collectAsStateWithLifecycle()
            Units.mode = settings.units
            val dark = when (settings.theme) {
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
                ThemeMode.System -> isSystemInDarkTheme()
            }
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !dark
                controller.isAppearanceLightNavigationBars = !dark
            }
            GraphyteTheme(
                dark = dark,
                seedColor = settings.seedColor,
                paletteStyle = settings.paletteStyle,
            ) {
                GraphyteApp(vm)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) intent.data?.let { vm.openUri(it) }
    }
}
