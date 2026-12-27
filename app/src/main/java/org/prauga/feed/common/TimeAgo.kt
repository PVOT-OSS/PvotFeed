// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import java.time.Duration
import java.time.Instant
import org.prauga.feed.R

@Composable
internal fun timeAgo(at: Instant, now: Instant = Instant.now()): String {
    val age = Duration.between(at, now).coerceAtLeast(Duration.ZERO)
    return when {
        age < Duration.ofMinutes(1) -> stringResource(R.string.just_now)
        age < Duration.ofHours(1) -> stringResource(R.string.minutes_ago, age.toMinutes().toInt())
        age < Duration.ofDays(2) -> stringResource(R.string.hours_ago, age.toHours().toInt())
        else -> stringResource(R.string.days_ago, age.toDays().toInt())
    }
}
