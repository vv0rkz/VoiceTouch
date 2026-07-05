package com.voiceagent.feature.onboarding.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.voiceagent.feature.onboarding.R
import com.voiceagent.feature.onboarding.components.CtaSpec
import com.voiceagent.feature.onboarding.components.OnboardingHeroIllustration
import com.voiceagent.feature.onboarding.components.OnboardingScaffold

@Composable
public fun WelcomeStep(onNext: () -> Unit) {
    OnboardingScaffold(
        stepIndex = 0,
        title = stringResource(R.string.onboarding_welcome_title_new),
        subtitle = stringResource(R.string.onboarding_welcome_subtitle),
        primaryCta = CtaSpec(
            text = stringResource(R.string.onboarding_get_started),
            onClick = onNext,
        ),
    ) {
        WelcomeContent()
    }
}

@Composable
private fun WelcomeContent() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            OnboardingHeroIllustration(
                phraseOne = stringResource(R.string.onboarding_phrase_open_youtube),
                phraseTwo = stringResource(R.string.onboarding_phrase_go_back),
                phraseThree = stringResource(R.string.onboarding_phrase_scroll_down),
            )
        }
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(20.dp),
            ) {
                WelcomeFeatureRow(
                    icon = Icons.Rounded.Mic,
                    title = stringResource(R.string.onboarding_feature_speak_title),
                    description = stringResource(R.string.onboarding_feature_speak_desc),
                )
                WelcomeFeatureRow(
                    icon = Icons.Rounded.Psychology,
                    title = stringResource(R.string.onboarding_feature_act_title),
                    description = stringResource(R.string.onboarding_feature_act_desc),
                )
                WelcomeFeatureRow(
                    icon = Icons.Rounded.CloudOff,
                    title = stringResource(R.string.onboarding_feature_offline_title),
                    description = stringResource(R.string.onboarding_feature_offline_desc),
                )
                WelcomeFeatureRow(
                    icon = Icons.Rounded.Accessibility,
                    title = stringResource(R.string.onboarding_feature_independence_title),
                    description = stringResource(R.string.onboarding_feature_independence_desc),
                )
            }
        }
    }
}

@Composable
private fun WelcomeFeatureRow(
    icon: ImageVector,
    title: String,
    description: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.small,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(10.dp)
                    .size(22.dp),
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
