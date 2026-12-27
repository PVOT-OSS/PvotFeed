// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.feed

import java.time.Instant
import org.prauga.feed.core.data.RefreshState
import org.prauga.feed.core.model.Story

data class FeedUiState(
    val stories: List<Story> = emptyList(),
    val earlier: List<Story> = emptyList(),
    val newCount: Int = 0,
    val refresh: RefreshState = RefreshState(),
    val lastRefresh: Instant? = null,
    val loaded: Boolean = false,
    val hasSources: Boolean = true,
    val showEarlier: Boolean = false,
    /**
     * Followed mailing lists, and how many of their threads have unread messages; null when none.
     */
    val listsUnread: Int? = null,
    /** A refresh the reader asked for by pulling down, as opposed to an automatic one. */
    val pulling: Boolean = false,
) {
    private val finished: Boolean
        get() = !refresh.running && refresh.total > 0

    /** The last refresh reached none of the sources. */
    val allFailed: Boolean
        get() = finished && refresh.failed == refresh.total

    /** How many sources the last refresh couldn't reach, when some still answered. */
    val someFailed: Int
        get() = if (finished && refresh.failed in 1 until refresh.total) refresh.failed else 0
}
