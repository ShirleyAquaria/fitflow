package com.lobster.fitflow.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// FitFlow Color Palette - Matched to HTML design reference
// Based on Material 3 green/sage theme from the HTML
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF4a655a), // Sage green (from HTML)
    onPrimary = Color(0xFFe5fff2),
    primaryContainer = Color(0xFFcbe9db),
    onPrimaryContainer = Color(0xFF2a443b),
    
    secondary = Color(0xFF4d6271), // Slate blue (from HTML)
    onSecondary = Color(0xFFf5f9ff),
    secondaryContainer = Color(0xFFcfe5f7),
    onSecondaryContainer = Color(0xFF3f5463),
    
    tertiary = Color(0xFF655e54), // Warm brown (from HTML)
    onTertiary = Color(0xFFfff8f1),
    tertiaryContainer = Color(0xFFf4eadc),
    onTertiaryContainer = Color(0xFF4a443a),
    
    background = Color(0xFFf8faf9),
    onBackground = Color(0xFF2d3433),
    
    surface = Color(0xFFf8faf9),
    onSurface = Color(0xFF2d3433),
    surfaceVariant = Color(0xFFdde4e3),
    onSurfaceVariant = Color(0xFF596060),
    
    surfaceContainer = Color(0xFFeaefee),
    surfaceContainerLow = Color(0xFFf1f4f3),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFe4e9e8),
    surfaceContainerHighest = Color(0xFFdde4e3),
    
    outline = Color(0xFF757c7b),
    outlineVariant = Color(0xFFacb3b2),
    
    error = Color(0xFFa83836),
    onError = Color(0xFFfff7f6),
    errorContainer = Color(0xFFfa746f),
    onErrorContainer = Color(0xFF6e0a12)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8DA399),
    onPrimary = Color(0xFF3A3670),
    primaryContainer = Color(0xFF534BA5),
    onPrimaryContainer = Color(0xFFE8E4FF),
    
    secondary = Color(0xFF4FD8C0),
    onSecondary = Color(0xFF00372E),
    secondaryContainer = Color(0xFF005145),
    onSecondaryContainer = Color(0xFFBFF7F0),
    
    tertiary = Color(0xFFFF9B9B),
    onTertiary = Color(0xFF690000),
    tertiaryContainer = Color(0xFF93000A),
    onTertiaryContainer = Color(0xFFFFDAD6),
    
    background = Color(0xFF121212),
    onBackground = Color(0xFFE5E5E5),
    
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFE5E5E5),
    surfaceVariant = Color(0xFF2D2D2D),
    onSurfaceVariant = Color(0xFFA0A0A0),
    
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun FitFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
