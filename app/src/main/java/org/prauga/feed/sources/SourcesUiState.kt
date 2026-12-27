// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.sources

import org.prauga.feed.core.model.Source

data class SourcesUiState(
    val mine: List<Source> = emptyList(),
    val starter: List<Source> = emptyList(),
    val adding: Boolean = false,
    val notice: SourcesNotice? = null,
)
