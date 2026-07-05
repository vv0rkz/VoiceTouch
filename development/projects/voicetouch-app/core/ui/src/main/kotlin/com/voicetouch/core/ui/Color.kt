package com.voicetouch.core.ui

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.darkColorScheme as m3DarkColorScheme
import androidx.compose.material3.lightColorScheme as m3LightColorScheme

public val lightColorScheme = m3LightColorScheme(
    primary = Color(0xFF1F1F1F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE8E8E8),
    onPrimaryContainer = Color(0xFF1F1F1F),
    secondary = Color(0xFF6B6B6B),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFFD97706),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF1F1F1F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1F1F1F),
    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFF6B6B6B),
    surfaceContainer = Color(0xFFF5F5F5),
    surfaceContainerHigh = Color(0xFFEEEEEE),
    surfaceContainerHighest = Color(0xFFE8E8E8),
    outline = Color(0xFFD4D4D4),
    outlineVariant = Color(0xFFE8E8E8),
)

public val darkColorScheme = m3DarkColorScheme(
    primary = Color(0xFFFAFAFA),
    onPrimary = Color(0xFF1F1F1F),
    primaryContainer = Color(0xFF2C2C2C),
    onPrimaryContainer = Color(0xFFFAFAFA),
    secondary = Color(0xFFA3A3A3),
    onSecondary = Color(0xFF1F1F1F),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF1F1F1F),
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Color(0xFFFEF3C7),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    background = Color(0xFF0F0F0F),
    onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF171717),
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF262626),
    onSurfaceVariant = Color(0xFFA3A3A3),
    surfaceContainer = Color(0xFF1F1F1F),
    surfaceContainerHigh = Color(0xFF262626),
    surfaceContainerHighest = Color(0xFF2E2E2E),
    outline = Color(0xFF404040),
    outlineVariant = Color(0xFF2E2E2E),
)

@Immutable
public data class ServiceStateColors(
    val stateIdle: Color,
    val stateListening: Color,
    val stateProcessing: Color,
    val stateExecuting: Color,
    val stateError: Color,
)

public val LocalServiceStateColors = staticCompositionLocalOf {
    ServiceStateColors(
        stateIdle = lightColorScheme.onSurfaceVariant,
        stateListening = lightColorScheme.tertiary,
        stateProcessing = lightColorScheme.tertiary,
        stateExecuting = lightColorScheme.primary,
        stateError = lightColorScheme.error,
    )
}
