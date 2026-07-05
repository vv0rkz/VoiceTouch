@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.voicetouch.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.voiceagent.domain.model.AppLanguage
import com.voiceagent.domain.model.ModelDescriptor
import com.voiceagent.domain.model.ModelStatus
import com.voiceagent.domain.model.RoutingMode
import com.voicetouch.core.ui.AppShapes
import com.voicetouch.core.ui.components.ListItem
import com.voicetouch.core.ui.components.PrimaryButton
import com.voicetouch.core.ui.components.ScreenScaffold
import com.voicetouch.core.ui.components.SecondaryButton
import com.voicetouch.core.ui.components.SectionHeader

@Composable
fun SettingsRoute(viewModel: SettingsViewModel) {
    val state by viewModel.state.collectAsState()
    SettingsScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun SettingsScreen(
    state: SettingsState,
    onIntent: (SettingsIntent) -> Unit,
) {
    var sheet by remember { mutableStateOf<SettingsSheet?>(null) }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { _ ->
        // TODO(phase2): Map picked file to selected model descriptor and call ModelRepository.importFrom.
    }

    ScreenScaffold(
        title = stringResource(R.string.settings_screen_title),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 16.dp),
    ) {
        item { SectionHeader(title = stringResource(R.string.settings_language_title)) }
        item {
            ListItem(
                headline = stringResource(R.string.settings_language_row),
                supporting = if (state.language == AppLanguage.Ru) stringResource(R.string.settings_lang_ru) else stringResource(R.string.settings_lang_en),
                trailing = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) },
                onClick = { sheet = SettingsSheet.Language },
            )
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
        item { SectionHeader(title = stringResource(R.string.settings_voice_title)) }
        item {
            ListItem(
                headline = stringResource(R.string.settings_agent_mode_row),
                supporting = when (state.preferredRouterMode) {
                    null -> stringResource(R.string.settings_router_auto)
                    RoutingMode.Simple -> stringResource(R.string.settings_router_fast)
                    RoutingMode.Agentic -> stringResource(R.string.settings_router_agentic)
                    is RoutingMode.Forced -> stringResource(R.string.settings_router_auto)
                },
                trailing = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) },
                onClick = { sheet = SettingsSheet.RouterMode },
            )
        }
        item {
            ListItem(
                headline = stringResource(R.string.settings_asr_row),
                supporting = state.availableRecognizers.firstOrNull { it.id == state.activeSpeechRecognizerId }?.displayName
                    ?: stringResource(R.string.settings_unknown),
                trailing = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) },
                onClick = { sheet = SettingsSheet.Recognizer },
            )
        }
        item {
            ListItem(
                headline = stringResource(R.string.settings_prefer_offline),
                trailing = {
                    Switch(
                        checked = state.preferOfflineStt,
                        onCheckedChange = { onIntent(SettingsIntent.TogglePreferOffline(it)) },
                    )
                },
                showDivider = false,
            )
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
        item { SectionHeader(title = stringResource(R.string.settings_models_title)) }
        items(state.modelDescriptors, key = { it.id }) { descriptor ->
            val status = state.models[descriptor.id] ?: ModelStatus.NotInstalled
            ModelRow(
                descriptor = descriptor,
                status = status,
                onDownload = { onIntent(SettingsIntent.DownloadModel(descriptor.id)) },
                onCancel = { onIntent(SettingsIntent.CancelModelDownload(descriptor.id)) },
                modifier = Modifier.padding(vertical = 6.dp),
            )
        }
        item {
            SecondaryButton(
                text = stringResource(R.string.settings_import_file),
                onClick = { importer.launch(arrayOf("*/*")) },
            )
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
        item { SectionHeader(title = stringResource(R.string.settings_performance_title)) }
        item {
            ListItem(
                headline = stringResource(R.string.settings_gpu_title),
                supporting = stringResource(R.string.settings_gpu_hint),
                trailing = {
                    Switch(
                        checked = state.useGpu,
                        onCheckedChange = { onIntent(SettingsIntent.ToggleGpu(it)) },
                    )
                },
                showDivider = false,
            )
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
        item { SectionHeader(title = stringResource(R.string.settings_accessibility_title)) }
        item {
            ListItem(
                headline = stringResource(R.string.settings_status_title),
                supporting = if (state.accessibilityEnabled) {
                    stringResource(R.string.settings_enabled)
                } else {
                    stringResource(R.string.settings_disabled)
                },
                trailing = {
                    if (state.accessibilityEnabled) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                        )
                    } else {
                        SecondaryButton(
                            text = stringResource(R.string.settings_enable),
                            onClick = { onIntent(SettingsIntent.OpenAccessibilitySettings) },
                            modifier = Modifier.fillMaxWidth(0.4f),
                        )
                    }
                },
                showDivider = false,
            )
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
        item { SectionHeader(title = stringResource(R.string.settings_about_title)) }
        item {
            ListItem(
                headline = stringResource(R.string.settings_version_title),
                supporting = BuildConfig.VERSION_NAME,
            )
            ListItem(
                headline = stringResource(R.string.settings_privacy_title),
                trailing = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) },
                onClick = {},
            )
            if (BuildConfig.DEBUG) {
                ListItem(
                    headline = stringResource(R.string.settings_reset_onboarding),
                    supporting = stringResource(R.string.settings_reset_onboarding_hint),
                    onClick = { onIntent(SettingsIntent.ResetOnboarding) },
                    showDivider = false,
                )
            }
        }
    }

    if (sheet != null) {
        ModalBottomSheet(onDismissRequest = { sheet = null }) {
            when (sheet) {
                SettingsSheet.Language -> {
                    SettingsSheetContent(
                        title = stringResource(R.string.settings_language_title),
                        options = listOf(
                            SheetOption(
                                id = "ru",
                                title = stringResource(R.string.settings_lang_ru),
                                selected = state.language == AppLanguage.Ru,
                            ) {
                                onIntent(SettingsIntent.SetLanguage(AppLanguage.Ru))
                                sheet = null
                            },
                            SheetOption(
                                id = "en",
                                title = stringResource(R.string.settings_lang_en),
                                selected = state.language == AppLanguage.En,
                            ) {
                                onIntent(SettingsIntent.SetLanguage(AppLanguage.En))
                                sheet = null
                            },
                        ),
                    )
                }
                SettingsSheet.RouterMode -> {
                    SettingsSheetContent(
                        title = stringResource(R.string.settings_router_title),
                        options = listOf(
                            SheetOption("auto", stringResource(R.string.settings_router_auto), state.preferredRouterMode == null) {
                                onIntent(SettingsIntent.SetRouterMode(null))
                                sheet = null
                            },
                            SheetOption("simple", stringResource(R.string.settings_router_fast), state.preferredRouterMode == RoutingMode.Simple) {
                                onIntent(SettingsIntent.SetRouterMode(RoutingMode.Simple))
                                sheet = null
                            },
                            SheetOption("agentic", stringResource(R.string.settings_router_agentic), state.preferredRouterMode == RoutingMode.Agentic) {
                                onIntent(SettingsIntent.SetRouterMode(RoutingMode.Agentic))
                                sheet = null
                            },
                        ),
                    )
                }
                SettingsSheet.Recognizer -> {
                    SettingsSheetContent(
                        title = stringResource(R.string.settings_asr_title),
                        options = state.availableRecognizers.map { recognizer ->
                            SheetOption(
                                id = recognizer.id,
                                title = recognizer.displayName,
                                selected = recognizer.id == state.activeSpeechRecognizerId,
                            ) {
                                onIntent(SettingsIntent.SetRecognizer(recognizer.id))
                                sheet = null
                            }
                        },
                    )
                }
                null -> Unit
            }
        }
    }
}

