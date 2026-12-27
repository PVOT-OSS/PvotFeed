// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.prauga.feed.core.data.FeedRepository
import org.prauga.feed.core.data.FeedSnapshot
import org.prauga.feed.core.data.ListsRepository
import org.prauga.feed.core.data.SourceRepository
import org.prauga.feed.core.model.Source
import org.prauga.feed.core.model.Story

/**
 * Keeps the list steady while someone reads: until they scroll, new stories flow straight in; after
 * that, stories on screen only update in place and new ones wait behind a "new stories" button.
 */
class FeedViewModel(
    private val feed: FeedRepository,
    private val sources: SourceRepository,
    private val lists: ListsRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(FeedUiState())
    val state: StateFlow<FeedUiState> = _state.asStateFlow()

    private val _effects = Channel<FeedEffect>(Channel.BUFFERED)
    val effects: Flow<FeedEffect> = _effects.receiveAsFlow()

    private var latest = FeedSnapshot.Empty
    private var reading = false

    /**
     * Every article on offer when the list was last replaced; stories with none of these are new.
     */
    private var known = emptySet<Long>()
    private val pendingSeen = mutableSetOf<Long>()
    private var seenJob: Job? = null

    init {
        viewModelScope.launch {
            feed.observeFeed().collect { snapshot ->
                latest = snapshot
                apply(snapshot)
            }
        }
        viewModelScope.launch {
            feed.state.collect { refresh -> _state.update { it.copy(refresh = refresh) } }
        }
        viewModelScope.launch {
            feed.lastRefresh.collect { last -> _state.update { it.copy(lastRefresh = last) } }
        }
        viewModelScope.launch { _state.update { it.copy(hasSources = sources.hasSources()) } }
        viewModelScope.launch {
            combine(lists.observeLists(), lists.observeUnreadThreads()) { followed, unread ->
                    if (followed.isEmpty()) null else unread
                }
                .collect { count -> _state.update { it.copy(listsUnread = count) } }
        }
    }

    fun onEvent(event: FeedEvent) {
        when (event) {
            FeedEvent.Opened -> refreshIfStale()
            FeedEvent.Pull,
            FeedEvent.Retry -> refresh()
            FeedEvent.StartedReading -> reading = true
            FeedEvent.ShowNew -> showNew()
            FeedEvent.ToggleEarlier -> _state.update { it.copy(showEarlier = !it.showEarlier) }
            is FeedEvent.Seen -> seen(event.stories)
            is FeedEvent.HideSource -> hide(event.source)
            is FeedEvent.UnhideSource ->
                viewModelScope.launch { sources.setMuted(event.source.id, false) }
            is FeedEvent.MuteWord -> viewModelScope.launch { sources.muteWord(event.word) }
        }
    }

    private fun refreshIfStale() {
        viewModelScope.launch {
            if (!feed.state.value.running && feed.isStale()) refresh(force = false)
        }
    }

    private fun refresh(force: Boolean = true) {
        viewModelScope.launch {
            _state.update { it.copy(hasSources = sources.hasSources(), pulling = force) }
            feed.refresh(force)
            _state.update { it.copy(pulling = false) }
        }
    }

    private fun showNew() {
        reading = false
        apply(latest)
        viewModelScope.launch { _effects.send(FeedEffect.ScrollToTop) }
    }

    private fun seen(stories: List<Story>) {
        val ids = stories.flatMap { s ->
            s.articles.filterNot { it.article.seen }.map { it.article.id }
        }
        if (ids.isEmpty()) return
        pendingSeen += ids
        seenJob?.cancel()
        seenJob = viewModelScope.launch {
            delay(800)
            val batch = pendingSeen.toList()
            pendingSeen.clear()
            feed.markSeen(batch)
        }
    }

    private fun hide(source: Source) {
        viewModelScope.launch {
            sources.setMuted(source.id, true)
            _effects.send(FeedEffect.SourceHidden(source))
        }
    }

    private fun apply(snapshot: FeedSnapshot) {
        _state.update { current ->
            if (!reading || current.stories.isEmpty()) {
                known =
                    (snapshot.fresh + snapshot.earlier)
                        .flatMap { s -> s.articles.map { it.article.id } }
                        .toSet()
                current.copy(
                    stories = snapshot.fresh,
                    earlier = snapshot.earlier,
                    newCount = 0,
                    loaded = true,
                )
            } else {
                val all = snapshot.fresh + snapshot.earlier
                val byArticle = HashMap<Long, Story>()
                all.forEach { story -> story.articles.forEach { byArticle[it.article.id] = story } }
                val kept =
                    current.stories
                        .mapNotNull { shown -> byArticle[shown.lead.article.id] }
                        .distinctBy { it.id }
                val keptIds = kept.map { it.id }.toSet()
                val newOnes =
                    snapshot.fresh.count { story ->
                        story.id !in keptIds && story.articles.none { it.article.id in known }
                    }
                current.copy(
                    stories = kept,
                    earlier = snapshot.earlier.filter { it.id !in keptIds },
                    newCount = newOnes,
                    loaded = true,
                )
            }
        }
    }
}
