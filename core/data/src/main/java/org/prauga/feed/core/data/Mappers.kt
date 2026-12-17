// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.core.data

import java.time.Instant
import org.prauga.feed.core.data.db.ArticleRow
import org.prauga.feed.core.data.db.SourceEntity
import org.prauga.feed.core.model.Article
import org.prauga.feed.core.model.Region
import org.prauga.feed.core.model.Source
import org.prauga.feed.core.model.SourceKind
import org.prauga.feed.core.model.Topic

internal fun SourceEntity.toModel() =
    Source(
        id = id,
        feedUrl = feedUrl,
        title = title,
        kind = enumOrNull<SourceKind>(kind) ?: SourceKind.WEB,
        siteUrl = siteUrl,
        iconUrl = iconUrl,
        region = region?.let { enumOrNull<Region>(it) },
        topic = topic?.let { enumOrNull<Topic>(it) },
        fromPack = fromPack,
        muted = muted,
        addedAt = Instant.ofEpochMilli(addedAt),
        lastSuccessAt = lastSuccessAt?.let(Instant::ofEpochMilli),
        lastError = lastError,
    )

internal fun ArticleRow.toModel() =
    Article(
        id = id,
        sourceId = sourceId,
        url = url,
        title = title,
        summary = summary,
        imageUrl = imageUrl,
        author = author,
        publishedAt = Instant.ofEpochMilli(publishedAt),
        seen = seenAt != null,
        read = readAt != null,
    )

/** Stored enum names outlive enum constants; an unknown name reads as null instead of failing. */
internal inline fun <reified E : Enum<E>> enumOrNull(name: String): E? =
    enumValues<E>().firstOrNull { it.name == name }
