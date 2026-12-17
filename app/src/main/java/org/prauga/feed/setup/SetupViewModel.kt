// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.setup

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
import org.prauga.feed.core.data.FeedPreferences
import org.prauga.feed.core.data.SourceRepository
import org.prauga.feed.core.data.StarterPacks
import org.prauga.feed.core.model.Region
import org.prauga.feed.core.model.Topic

class SetupViewModel(
    private val packs: StarterPacks,
    private val sources: SourceRepository,
    preferences: FeedPreferences,
) : ViewModel() {
    private val _state = MutableStateFlow(SetupUiState())
    val state: StateFlow<SetupUiState> = _state.asStateFlow()

    private val _effects = Channel<SetupEffect>(Channel.BUFFERED)
    val effects: Flow<SetupEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            val regions = preferences.regions()
            val topics = preferences.topics()
            val count = packs.count(regions, topics)
            _state.update { SetupUiState(loaded = true, regions, topics, count) }
        }
    }

    fun onEvent(event: SetupEvent) {
        when (event) {
            is SetupEvent.ToggleRegion ->
                choose(_state.value.regions.toggled(event.region), _state.value.topics)
            is SetupEvent.ToggleTopic ->
                choose(_state.value.regions, _state.value.topics.toggled(event.topic))
            SetupEvent.Start -> start()
        }
    }

    private fun choose(regions: Set<Region>, topics: Set<Topic>) {
        _state.update { it.copy(regions = regions, topics = topics) }
        viewModelScope.launch {
            val count = packs.count(regions, topics)
            _state.update {
                if (it.regions == regions && it.topics == topics) it.copy(count = count) else it
            }
        }
    }

    private fun start() {
        val current = _state.value
        if (!current.canStart) return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            sources.applyPacks(current.regions, current.topics)
            _effects.send(SetupEffect.Done)
        }
    }

    private fun <T> Set<T>.toggled(item: T): Set<T> = if (item in this) this - item else this + item
}
