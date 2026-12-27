// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.sources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.prauga.feed.core.data.AddResult
import org.prauga.feed.core.data.FeedRepository
import org.prauga.feed.core.data.OpmlImport
import org.prauga.feed.core.data.SourceRepository

class SourcesViewModel(private val sources: SourceRepository, private val feed: FeedRepository) :
    ViewModel() {
    private val _state = MutableStateFlow(SourcesUiState())
    val state: StateFlow<SourcesUiState> = _state.asStateFlow()

    private val _effects = Channel<SourcesEffect>(Channel.BUFFERED)
    val effects: Flow<SourcesEffect> = _effects.receiveAsFlow()

    private val shared = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            sources.observe().collect { all ->
                val (pack, mine) = all.partition { it.fromPack }
                _state.update {
                    it.copy(
                        mine = mine,
                        starter =
                            pack.sortedWith(
                                compareBy({ s -> s.region }, { s -> s.topic }, { s -> s.title })
                            ),
                    )
                }
            }
        }
    }

    fun onEvent(event: SourcesEvent) {
        when (event) {
            is SourcesEvent.Add -> add(event.input)
            is SourcesEvent.Shared -> if (shared.add(event.link)) add(event.link)
            is SourcesEvent.SetShown ->
                viewModelScope.launch { sources.setMuted(event.source.id, !event.shown) }
            is SourcesEvent.Remove -> viewModelScope.launch { sources.remove(event.source.id) }
            is SourcesEvent.Import -> import(event.uri)
            is SourcesEvent.Export -> export(event.uri)
        }
    }

    private fun add(input: String) {
        if (input.isBlank() || _state.value.adding) return
        _state.update { it.copy(adding = true) }
        viewModelScope.launch {
            val result = sources.add(input)
            _state.update { it.copy(adding = false, notice = SourcesNotice.Added(result)) }
            if (result is AddResult.Added) _effects.send(SourcesEffect.ClearLink)
        }
    }

    private fun import(uri: String) {
        viewModelScope.launch {
            val notice =
                when (val result = sources.importOpml(uri)) {
                    is OpmlImport.Imported -> SourcesNotice.Imported(result.added)
                    OpmlImport.Unreadable -> SourcesNotice.ImportFailed
                }
            _state.update { it.copy(notice = notice) }
            if (notice is SourcesNotice.Imported && notice.count > 0) feed.refresh()
        }
    }

    private fun export(uri: String) {
        viewModelScope.launch {
            val written = sources.exportOpml(uri)
            _state.update {
                it.copy(
                    notice = if (written) SourcesNotice.Exported else SourcesNotice.ExportFailed
                )
            }
        }
    }
}