@Composable
private fun SettingsSheetContent(
    title: String,
    options: List<SheetOption>,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        Spacer(modifier = Modifier.height(16.dp))
        options.forEach { option ->
            RadioButtonRow(
                title = option.title,
                subtitle = option.subtitle,
                selected = option.selected,
                onClick = option.onClick,
            )
        }
    }
}

@Composable
private fun RadioButtonRow(
    title: String,
    subtitle: String? = null,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ModelRow(
    descriptor: ModelDescriptor,
    status: ModelStatus,
    onDownload: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.compose.material3.Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = AppShapes.medium,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(20.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(descriptor.displayName, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(R.string.settings_model_size_mb, descriptor.expectedSizeBytes / 1_000_000),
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
                ModelStatus.NotInstalled -> SecondaryButton(
                    text = stringResource(R.string.settings_download),
                    onClick = onDownload,
                    modifier = Modifier.fillMaxWidth(0.36f),
                )
                is ModelStatus.Downloading -> Column(
                    horizontalAlignment = androidx.compose.ui.Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.widthIn(min = 132.dp, max = 168.dp),
                ) {
                    Text(
                        text = "${(status.progress * 100).toInt()}%",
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
                        Text(stringResource(R.string.settings_cancel))
                    }
                }
                is ModelStatus.Installed -> Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                )
                is ModelStatus.Failed -> {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                        TextButton(onClick = onDownload) {
                            Text(stringResource(R.string.settings_retry))
                        }
                    }
                }
            }
        }
    }
}

private sealed interface SettingsSheet {
    data object Language : SettingsSheet
    data object RouterMode : SettingsSheet
    data object Recognizer : SettingsSheet
}

private data class SheetOption(
    val id: String,
    val title: String,
    val selected: Boolean,
    val subtitle: String? = null,
    val onClick: () -> Unit,
)
