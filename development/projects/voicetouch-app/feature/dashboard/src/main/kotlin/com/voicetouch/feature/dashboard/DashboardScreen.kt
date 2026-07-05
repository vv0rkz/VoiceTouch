package com.voicetouch.feature.dashboard

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.voiceagent.domain.model.RoutingMode
import com.voiceagent.domain.model.ServiceState
import com.voicetouch.core.ui.components.Callout
import com.voicetouch.core.ui.components.CalloutAction
import com.voicetouch.core.ui.components.CalloutType
import com.voicetouch.core.ui.components.PrimaryButton
import com.voicetouch.core.ui.components.ScreenScaffold

@Composable
fun DashboardRoute(
    viewModel: DashboardViewModel,
    onNavigate: (String) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is DashboardEffect.NavigateTo -> onNavigate(effect.route)
                is DashboardEffect.LaunchIntent -> context.startActivity(effect.intent)
            }
        }
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onIntent(DashboardIntent.RefreshStatus)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    DashboardScreen(
        state = state,
        onIntent = viewModel::onIntent,
    )
}

@Composable
fun DashboardScreen(
    state: DashboardState,
    onIntent: (DashboardIntent) -> Unit,
) {
    val titleText = stringResource(R.string.dashboard_title)
    val subtitleText = stringResource(R.string.dashboard_subtitle)
    val stateLabel = when (state.serviceState) {
        ServiceState.Idle -> {
            if (state.serviceEnabled) {
                stringResource(R.string.dashboard_running)
            } else {
                stringResource(com.voicetouch.core.ui.R.string.service_state_idle)
            }
        }
        ServiceState.Listening -> stringResource(com.voicetouch.core.ui.R.string.service_state_listening)
        is ServiceState.Processing -> stringResource(com.voicetouch.core.ui.R.string.service_state_processing)
        is ServiceState.Executing -> stringResource(com.voicetouch.core.ui.R.string.service_state_executing)
        is ServiceState.Error -> stringResource(com.voicetouch.core.ui.R.string.service_state_error)
    }
    val statusDescription = when (state.serviceState) {
        ServiceState.Idle -> {
            if (state.serviceEnabled) {
                stringResource(R.string.dashboard_state_overlay_ready_description)
            } else {
                stringResource(R.string.dashboard_state_idle_description)
            }
        }
        ServiceState.Listening -> stringResource(R.string.dashboard_state_listening_description)
        is ServiceState.Processing -> stringResource(R.string.dashboard_state_processing_description)
        is ServiceState.Executing -> stringResource(R.string.dashboard_state_executing_description)
        is ServiceState.Error -> stringResource(R.string.dashboard_state_error_description)
    }
    val isOn = state.serviceEnabled
    val canToggle = if (isOn) {
        true
    } else {
        state.accessibilityEnabled && state.hasInstalledModels && state.overlayPermissionGranted
    }

    ScreenScaffold(
        showTopBar = false,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp),
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                )

                Surface(
                    color = when (state.serviceState) {
                        ServiceState.Idle -> MaterialTheme.colorScheme.surfaceContainerHigh
                        ServiceState.Listening -> MaterialTheme.colorScheme.tertiaryContainer
                        is ServiceState.Processing -> MaterialTheme.colorScheme.secondaryContainer
                        is ServiceState.Executing -> MaterialTheme.colorScheme.primaryContainer
                        is ServiceState.Error -> MaterialTheme.colorScheme.errorContainer
                    },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                    ) {
                        Text(
                            text = stateLabel,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = statusDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                PrimaryButton(
                    text = if (isOn) stringResource(R.string.dashboard_stop_service) else stringResource(R.string.dashboard_start_service),
                    onClick = { onIntent(DashboardIntent.ToggleService) },
                    icon = Icons.Rounded.PowerSettingsNew,
                    enabled = canToggle,
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = modeLabel(state.routingMode),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(R.string.dashboard_ptt_and_stt, state.activeRecognizerLabel),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (!canToggle) {
                    Text(
                        text = if (state.accessibilityEnabled) {
                            if (state.hasInstalledModels) {
                                stringResource(R.string.dashboard_overlay_permission_missing_description)
                            } else {
                                stringResource(R.string.dashboard_models_missing_description)
                            }
                        } else {
                            stringResource(R.string.dashboard_accessibility_off_description)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        if (!state.accessibilityEnabled) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Callout(
                    type = CalloutType.Warning,
                    title = stringResource(R.string.dashboard_accessibility_off_title),
                    description = stringResource(R.string.dashboard_accessibility_off_description),
                    action = CalloutAction(
                        text = stringResource(R.string.dashboard_enable),
                        onClick = { onIntent(DashboardIntent.OpenAccessibilitySettings) },
                    ),
                )
            }
        } else if (!state.overlayPermissionGranted) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Callout(
                    type = CalloutType.Warning,
                    title = stringResource(R.string.dashboard_overlay_permission_missing_title),
                    description = stringResource(R.string.dashboard_overlay_permission_missing_description),
                    action = CalloutAction(
                        text = stringResource(R.string.dashboard_overlay_permission_action),
                        onClick = { onIntent(DashboardIntent.OpenOverlayPermission) },
                    ),
                )
            }
        } else if (!state.hasInstalledModels) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Callout(
                    type = CalloutType.Warning,
                    title = stringResource(R.string.dashboard_models_missing_title),
                    description = stringResource(R.string.dashboard_models_missing_description),
                    action = CalloutAction(
                        text = stringResource(R.string.dashboard_go_settings),
                        onClick = { onIntent(DashboardIntent.OpenSettings) },
                    ),
                )
            }
        }
    }
}

@Composable
private fun modeLabel(mode: RoutingMode): String = when (mode) {
    RoutingMode.Simple -> stringResource(R.string.dashboard_mode_fast_verbose)
    RoutingMode.Agentic -> stringResource(R.string.dashboard_mode_agentic_verbose)
    is RoutingMode.Forced -> {
        if (mode.role == com.voiceagent.domain.model.ProviderRole.AgenticReasoning) {
            stringResource(R.string.dashboard_mode_agentic_verbose)
        } else {
            stringResource(R.string.dashboard_mode_fast_verbose)
        }
    }
}
