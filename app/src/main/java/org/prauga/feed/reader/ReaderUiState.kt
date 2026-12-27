// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.reader

import org.prauga.feed.core.data.ReaderArticle
import org.prauga.feed.core.data.ReaderContent

data class ReaderUiState(
    val loaded: Boolean = false,
    val article: ReaderArticle? = null,
    val content: ReaderContent? = null,
    val textScale: Float = 1f,
    val minutes: Int? = null,
)
