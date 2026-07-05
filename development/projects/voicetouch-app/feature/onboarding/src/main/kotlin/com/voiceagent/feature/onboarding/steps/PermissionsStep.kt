package com.voiceagent.feature.onboarding.steps

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.voiceagent.feature.onboarding.OnboardingViewModel
import com.voiceagent.feature.onboarding.R
import com.voiceagent.feature.onboarding.components.CtaSpec
import com.voiceagent.feature.onboarding.components.OnboardingScaffold
import com.voicetouch.core.ui.components.SecondaryButton

@Composable
public fun PermissionsStep(
    viewModel: OnboardingViewModel,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.refreshPermissions(
            micGranted = isGranted(context, Manifest.permission.RECORD_AUDIO),
            notifGranted = isNotificationsGranted(context),
        )
    }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.refreshPermissions(
            micGranted = isGranted(context, Manifest.permission.RECORD_AUDIO),
            notifGranted = isNotificationsGranted(context),
        )
    }

    LaunchedEffect(Unit) {
        viewModel.refreshPermissions(
            micGranted = isGranted(context, Manifest.permission.RECORD_AUDIO),
            notifGranted = isNotificationsGranted(context),
        )
    }

    OnboardingScaffold(
        stepIndex = 2,
        title = stringResource(R.string.onboarding_permissions_title),
        subtitle = stringResource(R.string.onboarding_permissions_subtitle),
        onBack = onBack,
        primaryCta = CtaSpec(
            text = stringResource(R.string.onboarding_continue),
            onClick = onNext,
            enabled = state.micPermissionGranted,
        ),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PermissionCard(
                icon = Icons.Rounded.Mic,
                headline = stringResource(R.string.onboarding_mic_title),
                supporting = stringResource(R.string.onboarding_mic_supporting),
                granted = state.micPermissionGranted,
                onRequest = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) },
            )
            PermissionCard(
                icon = Icons.Rounded.Notifications,
                headline = stringResource(R.string.onboarding_notif_title),
                supporting = stringResource(R.string.onboarding_notif_supporting),
                granted = state.notifPermissionGranted,
                onRequest = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
            )
            Text(
                text = stringResource(R.string.onboarding_permission_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PermissionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    headline: String,
    supporting: String,
    granted: Boolean,
    onRequest: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = headline, style = MaterialTheme.typography.titleMedium)
                Text(text = supporting, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (granted) {
                AssistChip(
                    onClick = {},
                    enabled = false,
                    label = { Text(stringResource(R.string.onboarding_granted)) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Rounded.Check, contentDescription = null)
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        disabledContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                )
            } else {
                SecondaryButton(
                    text = stringResource(R.string.onboarding_request),
                    onClick = onRequest,
                    modifier = Modifier.fillMaxWidth(0.38f),
                )
            }
        }
    }
}

private fun isGranted(context: android.content.Context, permission: String): Boolean = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

private fun isNotificationsGranted(context: android.content.Context): Boolean = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
    true
} else {
    isGranted(context, Manifest.permission.POST_NOTIFICATIONS)
}
