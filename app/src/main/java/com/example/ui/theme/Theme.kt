package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = DeepRoyalBlue,
    secondary = Terracotta,
    tertiary = GoldLeaf,
    background = MarbleWhite,
    surface = MarbleWhite,
    onPrimary = SurfaceLowest,
    onSecondary = SurfaceLowest,
    onBackground = OnSurfaceDark,
    onSurface = OnSurfaceDark
  )

private val LightColorScheme =
  lightColorScheme(
    primary = DeepRoyalBlue,
    secondary = Terracotta,
    tertiary = GoldLeaf,
    background = MarbleWhite,
    surface = MarbleWhite,
    onPrimary = SurfaceLowest,
    onSecondary = SurfaceLowest,
    onBackground = OnSurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceLow,
    onSurfaceVariant = OnSurfaceVariant
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false, // Force Light theme for the parchment / marble ancient feel
  dynamicColor: Boolean = false, // Branded colors only
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
