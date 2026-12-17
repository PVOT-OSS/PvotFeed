// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.setup

import org.prauga.feed.core.model.Region
import org.prauga.feed.core.model.Topic

data class SetupUiState(
    val loaded: Boolean = false,
    val regions: Set<Region> = emptySet(),
    val topics: Set<Topic> = emptySet(),
    val count: Int = 0,
    val saving: Boolean = false,
) {
    val canStart: Boolean
        get() = loaded && regions.isNotEmpty() && topics.isNotEmpty() && count > 0 && !saving
}
