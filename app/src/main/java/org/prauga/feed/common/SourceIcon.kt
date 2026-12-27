// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.common

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.prauga.pvot.designsystem.components.list.PvotLetterTile
import org.prauga.feed.core.model.Source

/** The outlet's icon, or its first letter while the icon loads or when it has none. */
@Composable
internal fun SourceIcon(source: Source, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    var failed by remember(source.iconUrl) { mutableStateOf(source.iconUrl == null) }
    val shape = RoundedCornerShape(size / 4)
    if (failed) {
        PvotLetterTile(source.title, modifier.clip(shape), colorKey = source.id, size = size)
    } else {
        AsyncImage(
            model = source.iconUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            onError = { failed = true },
            modifier = modifier.size(size).clip(shape),
        )
    }
}
