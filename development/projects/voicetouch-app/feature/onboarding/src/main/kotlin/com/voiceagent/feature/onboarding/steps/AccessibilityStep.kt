package com.voiceagent.feature.onboarding.steps

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.voiceagent.data.accessibility.openSettings
import com.voiceagent.feature.onboarding.OnboardingViewModel
import com.voiceagent.feature.onboarding.R
import com.voiceagent.feature.onboarding.components.CtaSpec
import com.voiceagent.feature.onboarding.components.OnboardingScaffold
import com.voicetouch.core.ui.components.Callout
import com.voicetouch.core.ui.components.CalloutType

@Composable
public fun AccessibilityStep(
    viewModel: OnboardingViewModel,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.state.collectAsState()

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshAccessibility()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val primaryText = if (state.accessibilityEnabled) {
        stringResource(R.string.onboarding_continue)
    } else {
        stringResource(R.string.onboarding_open_settings)
    }

    OnboardingScaffold(
        stepIndex = 3,
        title = stringResource(R.string.onboarding_accessibility_title),
        subtitle = stringResource(R.string.onboarding_accessibility_subtitle),
        onBack = onBack,
        primaryCta = CtaSpec(
            text = primaryText,
            onClick = {
                if (state.accessibilityEnabled) onNext() else openSettings(context)
            },
        ),
    ) {
        Crossfade(targetState = state.accessibilityEnabled, label = "accessibilityState") { enabled ->
            if (!enabled) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Callout(
                        type = CalloutType.Warning,
                        title = stringResource(R.string.onboarding_accessibility_disabled_title),
                        description = stringResource(R.string.onboarding_accessibility_disabled_description),
                    )
                    StepInstruction(index = 1, text = stringResource(R.string.onboarding_accessibility_instruction_1))
                    StepInstruction(index = 2, text = stringResource(R.string.onboarding_accessibility_instruction_2))
                    StepInstruction(index = 3, text = stringResource(R.string.onboarding_accessibility_instruction_3))
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(80.dp),
                    )
                    Text(
                        text = stringResource(R.string.onboarding_accessibility_enabled_title),
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.onboarding_accessibility_enabled_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun StepInstruction(index: Int, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(32.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        ) {
            Text(
                text = index.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
