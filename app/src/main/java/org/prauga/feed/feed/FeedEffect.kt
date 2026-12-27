// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.feed

import org.prauga.feed.core.model.Source

sealed interface FeedEffect {
    data class SourceHidden(val source: Source) : FeedEffect

    data object ScrollToTop : FeedEffect
}
