// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.prauga.feed.core.data.FeedPreferences
import org.prauga.feed.core.data.SourceRepository
import org.prauga.feed.core.data.StarterPacks
import org.prauga.feed.core.model.Region
import org.prauga.feed.core.model.Topic

data class SetupState(
    val regions: Set<Region> = emptySet(),
    val topics: Set<Topic> = emptySet(),
    val count: Int = 0,
    val saving: Boolean = false,
) {
    val canStart: Boolean
        get() = regions.isNotEmpty() && topics.isNotEmpty() && count > 0 && !saving
}

class SetupViewModel(
    private val packs: StarterPacks,
    private val sources: SourceRepository,
    preferences: FeedPreferences,
) : ViewModel() {
    private val _state = MutableStateFlow(SetupState())
    val state: StateFlow<SetupState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val regions = preferences.regions()
            val topics = preferences.topics()
            _state.update { SetupState(regions, topics, packs.count(regions, topics)) }
        }
    }

    fun toggle(region: Region) {
        val regions = _state.value.regions.let { if (region in it) it - region else it + region }
        choose(regions, _state.value.topics)
    }

    fun toggle(topic: Topic) {
        val topics = _state.value.topics.let { if (topic in it) it - topic else it + topic }
        choose(_state.value.regions, topics)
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

    fun start(onDone: () -> Unit) {
        val current = _state.value
        if (!current.canStart) return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            sources.applyPacks(current.regions, current.topics)
            onDone()
        }
    }
}
