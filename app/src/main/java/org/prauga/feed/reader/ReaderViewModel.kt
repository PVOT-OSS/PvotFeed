// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.reader

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.prauga.feed.core.data.FeedPreferences
import org.prauga.feed.core.data.FeedRepository
import org.prauga.feed.core.data.ReaderContent
import org.prauga.feed.core.data.ReaderRepository

class ReaderViewModel(
    private val articleId: Long,
    private val reader: ReaderRepository,
    feed: FeedRepository,
    private val preferences: FeedPreferences,
) : ViewModel() {
    private val _state = MutableStateFlow(ReaderUiState())
    val state: StateFlow<ReaderUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.textScale.collect { scale -> _state.update { it.copy(textScale = scale) } }
        }
        viewModelScope.launch {
            val article = reader.article(articleId)
            _state.update { it.copy(loaded = true, article = article) }
            if (article == null) return@launch
            feed.markRead(articleId)
            feed.markSeen(listOf(articleId))
            val content = reader.content(articleId)
            val minutes =
                (content as? ReaderContent.Full)?.let {
                    (it.extracted.wordCount / WORDS_PER_MINUTE).coerceAtLeast(1)
                }
            _state.update { it.copy(content = content, minutes = minutes) }
        }
    }

    fun onEvent(event: ReaderEvent) {
        when (event) {
            ReaderEvent.CycleTextSize -> cycleTextSize()
        }
    }

    private fun cycleTextSize() {
        val current = _state.value.textScale
        val next = if (current >= MAX_SCALE - STEP / 2) MIN_SCALE else current + STEP
        viewModelScope.launch { preferences.setTextScale(next.coerceIn(MIN_SCALE, MAX_SCALE)) }
    }

    private companion object {
        const val WORDS_PER_MINUTE = 220
        const val MIN_SCALE = 0.8f
        const val MAX_SCALE = 1.6f
        const val STEP = 0.1f
    }
}
