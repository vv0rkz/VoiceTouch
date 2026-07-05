package com.voicetouch.feature.playground

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.voicetouch.core.ui.AppShapes
import com.voicetouch.core.ui.components.ScreenScaffold

@Composable
fun PlaygroundRoute(viewModel: PlaygroundViewModel) {
    val state by viewModel.state.collectAsState()
    PlaygroundScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun PlaygroundScreen(
    @Suppress("UNUSED_PARAMETER") state: PlaygroundState,
    @Suppress("UNUSED_PARAMETER") onIntent: (PlaygroundIntent) -> Unit,
) {
    ScreenScaffold(
        title = stringResource(R.string.playground_title),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 16.dp),
    ) {
        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.safeDrawingPadding(),
            ) {
                Text(
                    text = stringResource(R.string.playground_interactive_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.playground_interactive_service_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                InteractiveSandboxPanel()
            }
        }
    }
}

@Composable
private fun InteractiveSandboxPanel() {
    var wifiEnabled by remember { mutableStateOf(false) }
    var bluetoothEnabled by remember { mutableStateOf(false) }
    var notificationCount by remember { mutableStateOf(3) }

    androidx.compose.material3.Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = AppShapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                text = stringResource(R.string.playground_interactive_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.playground_interactive_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            androidx.compose.foundation.layout.Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.playground_wifi))
                Switch(checked = wifiEnabled, onCheckedChange = { wifiEnabled = it })
            }

            androidx.compose.foundation.layout.Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.playground_bluetooth))
                Switch(checked = bluetoothEnabled, onCheckedChange = { bluetoothEnabled = it })
            }

            Button(
                onClick = { notificationCount++ },
                shape = AppShapes.small,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.playground_add_notification))
            }

            Button(
                onClick = { notificationCount = (notificationCount - 1).coerceAtLeast(0) },
                shape = AppShapes.small,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.playground_clear_notification))
            }

            Text(
                text = stringResource(R.string.playground_notification_count, notificationCount),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

