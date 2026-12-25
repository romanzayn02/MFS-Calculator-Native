package com.fincalc.nativeapp

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val initialSettings = SettingsRepository.load(this)
    val initialTheme = AppThemes.paletteFor(initialSettings.themeId)

    val systemBarStyle = if (initialTheme.isDark) {
      SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
    } else {
      SystemBarStyle.light(
        android.graphics.Color.TRANSPARENT,
        android.graphics.Color.TRANSPARENT
      )
    }
    enableEdgeToEdge(
      statusBarStyle = systemBarStyle,
      navigationBarStyle = systemBarStyle
    )

    WindowCompat.getInsetsController(window, window.decorView)?.let { controller ->
      controller.isAppearanceLightStatusBars = !initialTheme.isDark
      controller.isAppearanceLightNavigationBars = !initialTheme.isDark
    }

    setContent {
      val context = LocalContext.current
      var settings by remember { mutableStateOf(initialSettings) }
      val theme = AppThemes.paletteFor(settings.themeId)

      LaunchedEffect(theme.isDark) {
        val activity = context as? Activity ?: return@LaunchedEffect
        WindowCompat.getInsetsController(activity.window, activity.window.decorView)?.let { controller ->
          controller.isAppearanceLightStatusBars = !theme.isDark
          controller.isAppearanceLightNavigationBars = !theme.isDark
        }
      }

      val colorScheme = if (theme.isDark) {
        darkColorScheme(
          primary = Color(0xFFFF408E),
          background = theme.surface,
          surface = theme.surface,
          onSurface = theme.onSurface,
          onBackground = theme.onSurface
        )
      } else {
        lightColorScheme(
          primary = Color(0xFFE2136E),
          background = theme.surface,
          surface = theme.surface,
          onSurface = theme.onSurface,
          onBackground = theme.onSurface
        )
      }

      MaterialTheme(colorScheme = colorScheme) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = theme.surface
        ) {
          FinCalcScreen(
            settings = settings,
            onSettingsChange = { updated ->
              settings = updated
              SettingsRepository.save(context, updated)
            },
            onExitApp = { finish() }
          )
        }
      }
    }
  }
}
