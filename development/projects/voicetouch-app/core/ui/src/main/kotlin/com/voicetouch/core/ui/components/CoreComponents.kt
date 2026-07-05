@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.voicetouch.core.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.WindowInsets
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ProviderRole
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.model.ServiceState
import com.voicetouch.core.ui.AppShapes
import com.voicetouch.core.ui.LocalSpacing
import com.voicetouch.core.ui.R

public enum class CalloutType {
    Info,
    Warning,
    Error,
    Success,
}

public data class CalloutAction(
    val text: String,
    val onClick: () -> Unit,
)

@Composable
public fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    loading: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = AppShapes.large,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
public fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = AppShapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
public fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
public fun LargeStatusIndicator(
    state: ServiceState,
    mode: RoutingMode,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val spacing = LocalSpacing.current
    val stateDescriptionText = stringResource(id = statusLabelRes(state))
    val dimAlpha = remember { Animatable(1f) }
    val infiniteTransition = rememberInfiniteTransition(label = "statusIndicator")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseScale",
    )
    LaunchedEffect(state) {
        if (state is ServiceState.Executing) {
            dimAlpha.snapTo(1f)
            dimAlpha.animateTo(0.82f, tween(durationMillis = 200))
            dimAlpha.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow))
        } else {
            dimAlpha.snapTo(1f)
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        modifier = modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            stateDescription = stateDescriptionText
        },
    ) {
        AnimatedContent(
            targetState = state,
            transitionSpec = { fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(200)) },
            label = "statusContent",
        ) { targetState ->
            val fillColor = indicatorFillColor(targetState, colors)
            val stateText = stringResource(id = statusLabelRes(targetState))
            val scale = if (targetState == ServiceState.Listening) pulseScale else 1f
            val alpha = if (targetState is ServiceState.Executing) dimAlpha.value else 1f
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(212.dp)
                    .scale(scale)
                    .alpha(alpha)
                    .background(fillColor, CircleShape)
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape,
                    ),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = statusIcon(targetState),
                        contentDescription = null,
                        tint = indicatorContentColor(targetState, colors),
                        modifier = Modifier.size(40.dp),
                    )
                    Text(
                        text = stateText,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        color = indicatorContentColor(targetState, colors),
                        modifier = Modifier.padding(horizontal = LocalSpacing.current.md),
                    )
                }
                CircularProgressIndicator(
                    progress = { statusProgress(targetState) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.Transparent,
                    strokeWidth = 4.dp,
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(colors.surfaceContainerHigh, AppShapes.large)
                .border(1.dp, colors.outlineVariant, AppShapes.large)
                .padding(horizontal = spacing.lg, vertical = spacing.sm),
        ) {
            Text(
                text = routingModeLabel(mode),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface,
            )
        }
    }
}

private fun statusProgress(state: ServiceState): Float = when (state) {
    ServiceState.Idle -> 0.15f
    ServiceState.Listening -> 0.35f
    is ServiceState.Processing -> 0.65f
    is ServiceState.Executing -> 0.9f
    is ServiceState.Error -> 1f
}

private fun statusIcon(state: ServiceState): ImageVector = when (state) {
    ServiceState.Idle -> Icons.Rounded.PowerSettingsNew
    ServiceState.Listening -> Icons.Rounded.Mic
    is ServiceState.Processing -> Icons.Rounded.PauseCircle
    is ServiceState.Executing -> Icons.Rounded.PlayArrow
    is ServiceState.Error -> Icons.Rounded.Error
}

@Composable
public fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingContent: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { heading() },
        )
        if (trailingContent != null) trailingContent()
    }
}

@Composable
public fun Callout(
    type: CalloutType,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    action: CalloutAction? = null,
) {
    val colorScheme = MaterialTheme.colorScheme
    val background = when (type) {
        CalloutType.Info -> colorScheme.surfaceContainer
        CalloutType.Warning -> colorScheme.tertiaryContainer
        CalloutType.Error -> colorScheme.errorContainer
        CalloutType.Success -> colorScheme.primaryContainer
    }
    val iconColor = when (type) {
        CalloutType.Info -> colorScheme.onSurface
        CalloutType.Warning -> colorScheme.onTertiaryContainer
        CalloutType.Error -> colorScheme.onErrorContainer
        CalloutType.Success -> colorScheme.onPrimaryContainer
    }
    val icon = when (type) {
        CalloutType.Info -> Icons.Rounded.Info
        CalloutType.Warning -> Icons.Rounded.Warning
        CalloutType.Error -> Icons.Rounded.Error
        CalloutType.Success -> Icons.Rounded.CheckCircle
    }

    Surface(
        color = background,
        shape = AppShapes.medium,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(LocalSpacing.current.sm),
            modifier = Modifier.padding(LocalSpacing.current.md),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(LocalSpacing.current.md),
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp),
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(LocalSpacing.current.xs),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = iconColor,
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = iconColor,
                    )
                }
            }
            if (action != null) {
                GhostButton(text = action.text, onClick = action.onClick)
            }
        }
    }
}

