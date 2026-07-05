@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.voiceagent.feature.onboarding.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.voiceagent.feature.onboarding.R
import com.voicetouch.core.ui.LocalSpacing
import com.voicetouch.core.ui.components.GhostButton
import com.voicetouch.core.ui.components.PrimaryButton
import com.voicetouch.core.ui.components.Stepper

public data class CtaSpec(
    val text: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val loading: Boolean = false,
)

@Composable
public fun OnboardingScaffold(
    stepIndex: Int,
    totalSteps: Int = 6,
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    onSkip: (() -> Unit)? = null,
    primaryCta: CtaSpec,
    secondaryCta: CtaSpec? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = LocalSpacing.current
    Surface(
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier
            .fillMaxSize(),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()),
            ) {
                if (onBack != null || onSkip != null) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(horizontal = spacing.md),
                    ) {
                        if (onBack != null) {
                            TextButton(
                                onClick = onBack,
                                modifier = Modifier.size(56.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.onboarding_back),
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.size(56.dp))
                        }
                        if (onSkip != null) {
                            TextButton(onClick = onSkip) {
                                Text(text = stringResource(R.string.onboarding_skip))
                            }
                        } else {
                            Spacer(modifier = Modifier.size(56.dp))
                        }
                    }
                }
                Stepper(
                    currentStep = stepIndex + 1,
                    totalSteps = totalSteps,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.lg)
                        .widthIn(max = 720.dp),
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .padding(horizontal = spacing.lg)
                        .padding(top = spacing.lg),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.displayMedium,
                        maxLines = 2,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.semantics { heading() },
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .widthIn(max = 720.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = spacing.lg)
                        .padding(top = spacing.xl, bottom = 144.dp),
                    content = content,
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = spacing.lg, vertical = spacing.lg)
                    .padding(bottom = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()),
            ) {
                PrimaryButton(
                    text = primaryCta.text,
                    onClick = primaryCta.onClick,
                    enabled = primaryCta.enabled,
                    loading = primaryCta.loading,
                )
                if (secondaryCta != null) {
                    GhostButton(
                        text = secondaryCta.text,
                        onClick = secondaryCta.onClick,
                        enabled = secondaryCta.enabled,
                    )
                }
            }
        }
    }
}
