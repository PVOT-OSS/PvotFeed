// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.feed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prauga.pvot.coreui.PvotEmptyContent
import com.prauga.pvot.coreui.PvotErrorContent
import com.prauga.pvot.designsystem.components.PvotBottomSheet
import com.prauga.pvot.designsystem.components.PvotCard
import com.prauga.pvot.designsystem.components.PvotDialog
import com.prauga.pvot.designsystem.components.PvotDialogAction
import com.prauga.pvot.designsystem.components.PvotDialogActionStyle
import com.prauga.pvot.designsystem.components.PvotScreenScaffold
import com.prauga.pvot.designsystem.components.PvotSheetItem
import com.prauga.pvot.designsystem.components.PvotSkeleton
import com.prauga.pvot.designsystem.components.PvotSnackbarHost
import com.prauga.pvot.designsystem.components.textfield.PvotTextField
import com.prauga.pvot.designsystem.motion.pvotReveal
import com.prauga.pvot.designsystem.navigation.PvotTopBar
import com.prauga.pvot.designsystem.navigation.PvotTopBarAction
import com.prauga.pvot.designsystem.navigation.rememberPvotTopBarCompact
import com.prauga.pvot.designsystem.theme.PvotSpacing
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.prauga.feed.R
import org.prauga.feed.common.SourceIcon
import org.prauga.feed.common.openLink
import org.prauga.feed.common.shareLink
import org.prauga.feed.common.timeAgo
import org.prauga.feed.core.model.Story

@Composable
fun FeedScreen(
    viewModel: FeedViewModel,
    onOpenStory: (Story) -> Unit,
    onOpenSources: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLists: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val onEvent = viewModel::onEvent
    val listState = rememberLazyListState()
    val snackbar = remember { SnackbarHostState() }
    val resources = LocalResources.current

    LifecycleStartEffect(viewModel) {
        onEvent(FeedEvent.Opened)
        onStopOrDispose {}
    }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is FeedEffect.SourceHidden ->
                    launch {
                        val result =
                            snackbar.showSnackbar(
                                resources.getString(R.string.source_hidden, effect.source.title),
                                actionLabel = resources.getString(R.string.undo),
                                duration = SnackbarDuration.Short,
                            )
                        if (result == SnackbarResult.ActionPerformed)
                            onEvent(FeedEvent.UnhideSource(effect.source))
                    }
                FeedEffect.ScrollToTop -> launch { listState.animateScrollToItem(0) }
            }
        }
    }
    TrackSeen(listState, state, onEvent)

    FeedLayout(
        state = state,
        onEvent = onEvent,
        listState = listState,
        snackbar = snackbar,
        actions = FeedActions(onOpenStory, onOpenSources, onOpenSettings, onOpenLists),
    )
}

/** Where the feed leads; kept together so the layout takes one parameter for them. */
private class FeedActions(
    val openStory: (Story) -> Unit,
    val openSources: () -> Unit,
    val openSettings: () -> Unit,
    val openLists: () -> Unit,
)

