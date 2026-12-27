// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.lists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.prauga.feed.core.data.ListsRepository
import org.prauga.feed.core.model.MailThread

class ThreadViewModel(
    private val threadKey: String,
    private val messageId: Long,
    private val lists: ListsRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(ThreadUiState())
    val state: StateFlow<ThreadUiState> = _state.asStateFlow()

    private var fetched = false
    private var bodiesFor = emptyList<Long>()

    init {
        viewModelScope.launch {
            lists.observeThreads().collect { threads ->
                val thread =
                    threads.firstOrNull { it.key == threadKey }
                        ?: threads.firstOrNull { t -> t.messages.any { it.id == messageId } }
                _state.update { it.copy(loaded = true, thread = thread) }
                if (thread != null) onThread(thread)
            }
        }
    }

    private fun onThread(thread: MailThread) {
        if (!fetched) {
            fetched = true
            _state.update { it.copy(fetchingWhole = true) }
            viewModelScope.launch {
                val whole = lists.loadWhole(thread)
                _state.update { it.copy(fetchingWhole = false, wholeFailed = !whole) }
            }
        }
        val ids = thread.messages.map { it.id }
        if (ids != bodiesFor) {
            bodiesFor = ids
            viewModelScope.launch {
                val bodies = lists.bodies(ids)
                _state.update { it.copy(bodies = bodies) }
                lists.markRead(thread)
            }
        }
    }
}
