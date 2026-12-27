// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.sources

import org.prauga.feed.core.data.AddResult

/** What the last action on this screen came to, shown under the link field. */
sealed interface SourcesNotice {
    data class Added(val result: AddResult) : SourcesNotice

    data class Imported(val count: Int) : SourcesNotice

    data object ImportFailed : SourcesNotice

    data object Exported : SourcesNotice

    data object ExportFailed : SourcesNotice
}