/** Stories scrolled past count as seen; reaching the end means everything was seen. */
@Composable
private fun TrackSeen(
    listState: LazyListState,
    state: FeedUiState,
    onEvent: (FeedEvent) -> Unit,
) {
    val current by rememberUpdatedState(state.stories)
    LaunchedEffect(listState) {
        snapshotFlow {
            listState.firstVisibleItemIndex to
                listState.layoutInfo.visibleItemsInfo.lastOrNull()?.key
        }
            .distinctUntilChanged()
            .collect { (first, lastKey) ->
                if (first > 1) onEvent(FeedEvent.StartedReading)
                val passed = current.take((first - STORY_OFFSET).coerceAtLeast(0))
                if (passed.isNotEmpty()) onEvent(FeedEvent.Seen(passed))
                if (lastKey == CAUGHT_UP && current.isNotEmpty()) onEvent(FeedEvent.Seen(current))
            }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeedLayout(
    state: FeedUiState,
    onEvent: (FeedEvent) -> Unit,
    listState: LazyListState,
    snackbar: SnackbarHostState,
    actions: FeedActions,
    modifier: Modifier = Modifier,
) {
    var menuFor by rememberSaveable { mutableStateOf<Long?>(null) }
    var muting by rememberSaveable { mutableStateOf(false) }
    val compact = rememberPvotTopBarCompact(listState)

    PvotScreenScaffold(
        modifier = modifier,
        topBar = {
            PvotTopBar(stringResource(R.string.app_name), compact = compact) {
                PvotTopBarAction(
                    painterResource(R.drawable.ic_rss),
                    stringResource(R.string.sources),
                    actions.openSources,
                )
                PvotTopBarAction(
                    painterResource(R.drawable.ic_settings),
                    stringResource(R.string.settings),
                    actions.openSettings,
                )
            }
        },
        snackbarHost = { PvotSnackbarHost(snackbar) },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.pulling,
            onRefresh = { onEvent(FeedEvent.Pull) },
            modifier = Modifier.fillMaxSize(),
        ) {
            FeedList(state, onEvent, listState, padding.calculateTopPadding(), actions) {
                menuFor = it.id
            }
            AnimatedVisibility(
                visible = state.newCount > 0,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically(),
                modifier =
                    Modifier.align(Alignment.TopCenter)
                        .padding(top = padding.calculateTopPadding() + PvotSpacing.S),
            ) {
                NewStoriesPill(state.newCount, onClick = { onEvent(FeedEvent.ShowNew) })
            }
        }
    }

    StoryMenu(
        story = menuFor?.let { id -> (state.stories + state.earlier).firstOrNull { it.id == id } },
        onDismiss = { menuFor = null },
        onEvent = onEvent,
        onMuteWord = {
            menuFor = null
            muting = true
        },
    )
    MuteWordDialog(
        visible = muting,
        onMute = {
            onEvent(FeedEvent.MuteWord(it))
            muting = false
        },
        onDismiss = { muting = false },
    )
}

@Composable
private fun FeedList(
    state: FeedUiState,
    onEvent: (FeedEvent) -> Unit,
    listState: LazyListState,
    top: Dp,
    actions: FeedActions,
    onMenu: (Story) -> Unit,
) {
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        state = listState,
        contentPadding =
            PaddingValues(
                start = PvotSpacing.L,
                end = PvotSpacing.L,
                top = top + PvotSpacing.XS,
                bottom = bottom + PvotSpacing.L,
            ),
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.M),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = HEADER) { FeedHeader(state, onEvent, actions.openSources) }
        state.listsUnread?.let { unread ->
            item(key = LISTS) { ListsCard(unread, actions.openLists) }
        }
        when {
            !state.hasSources ->
                item(key = EMPTY) {
                    PvotEmptyContent(
                        message = stringResource(R.string.feed_no_sources),
                        icon = { Icon(painterResource(R.drawable.ic_rss), null) },
                        actionLabel = stringResource(R.string.feed_add_sources),
                        onAction = actions.openSources,
                        modifier = Modifier.fillMaxWidth().padding(top = EMPTY_TOP),
                    )
                }
            state.stories.isEmpty() && (state.refresh.running || !state.loaded) ->
                items(SKELETONS) { i -> SkeletonCard(lead = i == 0) }
            state.stories.isEmpty() && state.earlier.isEmpty() ->
                item(key = EMPTY) { NothingYet(state.allFailed) { onEvent(FeedEvent.Retry) } }
            else -> stories(state, onEvent, actions.openStory, onMenu)
        }
    }
}

private fun LazyListScope.stories(
    state: FeedUiState,
    onEvent: (FeedEvent) -> Unit,
    onOpen: (Story) -> Unit,
    onMenu: (Story) -> Unit,
) {
    itemsIndexed(state.stories, key = { _, s -> s.id }) { index, story ->
        val modifier = Modifier.animateItem().pvotReveal(index)
        if (index == 0 && story.imageUrl != null)
            LeadStoryCard(story, { onOpen(story) }, { onMenu(story) }, modifier)
        else StoryCard(story, { onOpen(story) }, { onMenu(story) }, modifier)
    }
    item(key = CAUGHT_UP) {
        CaughtUpCard(
            updatedAgo = state.lastRefresh?.let { timeAgo(it) } ?: "",
            showEarlier = state.showEarlier,
            hasEarlier = state.earlier.isNotEmpty(),
            onToggleEarlier = { onEvent(FeedEvent.ToggleEarlier) },
        )
    }
    if (state.showEarlier) {
        itemsIndexed(state.earlier, key = { _, s -> "e${s.id}" }) { _, story ->
            StoryCard(
                story,
                { onOpen(story) },
                { onMenu(story) },
                Modifier.animateItem(),
                dimmed = true,
            )
        }
    }
}

/** No stories at all: either nothing reached the phone, or the sources are quiet. */
@Composable
private fun NothingYet(failed: Boolean, onRetry: () -> Unit) {
    if (failed) {
        PvotErrorContent(
            title = stringResource(R.string.feed_failed_title),
            message = stringResource(R.string.feed_failed_detail),
            onRetry = onRetry,
            modifier = Modifier.fillMaxWidth().padding(top = EMPTY_TOP),
        )
    } else {
        PvotEmptyContent(
            message = stringResource(R.string.feed_quiet),
            icon = { Icon(painterResource(R.drawable.ic_circle_check), null) },
            actionLabel = stringResource(R.string.feed_retry),
            onAction = onRetry,
            modifier = Modifier.fillMaxWidth().padding(top = EMPTY_TOP),
        )
    }
}

