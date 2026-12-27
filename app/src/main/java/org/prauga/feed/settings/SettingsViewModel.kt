// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.math.abs
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.prauga.feed.core.data.FeedPreferences
import org.prauga.feed.core.data.SourceRepository

class SettingsViewModel(
    private val preferences: FeedPreferences,
    private val sources: SourceRepository,
) : ViewModel() {
    val state: StateFlow<SettingsUiState> =
        combine(preferences.textScale, preferences.backgroundRefresh, sources.mutedWords) {
                scale,
                background,
                muted ->
                SettingsUiState(textSizeIndex(scale), background, muted)
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT),
                SettingsUiState(),
            )

    fun onEvent(event: SettingsEvent) {
        viewModelScope.launch {
            when (event) {
                is SettingsEvent.ChooseTextSize ->
                    preferences.setTextScale(TEXT_SCALES[event.index.coerceIn(TEXT_SCALES.indices)])
                is SettingsEvent.SetBackgroundRefresh -> preferences.setBackgroundRefresh(event.on)
                is SettingsEvent.Mute -> sources.muteWord(event.word)
                is SettingsEvent.Unmute -> sources.unmuteWord(event.word)
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT = 5_000L
        const val DEFAULT_SIZE = 1
        const val TOLERANCE = 0.05f
        val TEXT_SCALES = listOf(0.9f, 1f, 1.2f)

        /** The reader can also step through sizes between these three; those show as Default. */
        fun textSizeIndex(scale: Float): Int =
            TEXT_SCALES.indexOfFirst { abs(it - scale) < TOLERANCE }.takeIf { it >= 0 }
                ?: DEFAULT_SIZE
    }
}
