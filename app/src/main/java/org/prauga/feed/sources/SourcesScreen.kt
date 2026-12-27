// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.sources

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prauga.pvot.designsystem.components.PvotSubScreen
import com.prauga.pvot.designsystem.components.PvotSwitch
import com.prauga.pvot.designsystem.components.button.PvotButton
import com.prauga.pvot.designsystem.components.button.PvotButtonStyle
import com.prauga.pvot.designsystem.components.button.PvotIconButton
import com.prauga.pvot.designsystem.components.button.PvotIconButtonDefaults
import com.prauga.pvot.designsystem.components.list.PvotListGroup
import com.prauga.pvot.designsystem.components.list.PvotListRow
import com.prauga.pvot.designsystem.components.textfield.PvotTextField
import com.prauga.pvot.designsystem.theme.PvotSpacing
import kotlinx.coroutines.launch
import org.prauga.feed.R
import org.prauga.feed.common.SourceIcon
import org.prauga.feed.common.timeAgo
import org.prauga.feed.core.data.AddResult
import org.prauga.feed.core.model.Source
import org.prauga.feed.core.model.SourceError
import org.prauga.feed.core.model.SourceKind
import org.prauga.feed.setup.label

@Composable
fun SourcesScreen(
    viewModel: SourcesViewModel,
    initialLink: String?,
    onChooseTopics: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val onEvent = viewModel::onEvent
    var link by rememberSaveable { mutableStateOf(initialLink.orEmpty()) }

    LaunchedEffect(initialLink) {
        if (!initialLink.isNullOrBlank()) onEvent(SourcesEvent.Shared(initialLink))
    }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                SourcesEffect.ClearLink -> link = ""
            }
        }
    }
    val importer =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) onEvent(SourcesEvent.Import(uri.toString()))
        }
    val exporter =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(OPML_TYPE)) { uri
            ->
            if (uri != null) onEvent(SourcesEvent.Export(uri.toString()))
        }

    PvotSubScreen(
        stringResource(R.string.sources),
        onBack,
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.L),
    ) {
        item(key = "add") {
            AddField(link, { link = it }, state, onAdd = { onEvent(SourcesEvent.Add(link)) })
        }
        item(key = "actions") {
            Row(horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S)) {
                PvotButton(
                    stringResource(R.string.sources_import),
                    onClick = { importer.launch(arrayOf("*/*")) },
                    style = PvotButtonStyle.Tonal,
                    icon = painterResource(R.drawable.ic_download),
                )
                PvotButton(
                    stringResource(R.string.sources_export),
                    onClick = { exporter.launch(EXPORT_NAME) },
                    style = PvotButtonStyle.Tonal,
                    icon = painterResource(R.drawable.ic_upload),
                )
            }
        }
        if (state.mine.isNotEmpty()) {
            item(key = "mine") {
                PvotListGroup(title = stringResource(R.string.sources_yours)) {
                    state.mine.forEach { source ->
                        item { SourceRow(source, onEvent, removable = true) }
                    }
                }
            }
        }
        item(key = "starter") {
            PvotListGroup(title = stringResource(R.string.sources_starter)) {
                item {
                    PvotListRow(
                        title = stringResource(R.string.sources_choose_topics),
                        leading = { Icon(painterResource(R.drawable.ic_world), null) },
                        onClick = onChooseTopics,
                    )
                }
                state.starter.forEach { source ->
                    item { SourceRow(source, onEvent, removable = false) }
                }
            }
        }
    }
}

@Composable
private fun AddField(
    link: String,
    onLinkChange: (String) -> Unit,
    state: SourcesUiState,
    onAdd: () -> Unit,
) {
    PvotTextField(
        value = link,
        onValueChange = onLinkChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = stringResource(R.string.sources_add_hint),
        supportingText =
            if (state.adding) stringResource(R.string.sources_adding)
            else state.notice?.let { noticeText(it) } ?: stringResource(R.string.sources_add_help),
        singleLine = true,
        keyboardOptions =
            KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onAdd() }),
        trailingIcon = {
            PvotIconButton(
                painterResource(R.drawable.ic_plus),
                stringResource(R.string.sources_add),
                onAdd,
                enabled = link.isNotBlank() && !state.adding,
                colors = PvotIconButtonDefaults.plainColors(),
            )
        },
    )
}