@Composable
private fun StoryMenu(
    story: Story?,
    onDismiss: () -> Unit,
    onEvent: (FeedEvent) -> Unit,
    onMuteWord: () -> Unit,
) {
    val context = LocalContext.current
    PvotBottomSheet(
        visible = story != null,
        onDismissRequest = onDismiss,
        title = story?.lead?.article?.title,
    ) {
        if (story == null) return@PvotBottomSheet
        story.outlets.forEach { source ->
            PvotSheetItem(
                stringResource(R.string.story_hide_source, source.title),
                onClick = {
                    onDismiss()
                    onEvent(FeedEvent.HideSource(source))
                },
                icon = { SourceIcon(source, size = MENU_ICON) },
            )
        }
        PvotSheetItem(
            stringResource(R.string.story_mute_word),
            onClick = onMuteWord,
            icon = { Icon(painterResource(R.drawable.ic_ban), null) },
        )
        PvotSheetItem(
            stringResource(R.string.story_share),
            onClick = {
                onDismiss()
                shareLink(context, story.lead.article.title, story.lead.article.url)
            },
            icon = { Icon(painterResource(R.drawable.ic_share), null) },
        )
        PvotSheetItem(
            stringResource(R.string.story_open_original),
            onClick = {
                onDismiss()
                openLink(context, story.lead.article.url)
            },
            icon = { Icon(painterResource(R.drawable.ic_external), null) },
        )
    }
}

@Composable
private fun MuteWordDialog(visible: Boolean, onMute: (String) -> Unit, onDismiss: () -> Unit) {
    var word by rememberSaveable { mutableStateOf("") }
    val mute = {
        onMute(word)
        word = ""
    }
    PvotDialog(
        visible = visible,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.story_mute_word),
        message = stringResource(R.string.settings_muted_empty),
        content = {
            PvotTextField(
                value = word,
                onValueChange = { word = it },
                placeholder = stringResource(R.string.settings_mute_hint),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (word.isNotBlank()) mute() }),
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        PvotDialogAction(
            stringResource(R.string.settings_mute),
            onClick = mute,
            style = PvotDialogActionStyle.Primary,
            enabled = word.isNotBlank(),
        )
        PvotDialogAction(stringResource(android.R.string.cancel), onClick = onDismiss)
    }
}

@Composable
private fun ListsCard(unread: Int, onClick: () -> Unit) {
    PvotCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            Modifier.padding(horizontal = PvotSpacing.L, vertical = PvotSpacing.M),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PvotSpacing.M),
        ) {
            Icon(
                painterResource(R.drawable.ic_mail),
                null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.lists_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    if (unread > 0)
                        pluralStringResource(R.plurals.lists_card_unread, unread, unread)
                    else stringResource(R.string.lists_card_quiet),
                    style = MaterialTheme.typography.bodySmall,
                    color =
                        if (unread > 0) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun NewStoriesPill(count: Int, onClick: () -> Unit) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shadowElevation = PILL_ELEVATION,
        modifier = Modifier.minimumInteractiveComponentSize().clickable(onClick = onClick),
    ) {
        Row(
            Modifier.padding(horizontal = PvotSpacing.L, vertical = PILL_VERTICAL),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S),
        ) {
            Icon(painterResource(R.drawable.ic_arrow_up), null, Modifier.size(PILL_ICON))
            Text(
                pluralStringResource(R.plurals.feed_new_stories, count, count),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun SkeletonCard(lead: Boolean) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PvotSpacing.S)) {
        if (lead) PvotSkeleton(Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        PvotSkeleton(Modifier.fillMaxWidth(0.4f).height(SKELETON_META))
        PvotSkeleton(Modifier.fillMaxWidth().height(SKELETON_LINE))
        PvotSkeleton(Modifier.fillMaxWidth(0.8f).height(SKELETON_LINE))
        Spacer(Modifier.height(PvotSpacing.S))
    }
}

private const val HEADER = "header"
private const val LISTS = "lists"
private const val EMPTY = "empty"
private const val CAUGHT_UP = "caught-up"
private const val SKELETONS = 5
private const val STORY_OFFSET = 1
private val EMPTY_TOP = 64.dp
private val MENU_ICON = 22.dp
private val PILL_ELEVATION = 6.dp
private val PILL_VERTICAL = 10.dp
private val PILL_ICON = 18.dp
private val SKELETON_META = 14.dp
private val SKELETON_LINE = 20.dp
