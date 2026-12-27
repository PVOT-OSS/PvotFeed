// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.lists

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prauga.pvot.coreui.PvotEmptyContent
import com.prauga.pvot.designsystem.components.PvotCard
import com.prauga.pvot.designsystem.components.PvotSkeleton
import com.prauga.pvot.designsystem.components.PvotSubScreen
import com.prauga.pvot.designsystem.theme.PvotSpacing
import org.prauga.feed.R
import org.prauga.feed.common.Pill
import org.prauga.feed.common.timeAgo
import org.prauga.feed.core.model.MailThread

/** Every followed list's threads, newest activity first; unread ones stand out. */
@Composable
fun ListsScreen(
    viewModel: ListsViewModel,
    onOpenThread: (MailThread) -> Unit,
    onAddList: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ListsLayout(state, viewModel::onEvent, onOpenThread, onAddList, onBack)
}

@Composable
private fun ListsLayout(
    state: ListsUiState,
    onEvent: (ListsEvent) -> Unit,
    onOpenThread: (MailThread) -> Unit,
    onAddList: () -> Unit,
    onBack: () -> Unit,
) {
    PvotSubScreen(
        stringResource(R.string.lists_title),
        onBack,
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.M),
    ) {
        if (state.lists.size > 1) {
            item(key = "filter") { ListFilter(state, onEvent) }
        }
        when {
            !state.loaded -> items(SKELETONS) { ThreadSkeleton() }
            state.lists.isEmpty() ->
                item(key = "empty") {
                    PvotEmptyContent(
                        message = stringResource(R.string.lists_empty),
                        icon = { Icon(painterResource(R.drawable.ic_mail), null) },
                        actionLabel = stringResource(R.string.lists_add),
                        onAction = onAddList,
                        modifier = Modifier.fillMaxWidth().padding(top = EMPTY_TOP),
                    )
                }
            state.threads.isEmpty() ->
                item(key = "quiet") {
                    PvotEmptyContent(
                        message = stringResource(R.string.lists_no_threads),
                        icon = { Icon(painterResource(R.drawable.ic_mail), null) },
                        modifier = Modifier.fillMaxWidth().padding(top = EMPTY_TOP),
                    )
                }
            else ->
                items(state.threads, key = { it.key }) { thread ->
                    ThreadCard(thread, showList = state.lists.size > 1 && state.only == null) {
                        onOpenThread(thread)
                    }
                }
        }
    }
}

@Composable
private fun ListFilter(state: ListsUiState, onEvent: (ListsEvent) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S),
    ) {
        Pill(
            stringResource(R.string.lists_all),
            state.only == null,
            { onEvent(ListsEvent.Only(null)) },
        )
        state.lists.forEach { list ->
            Pill(
                list.title,
                state.only == list.id,
                { onEvent(ListsEvent.Only(if (state.only == list.id) null else list.id)) },
            )
        }
    }
}

@Composable
private fun ThreadSkeleton() {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PvotSpacing.S)) {
        PvotSkeleton(Modifier.fillMaxWidth(META_WIDTH).height(SKELETON_META))
        PvotSkeleton(Modifier.fillMaxWidth().height(SKELETON_LINE))
        PvotSkeleton(Modifier.fillMaxWidth(PEOPLE_WIDTH).height(SKELETON_META))
    }
}

@Composable
private fun ThreadCard(thread: MailThread, showList: Boolean, onClick: () -> Unit) {
    val unread = thread.unread > 0
    PvotCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (unread)
                    Box(
                        Modifier.size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                Tags(thread.tags, thread.parts)
                Text(
                    listOfNotNull(
                            if (showList) thread.list.title else null,
                            timeAgo(thread.lastActivity),
                        )
                        .joinToString(stringResource(R.string.meta_separator)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Text(
                thread.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (unread) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            ThreadPeople(thread)
        }
    }
}

@Composable
private fun ThreadPeople(thread: MailThread) {
    val unread = thread.unread > 0
    val counts =
        listOfNotNull(
            pluralStringResource(
                R.plurals.lists_messages,
                thread.messages.size,
                thread.messages.size,
            ),
            if (unread && thread.unread < thread.messages.size)
                pluralStringResource(R.plurals.lists_new, thread.unread, thread.unread)
            else null,
        )
    val separator = stringResource(R.string.meta_separator)
    val people =
        if (thread.people.size > MAX_PEOPLE)
            stringResource(
                R.string.lists_people_more,
                thread.people.take(MAX_PEOPLE).joinToString(", "),
                thread.people.size - MAX_PEOPLE,
            )
        else thread.people.joinToString(", ")
    Text(
        (listOf(people) + counts).joinToString(separator),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** "PATCH v2 · 3 patches" as small chips. */
@Composable
internal fun Tags(tags: List<String>, parts: Int?) {
    val words =
        tags.take(3) +
            listOfNotNull(parts?.let { pluralStringResource(R.plurals.lists_patches, it, it) })
    words.forEach { word ->
        Text(
            word,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier =
                Modifier.clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

private const val SKELETONS = 3
private const val MAX_PEOPLE = 3
private val EMPTY_TOP = 48.dp
private val SKELETON_META = 14.dp
private val SKELETON_LINE = 20.dp
private const val META_WIDTH = 0.3f
private const val PEOPLE_WIDTH = 0.6f
