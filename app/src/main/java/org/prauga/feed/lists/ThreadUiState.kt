// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.lists

import org.prauga.feed.core.model.MailThread

data class ThreadUiState(
    val loaded: Boolean = false,
    val thread: MailThread? = null,
    /** Message bodies as plain text, by message id. */
    val bodies: Map<Long, String> = emptyMap(),
    /** Fetching the replies the list's own feed no longer holds. */
    val fetchingWhole: Boolean = false,
    /** The archive couldn't be reached, so only the messages already stored are shown. */
    val wholeFailed: Boolean = false,
)
