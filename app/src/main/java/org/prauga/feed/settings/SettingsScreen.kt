// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prauga.pvot.designsystem.components.PvotSegmentedControl
import com.prauga.pvot.designsystem.components.PvotSubScreen
import com.prauga.pvot.designsystem.components.button.PvotIconButton
import com.prauga.pvot.designsystem.components.button.PvotIconButtonDefaults
import com.prauga.pvot.designsystem.components.list.PvotListGroup
import com.prauga.pvot.designsystem.components.list.PvotListRow
import com.prauga.pvot.designsystem.components.list.PvotPreferenceRow
import com.prauga.pvot.designsystem.components.list.PvotSwitchRow
import com.prauga.pvot.designsystem.components.textfield.PvotTextField
import com.prauga.pvot.designsystem.theme.PvotSpacing
import org.prauga.feed.BuildConfig
import org.prauga.feed.R
import org.prauga.feed.common.openLink

internal const val CONTACT_MAIL = "mailto:developer@prauga.com"

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onOpenSources: () -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsLayout(state, viewModel::onEvent, onOpenSources, onOpenAbout, onBack)
}

@Composable
private fun SettingsLayout(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    onOpenSources: () -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    PvotSubScreen(
        stringResource(R.string.settings),
        onBack,
        modifier = Modifier.imePadding(),
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.L),
    ) {
        item(key = "reading") { ReadingGroup(state, onEvent, onOpenSources) }
        item(key = "muted") { MutedWordsGroup(state, onEvent) }
        item(key = "about") {
            PvotListGroup {
                item {
                    PvotPreferenceRow(
                        stringResource(R.string.about),
                        onClick = onOpenAbout,
                        value = BuildConfig.VERSION_NAME,
                        icon = { Icon(painterResource(R.drawable.ic_info), null) },
                    )
                }
                item {
                    PvotPreferenceRow(
                        stringResource(R.string.contact_title),
                        onClick = { openLink(context, CONTACT_MAIL) },
                        summary = stringResource(R.string.contact_email_address),
                        icon = { Icon(painterResource(R.drawable.ic_mail), null) },
                        showChevron = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadingGroup(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    onOpenSources: () -> Unit,
) {
    PvotListGroup(title = stringResource(R.string.settings_reading)) {
        item {
            Column(
                Modifier.padding(PvotSpacing.L),
                verticalArrangement = Arrangement.spacedBy(PvotSpacing.M),
            ) {
                Text(
                    stringResource(R.string.settings_text_size),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                PvotSegmentedControl(
                    options =
                        listOf(
                            stringResource(R.string.settings_text_small),
                            stringResource(R.string.settings_text_default),
                            stringResource(R.string.settings_text_large),
                        ),
                    selectedIndex = state.textSize,
                    onSelect = { onEvent(SettingsEvent.ChooseTextSize(it)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        item {
            PvotSwitchRow(
                title = stringResource(R.string.settings_refresh),
                summary = stringResource(R.string.settings_refresh_summary),
                checked = state.backgroundRefresh,
                onCheckedChange = { onEvent(SettingsEvent.SetBackgroundRefresh(it)) },
                icon = { Icon(painterResource(R.drawable.ic_refresh), null) },
            )
        }
        item {
            PvotPreferenceRow(
                stringResource(R.string.settings_sources),
                onClick = onOpenSources,
                icon = { Icon(painterResource(R.drawable.ic_rss), null) },
            )
        }
    }
}

@Composable
private fun MutedWordsGroup(state: SettingsUiState, onEvent: (SettingsEvent) -> Unit) {
    var word by rememberSaveable { mutableStateOf("") }
    val mute = {
        if (word.isNotBlank()) onEvent(SettingsEvent.Mute(word))
        word = ""
    }
    PvotListGroup(title = stringResource(R.string.settings_muted_words)) {
        item {
            Column(
                Modifier.padding(PvotSpacing.L),
                verticalArrangement = Arrangement.spacedBy(PvotSpacing.M),
            ) {
                Text(
                    stringResource(R.string.settings_muted_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                PvotTextField(
                    value = word,
                    onValueChange = { word = it },
                    placeholder = stringResource(R.string.settings_mute_hint),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { mute() }),
                    trailingIcon = {
                        PvotIconButton(
                            painterResource(R.drawable.ic_plus),
                            stringResource(R.string.settings_mute),
                            mute,
                            enabled = word.isNotBlank(),
                            colors = PvotIconButtonDefaults.plainColors(),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        state.mutedWords.forEach { w ->
            item {
                PvotListRow(
                    title = w,
                    trailing = {
                        PvotIconButton(
                            painterResource(R.drawable.ic_close),
                            stringResource(R.string.settings_unmute, w),
                            { onEvent(SettingsEvent.Unmute(w)) },
                            colors = PvotIconButtonDefaults.plainColors(),
                        )
                    },
                )
            }
        }
    }
}
