package com.voiceagent.feature.onboarding.steps

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.feature.onboarding.OnboardingViewModel
import com.voiceagent.feature.onboarding.R
import com.voiceagent.feature.onboarding.TryItProgress
import com.voiceagent.feature.onboarding.TryItResult
import com.voiceagent.feature.onboarding.components.CtaSpec
import com.voiceagent.feature.onboarding.components.OnboardingScaffold
import com.voicetouch.core.ui.components.Callout
import com.voicetouch.core.ui.components.CalloutAction
import com.voicetouch.core.ui.components.CalloutType
import com.voicetouch.core.ui.components.SecondaryButton
import kotlinx.coroutines.launch

@Composable
public fun TryItNowStep(
    viewModel: OnboardingViewModel,
    onBack: () -> Unit,
    onFinish: () -> Unit,
    onGoBackToModels: () -> Unit,
    onGoBackToAccessibility: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val commandRu = stringResource(R.string.onboarding_try_command_ru)
    val commandEn = stringResource(R.string.onboarding_try_command_en)
    var status by remember { mutableStateOf<TryItStatus>(TryItStatus.Idle) }
    var canFinish by remember { mutableStateOf(false) }

    fun updateProgress(progress: TryItProgress) {
        status = when (progress) {
            TryItProgress.Listening -> TryItStatus.Listening
            is TryItProgress.Partial -> TryItStatus.ListeningPartial(progress.text)
            is TryItProgress.Recognized -> TryItStatus.Recognized(progress.text)
            TryItProgress.Planning -> TryItStatus.Planning
            TryItProgress.Executing -> TryItStatus.Executing
        }
    }

    fun runTextFallback() {
        status = TryItStatus.Planning
        scope.launch {
            val command = if (state.language == AppLanguage.Ru) {
                viewModel.runTryItNow(
                    command = commandRu,
                    lang = state.language,
                    onProgress = ::updateProgress,
                )
            } else {
                viewModel.runTryItNow(
                    command = commandEn,
                    lang = state.language,
                    onProgress = ::updateProgress,
                )
            }
            status = command.toStatus { canFinish = true }
        }
    }

    fun runVoiceCommand() {
        status = TryItStatus.Listening
        scope.launch {
            val result = viewModel.runVoiceTryItNow(
                lang = state.language,
                onProgress = ::updateProgress,
            )
            status = result.toStatus { canFinish = true }
        }
    }

    OnboardingScaffold(
        stepIndex = 5,
        title = stringResource(R.string.onboarding_try_title),
        subtitle = stringResource(R.string.onboarding_try_subtitle),
        onBack = onBack,
        primaryCta = CtaSpec(
            text = stringResource(R.string.onboarding_finish),
            onClick = onFinish,
            enabled = canFinish,
        ),
        secondaryCta = CtaSpec(
            text = stringResource(R.string.onboarding_skip_test),
            onClick = onFinish,
        ),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clickable(onClick = ::runVoiceCommand),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp),
                )
                Text(
                    text = stringResource(R.string.onboarding_try_quote),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.onboarding_try_speak_hint),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        SecondaryButton(
            text = stringResource(R.string.onboarding_run_text_fallback),
            onClick = ::runTextFallback,
            modifier = Modifier.fillMaxWidth(),
        )

        when (val current = status) {
            TryItStatus.Idle -> Unit
            TryItStatus.Listening -> {
                ProgressRow(text = stringResource(R.string.onboarding_listening))
            }

            is TryItStatus.ListeningPartial -> {
                RecognizedCard(
                    label = stringResource(R.string.onboarding_heard_partial),
                    text = current.text,
                    loading = true,
                )
            }

            is TryItStatus.Recognized -> {
                RecognizedCard(
                    label = stringResource(R.string.onboarding_heard_final),
                    text = current.text,
                    loading = true,
                )
            }

            TryItStatus.Planning -> {
                ProgressRow(text = stringResource(R.string.onboarding_planning))
            }

            TryItStatus.Executing -> {
                ProgressRow(text = stringResource(R.string.onboarding_executing))
            }

            TryItStatus.Success -> {
                Callout(
                    type = CalloutType.Success,
                    title = stringResource(R.string.onboarding_success_title),
                    description = stringResource(R.string.onboarding_success_description),
                    action = CalloutAction(
                        text = stringResource(R.string.onboarding_continue),
                        onClick = {
                            canFinish = true
                            onFinish()
                        },
                    ),
                )
            }

            is TryItStatus.Failed -> {
                Callout(
                    type = CalloutType.Error,
                    title = stringResource(R.string.onboarding_failed_title),
                    description = current.reason,
                    action = CalloutAction(
                        text = stringResource(R.string.onboarding_try_again),
                        onClick = ::runVoiceCommand,
                    ),
                )
            }

            TryItStatus.NoModels -> {
                Callout(
                    type = CalloutType.Warning,
                    title = stringResource(R.string.onboarding_no_models_title),
                    description = stringResource(R.string.onboarding_no_models_description),
                    action = CalloutAction(
                        text = stringResource(R.string.onboarding_go_back),
                        onClick = onGoBackToModels,
                    ),
                )
            }

            TryItStatus.NoMicPermission -> {
                Callout(
                    type = CalloutType.Warning,
                    title = stringResource(R.string.onboarding_no_mic_title),
                    description = stringResource(R.string.onboarding_no_mic_description),
                    action = CalloutAction(
                        text = stringResource(R.string.onboarding_run_text_fallback),
                        onClick = ::runTextFallback,
                    ),
                )
            }

            TryItStatus.NoAccessibility -> {
                Callout(
                    type = CalloutType.Warning,
                    title = stringResource(R.string.onboarding_no_accessibility_title),
                    description = stringResource(R.string.onboarding_no_accessibility_description),
                    action = CalloutAction(
                        text = stringResource(R.string.onboarding_go_back),
                        onClick = onGoBackToAccessibility,
                    ),
                )
            }
        }
    }
}

@Composable
private fun ProgressRow(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        CircularProgressIndicator(modifier = Modifier.size(20.dp))
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun RecognizedCard(
    label: String,
    text: String,
    loading: Boolean,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp),
        ) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
            } else {
                Box(modifier = Modifier.size(20.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(text = text, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

private fun TryItResult.toStatus(onSuccess: () -> Unit): TryItStatus = when (this) {
    TryItResult.Success -> {
        onSuccess()
        TryItStatus.Success
    }

    is TryItResult.Failed -> TryItStatus.Failed(reason)
    TryItResult.NoAccessibility -> TryItStatus.NoAccessibility
    TryItResult.NoMicPermission -> TryItStatus.NoMicPermission
    TryItResult.NoModels -> TryItStatus.NoModels
}

private sealed interface TryItStatus {
    data object Idle : TryItStatus
    data object Listening : TryItStatus
    data class ListeningPartial(val text: String) : TryItStatus
    data class Recognized(val text: String) : TryItStatus
    data object Planning : TryItStatus
    data object Executing : TryItStatus
    data object Success : TryItStatus
    data object NoModels : TryItStatus
    data object NoMicPermission : TryItStatus
    data object NoAccessibility : TryItStatus
    data class Failed(val reason: String) : TryItStatus
}
