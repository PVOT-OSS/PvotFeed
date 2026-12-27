// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.story

import org.prauga.feed.core.model.SourcedArticle
import org.prauga.feed.core.model.Story

data class StoryUiState(
    val loaded: Boolean = false,
    val story: Story? = null,
    /** Every outlet's article, newest first. */
    val articles: List<SourcedArticle> = emptyList(),
)
