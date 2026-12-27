// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.settings

data class SettingsUiState(
    /** 0 small, 1 default, 2 large. */
    val textSize: Int = 1,
    val backgroundRefresh: Boolean = true,
    val mutedWords: List<String> = emptyList(),
)
