package com.voiceagent.feature.onboarding.steps

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.feature.onboarding.OnboardingViewModel
import com.voiceagent.feature.onboarding.R
import com.voiceagent.feature.onboarding.components.CtaSpec
import com.voiceagent.feature.onboarding.components.OnboardingScaffold

@Composable
public fun LanguageStep(
    viewModel: OnboardingViewModel,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    OnboardingScaffold(
        stepIndex = 1,
        title = stringResource(R.string.onboarding_language_title),
        subtitle = stringResource(R.string.onboarding_language_subtitle),
        onBack = onBack,
        primaryCta = CtaSpec(
            text = stringResource(R.string.onboarding_continue),
            onClick = onNext,
        ),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            LanguageSelectorCard(
                title = stringResource(R.string.onboarding_language_ru),
                code = stringResource(R.string.onboarding_language_ru_code),
                selected = state.language == AppLanguage.Ru,
                onClick = { viewModel.setLanguage(AppLanguage.Ru) },
            )
            LanguageSelectorCard(
                title = stringResource(R.string.onboarding_language_en),
                code = stringResource(R.string.onboarding_language_en_code),
                selected = state.language == AppLanguage.En,
                onClick = { viewModel.setLanguage(AppLanguage.En) },
            )
        }
    }
}

@Composable
private fun LanguageSelectorCard(
    title: String,
    code: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = if (selected) colors.primaryContainer else colors.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) colors.primary else colors.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .clickable(onClick = onClick),
    ) {
        AnimatedContent(
            targetState = selected,
            transitionSpec = { fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(200)) },
            label = "languageSelection",
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Rounded.Language, contentDescription = null)
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                }
                Text(text = code, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
