// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.lists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.prauga.feed.core.data.ListsRepository

class ListsViewModel(lists: ListsRepository) : ViewModel() {
    private val only = MutableStateFlow<Long?>(null)

    val state: StateFlow<ListsUiState> =
        combine(lists.observeLists(), lists.observeThreads(), only) { followed, threads, id ->
                ListsUiState(
                    loaded = true,
                    lists = followed,
                    threads = threads.filter { id == null || it.list.id == id },
                    only = id,
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), ListsUiState())

    fun onEvent(event: ListsEvent) {
        when (event) {
            is ListsEvent.Only -> only.value = event.listId
        }
    }

    private companion object {
        const val STOP_TIMEOUT = 5_000L
    }
}
