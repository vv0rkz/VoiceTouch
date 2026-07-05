package com.voiceagent.feature.onboarding.steps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.voiceagent.domain.model.ModelDescriptor
import com.voiceagent.domain.model.ModelStatus
import com.voiceagent.feature.onboarding.OnboardingViewModel
import com.voiceagent.feature.onboarding.R
import com.voiceagent.feature.onboarding.components.CtaSpec
import com.voiceagent.feature.onboarding.components.OnboardingScaffold

@Composable
public fun ModelsStep(
    viewModel: OnboardingViewModel,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    OnboardingScaffold(
        stepIndex = 4,
        title = stringResource(R.string.onboarding_models_title),
        subtitle = stringResource(R.string.onboarding_models_subtitle),
        onBack = onBack,
        primaryCta = CtaSpec(text = stringResource(R.string.onboarding_continue), onClick = onNext),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            state.modelDescriptors.forEach { descriptor ->
                val status = state.models[descriptor.id] ?: ModelStatus.NotInstalled
                ModelRow(
                    descriptor = descriptor,
                    status = status,
                    onDownload = { viewModel.downloadModel(descriptor.id) },
                    onCancel = { viewModel.cancelModelDownload(descriptor.id) },
                )
            }
        }
    }
}

@Composable
public fun ModelRow(
    descriptor: ModelDescriptor,
    status: ModelStatus,
    onDownload: () -> Unit,
    onCancel: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = descriptor.displayName, style = MaterialTheme.typography.titleMedium)
                val sizeMb = descriptor.expectedSizeBytes / 1_000_000
                Text(
                    text = stringResource(R.string.onboarding_model_size_mb, sizeMb),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (status is ModelStatus.Failed) {
                    Text(
                        text = status.reason,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            when (status) {
                ModelStatus.NotInstalled -> {
                    CompactModelButton(
                        text = stringResource(R.string.onboarding_download),
                        onClick = onDownload,
                    )
                }

                is ModelStatus.Downloading -> {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.widthIn(min = 132.dp, max = 168.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.onboarding_progress_percent, (status.progress * 100).toInt()),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        LinearProgressIndicator(
                            progress = { status.progress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                        )
                        TextButton(onClick = onCancel) {
                            Text(stringResource(R.string.onboarding_cancel))
                        }
                    }
                }

                is ModelStatus.Installed -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                        )
                        Text(
                            text = stringResource(R.string.onboarding_ready),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }

                is ModelStatus.Failed -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                        TextButton(onClick = onDownload) {
                            Text(stringResource(R.string.onboarding_retry))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactModelButton(
    text: String,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .height(48.dp)
            .widthIn(min = 132.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
