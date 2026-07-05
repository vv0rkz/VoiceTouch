package com.voicetouch.core.ui

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

public object Spacing {
    public val xs = 4.dp
    public val sm = 8.dp
    public val md = 16.dp
    public val lg = 24.dp
    public val xl = 32.dp
    public val xxl = 48.dp
    public val xxxl = 64.dp
}

public val LocalSpacing = staticCompositionLocalOf { Spacing }
