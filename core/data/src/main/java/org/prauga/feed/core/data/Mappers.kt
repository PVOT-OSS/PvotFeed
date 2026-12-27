// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.core.data

import java.time.Instant
import org.prauga.feed.core.data.db.ArticleRow
import org.prauga.feed.core.data.db.SourceEntity
import org.prauga.feed.core.model.Article
import org.prauga.feed.core.model.Region
import org.prauga.feed.core.model.Source
import org.prauga.feed.core.model.SourceError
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
        lastError = sourceError(lastError),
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

/** Stored with a failed fetch when the page answered but held no feed. */
internal const val NOT_A_FEED = "Not a feed"

private val HTTP_STATUS = Regex("""^HTTP (\d{3})$""")

/** Reads back the reason a fetch stored: "HTTP 404", [NOT_A_FEED], or any other failure. */
internal fun sourceError(stored: String?): SourceError? =
    when {
        stored == null -> null
        stored == NOT_A_FEED -> SourceError.NotAFeed
        else ->
            HTTP_STATUS.find(stored)?.let { SourceError.Http(it.groupValues[1].toInt()) }
                ?: SourceError.Offline
    }
