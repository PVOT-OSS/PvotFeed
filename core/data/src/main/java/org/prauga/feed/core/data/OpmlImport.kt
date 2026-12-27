// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.core.data

sealed interface OpmlImport {
    data class Imported(val added: Int) : OpmlImport

    /** The file couldn't be opened, or it isn't OPML. */
    data object Unreadable : OpmlImport
}
