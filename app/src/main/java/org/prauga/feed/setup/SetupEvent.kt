// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.setup

import org.prauga.feed.core.model.Region
import org.prauga.feed.core.model.Topic

sealed interface SetupEvent {
    data class ToggleRegion(val region: Region) : SetupEvent

    data class ToggleTopic(val topic: Topic) : SetupEvent

    data object Start : SetupEvent
}
