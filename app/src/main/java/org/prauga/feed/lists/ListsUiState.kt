// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.lists

import org.prauga.feed.core.model.MailThread
import org.prauga.feed.core.model.Source

data class ListsUiState(
    val loaded: Boolean = false,
    val lists: List<Source> = emptyList(),
    /** The threads to show, already filtered to [only] when it is set. */
    val threads: List<MailThread> = emptyList(),
    val only: Long? = null,
)
