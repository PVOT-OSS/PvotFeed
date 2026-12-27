// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.feed

import org.prauga.feed.core.model.Source
import org.prauga.feed.core.model.Story

sealed interface FeedEvent {
    data object Opened : FeedEvent

    data object Pull : FeedEvent

    data object Retry : FeedEvent

    data object StartedReading : FeedEvent

    data object ShowNew : FeedEvent

    data object ToggleEarlier : FeedEvent

    data class Seen(val stories: List<Story>) : FeedEvent

    data class HideSource(val source: Source) : FeedEvent

    data class UnhideSource(val source: Source) : FeedEvent

    data class MuteWord(val word: String) : FeedEvent
}