@Composable
private fun noticeText(notice: SourcesNotice): String =
    when (notice) {
        is SourcesNotice.Added ->
            when (val r = notice.result) {
                is AddResult.Added -> stringResource(R.string.sources_added, r.source.title)
                is AddResult.AlreadyAdded ->
                    stringResource(R.string.sources_already, r.source.title)
                AddResult.NotALink -> stringResource(R.string.sources_not_link)
                AddResult.NoFeed -> stringResource(R.string.sources_no_feed)
                is AddResult.Unreachable -> stringResource(R.string.sources_unreachable, r.reason)
            }
        is SourcesNotice.Imported ->
            pluralStringResource(R.plurals.sources_imported, notice.count, notice.count)
        SourcesNotice.ImportFailed -> stringResource(R.string.sources_import_failed)
        SourcesNotice.Exported -> stringResource(R.string.sources_exported)
        SourcesNotice.ExportFailed -> stringResource(R.string.sources_export_failed)
    }

@Composable
private fun SourceRow(source: Source, onEvent: (SourcesEvent) -> Unit, removable: Boolean) {
    PvotListRow(
        title = source.title,
        supportingText = sourceDetail(source),
        leading = { SourceIcon(source, size = ROW_ICON) },
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PvotSwitch(
                    checked = !source.muted,
                    onCheckedChange = { onEvent(SourcesEvent.SetShown(source, it)) },
                )
                if (removable) {
                    PvotIconButton(
                        painterResource(R.drawable.ic_trash),
                        stringResource(R.string.sources_remove, source.title),
                        { onEvent(SourcesEvent.Remove(source)) },
                        colors = PvotIconButtonDefaults.plainColors(),
                    )
                }
            }
        },
    )
}

/** Region, topic and kind, then how the last fetch went. */
@Composable
private fun sourceDetail(source: Source): String {
    val parts =
        listOfNotNull(
            source.region?.let { stringResource(it.label) },
            source.topic?.let { stringResource(it.label) },
            kindLabel(source.kind),
            sourceStatus(source),
        )
    return parts.joinToString(stringResource(R.string.meta_separator))
}

@Composable
private fun kindLabel(kind: SourceKind): String? =
    when (kind) {
        SourceKind.YOUTUBE -> stringResource(R.string.kind_youtube)
        SourceKind.REDDIT -> stringResource(R.string.kind_reddit)
        SourceKind.MASTODON -> stringResource(R.string.kind_mastodon)
        SourceKind.BLUESKY -> stringResource(R.string.kind_bluesky)
        SourceKind.LIST -> stringResource(R.string.kind_list)
        SourceKind.WEB -> null
    }

@Composable
private fun sourceStatus(source: Source): String {
    val error = source.lastError
    val success = source.lastSuccessAt
    return when {
        source.muted -> stringResource(R.string.sources_hidden)
        error != null -> stringResource(R.string.sources_failing, errorText(error))
        success != null -> stringResource(R.string.sources_updated, timeAgo(success))
        else -> stringResource(R.string.sources_waiting)
    }
}

@Composable
private fun errorText(error: SourceError): String =
    when (error) {
        SourceError.Offline -> stringResource(R.string.source_error_offline)
        SourceError.NotAFeed -> stringResource(R.string.source_error_not_feed)
        is SourceError.Http -> stringResource(R.string.source_error_http, error.status)
    }

private const val OPML_TYPE = "text/x-opml"
private const val EXPORT_NAME = "pvot-feed.opml"
private val ROW_ICON = 28.dp
