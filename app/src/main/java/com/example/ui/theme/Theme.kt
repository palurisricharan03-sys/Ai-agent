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

private val DarkColorScheme =
  darkColorScheme(
    primary = TechIndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = TechIndigoContainer,
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = TechCyanSecondary,
    onSecondary = Color.Black,
    secondaryContainer = TechCyanContainer,
    onSecondaryContainer = Color(0xFFCFFAFE),
    tertiary = TechEmerald,
    onTertiary = Color.White,
    tertiaryContainer = TechEmeraldContainer,
    onTertiaryContainer = Color(0xFFD1FAE5),
    background = TechDarkBackground,
    onBackground = Color(0xFFF8FAFC),
    surface = TechDarkSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = TechDarkSurfaceVariant,
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = TechDarkCardBorder
  )

private val LightColorScheme =
  lightColorScheme(
    primary = TechIndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEF2FF),
    onPrimaryContainer = TechIndigoDark,
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0369A1),
    tertiary = TechEmerald,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFECFDF5),
    onTertiaryContainer = Color(0xFF047857),
    background = TechLightBackground,
    onBackground = Color(0xFF0F172A),
    surface = TechLightSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = TechLightSurfaceVariant,
    onSurfaceVariant = Color(0xFF64748B),
    outline = TechLightCardBorder
  )

@Composable
fun TechLearnTheme(
  darkTheme: Boolean = true, // Default to sleek AI dark mode
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

