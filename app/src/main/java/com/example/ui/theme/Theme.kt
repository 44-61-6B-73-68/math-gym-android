package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme =
  lightColorScheme(
    primary = QuantumPrimary,
    secondary = QuantumSecondary,
    tertiary = QuantumTertiary,
    background = QuantumBackground,
    surface = QuantumSurface,
    onBackground = OnQuantumBackground,
    onSurface = OnQuantumSurface,
    error = DarkAccentRed,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = OnQuantumBackground,
    surfaceVariant = Color(0xFFF3EDF7),
    onSurfaceVariant = Color(0xFF49454F)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false, // Geometric Balance light theme as default
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
