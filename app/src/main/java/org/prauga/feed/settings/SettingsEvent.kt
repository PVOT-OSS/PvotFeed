// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.settings

sealed interface SettingsEvent {
    data class ChooseTextSize(val index: Int) : SettingsEvent

    data class SetBackgroundRefresh(val on: Boolean) : SettingsEvent

    data class Mute(val word: String) : SettingsEvent

    data class Unmute(val word: String) : SettingsEvent
}
