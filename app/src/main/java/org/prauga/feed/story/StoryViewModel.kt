// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.story

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.prauga.feed.core.data.FeedRepository

class StoryViewModel(storyId: Long, private val feed: FeedRepository) : ViewModel() {
    private val _state = MutableStateFlow(StoryUiState())
    val state: StateFlow<StoryUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            var markedFor: Long? = null
            feed.observeStory(storyId).collect { story ->
                _state.value =
                    StoryUiState(
                        loaded = true,
                        story = story,
                        articles =
                            story
                                ?.articles
                                ?.sortedByDescending { it.article.publishedAt }
                                .orEmpty(),
                    )
                if (story != null && story.id != markedFor) {
                    markedFor = story.id
                    feed.markSeen(story.articles.map { it.article.id })
                }
            }
        }
    }
}
