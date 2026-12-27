// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.sources

import org.prauga.feed.core.model.Source

sealed interface SourcesEvent {
    data class Add(val input: String) : SourcesEvent

    /** A link shared from another app; added once, however often the screen is recreated. */
    data class Shared(val link: String) : SourcesEvent

    data class SetShown(val source: Source, val shown: Boolean) : SourcesEvent

    data class Remove(val source: Source) : SourcesEvent

    data class Import(val uri: String) : SourcesEvent

    data class Export(val uri: String) : SourcesEvent
}
