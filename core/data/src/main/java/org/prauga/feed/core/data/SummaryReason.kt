// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.core.data

/** Why the reader can show only the feed's summary. */
enum class SummaryReason {
    /** The article is no longer stored. */
    GONE,
    /** The page arrived but holds no readable article, such as a live blog or a video page. */
    UNREADABLE,
    /** The page couldn't be fetched at all. */
    OFFLINE,
    /** The site answered with an HTTP error. */
    REFUSED,
}
