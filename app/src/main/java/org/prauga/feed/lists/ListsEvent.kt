// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.lists

sealed interface ListsEvent {
    /** Show one list's threads, or every list's with null. */
    data class Only(val listId: Long?) : ListsEvent
}
