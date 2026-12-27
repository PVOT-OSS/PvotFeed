// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.feed

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.prauga.pvot.designsystem.components.PvotCard
import com.prauga.pvot.designsystem.components.button.PvotButton
import com.prauga.pvot.designsystem.components.button.PvotButtonStyle
import com.prauga.pvot.designsystem.components.progress.PvotLinearProgress
import com.prauga.pvot.designsystem.theme.PvotSpacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.prauga.feed.R

/** Today's date, then whatever the last refresh has to say: progress, or what it couldn't reach. */
@Composable
internal fun FeedHeader(
    state: FeedUiState,
    onEvent: (FeedEvent) -> Unit,
    onOpenSources: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember {
        val locale = Locale.getDefault()
        LocalDate.now()
            .format(
                DateTimeFormatter.ofPattern(
                    DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM"),
                    locale,
                )
            )
    }
    Column(
        modifier.fillMaxWidth().padding(vertical = PvotSpacing.XS),
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.S),
    ) {
        Text(
            today,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val refresh = state.refresh
        when {
            refresh.running && refresh.total > 0 -> {
                Text(
                    pluralStringResource(
                        R.plurals.feed_loading,
                        refresh.total,
                        refresh.done,
                        refresh.total,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                PvotLinearProgress(
                    progress = { refresh.done.toFloat() / refresh.total },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            state.allFailed && state.stories.isNotEmpty() -> OfflineNotice(onEvent)
            state.someFailed > 0 ->
                PvotButton(
                    pluralStringResource(
                        R.plurals.feed_some_failed,
                        state.someFailed,
                        state.someFailed,
                    ),
                    onClick = onOpenSources,
                    style = PvotButtonStyle.Text,
                )
        }
    }
}

/** Nothing could be fetched, but older stories are still on screen. */
@Composable
private fun OfflineNotice(onEvent: (FeedEvent) -> Unit) {
    PvotCard(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(start = PvotSpacing.L, end = PvotSpacing.S),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PvotSpacing.M),
        ) {
            Icon(
                painterResource(R.drawable.ic_world),
                null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(NOTICE_ICON),
            )
            Text(
                stringResource(R.string.feed_failed_title),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f).padding(vertical = PvotSpacing.M),
            )
            PvotButton(
                stringResource(R.string.feed_retry),
                onClick = { onEvent(FeedEvent.Retry) },
                style = PvotButtonStyle.Text,
            )
        }
    }
}

private val NOTICE_ICON = 20.dp
