// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.core.model

/** Why a source's last fetch failed. */
sealed interface SourceError {
    /** The phone couldn't reach the site: no connection, an unknown host or a timeout. */
    data object Offline : SourceError

    data class Http(val status: Int) : SourceError

    /** The site answered, but not with a feed. */
    data object NotAFeed : SourceError
}