@Composable
public fun Stepper(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        repeat(totalSteps.coerceAtLeast(0)) { index ->
            val active = index < currentStep
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .background(
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = AppShapes.small,
                    ),
            )
        }
    }
}

@Composable
public fun ListItem(
    headline: String,
    supporting: String? = null,
    modifier: Modifier = Modifier,
    leading: @Composable (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    showDivider: Boolean = true,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(LocalSpacing.current.md),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .let {
                    if (onClick != null) it.clickable(onClick = onClick) else it
                }
                .padding(horizontal = LocalSpacing.current.lg, vertical = LocalSpacing.current.md),
        ) {
            if (leading != null) leading()
            Column(modifier = Modifier.weight(1f)) {
                Text(text = headline, style = MaterialTheme.typography.titleMedium)
                if (supporting != null) {
                    Text(
                        text = supporting,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (trailing != null) trailing()
        }
        if (showDivider) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
public fun ScreenScaffold(
    title: String? = null,
    onBack: (() -> Unit)? = null,
    showTopBar: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
    floatingBottom: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
    content: LazyListScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (showTopBar) {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        if (title != null) {
                            Text(text = title, style = MaterialTheme.typography.titleMedium)
                        }
                    },
                    navigationIcon = {
                        if (onBack != null) {
                            TextButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                )
                            }
                        }
                    },
                    actions = actions,
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
                content = content,
            )
        }

        if (floatingBottom != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    .padding(LocalSpacing.current.lg),
            ) {
                floatingBottom()
            }
        }
    }
}

@Composable
private fun routingModeLabel(mode: RoutingMode): String = when (mode) {
    RoutingMode.Simple -> stringResource(R.string.routing_fast)
    RoutingMode.Agentic -> stringResource(R.string.routing_agentic)
    is RoutingMode.Forced -> {
        if (mode.role == ProviderRole.AgenticReasoning) {
            stringResource(R.string.routing_agentic)
        } else {
            stringResource(R.string.routing_fast)
        }
    }
}

private fun statusLabelRes(state: ServiceState): Int = when (state) {
    ServiceState.Idle -> R.string.service_state_idle
    ServiceState.Listening -> R.string.service_state_listening
    is ServiceState.Processing -> R.string.service_state_processing
    is ServiceState.Executing -> R.string.service_state_executing
    is ServiceState.Error -> R.string.service_state_error
}

private fun indicatorFillColor(
    state: ServiceState,
    colors: androidx.compose.material3.ColorScheme,
): Color = when (state) {
    ServiceState.Idle -> colors.surfaceContainer
    ServiceState.Listening -> colors.tertiaryContainer
    is ServiceState.Processing -> colors.tertiaryContainer
    is ServiceState.Executing -> colors.primary
    is ServiceState.Error -> colors.errorContainer
}

private fun indicatorContentColor(
    state: ServiceState,
    colors: androidx.compose.material3.ColorScheme,
): Color = when (state) {
    is ServiceState.Executing -> colors.onPrimary
    is ServiceState.Error -> colors.onErrorContainer
    else -> colors.onSurface
}

@Composable
public fun LanguageToggle(
    current: AppLanguage,
    onChange: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(LocalSpacing.current.sm),
        modifier = modifier,
    ) {
        FilterChip(
            selected = current == AppLanguage.Ru,
            onClick = { onChange(AppLanguage.Ru) },
            label = { Text(stringResource(R.string.lang_ru)) },
            modifier = Modifier.defaultMinSize(minHeight = 56.dp),
        )
        FilterChip(
            selected = current == AppLanguage.En,
            onClick = { onChange(AppLanguage.En) },
            label = { Text(stringResource(R.string.lang_en)) },
            modifier = Modifier.defaultMinSize(minHeight = 56.dp),
        )
    }
}
