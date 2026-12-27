// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.core.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.prauga.feed.core.data.db.SourceEntity
import org.prauga.feed.core.model.Region
import org.prauga.feed.core.model.SourceError
import org.prauga.feed.core.model.SourceKind
import org.prauga.feed.core.model.Topic

class MappersTest {
    private fun entity(kind: String, region: String?, topic: String?) =
        SourceEntity(
            feedUrl = "https://a.org/feed",
            title = "A",
            kind = kind,
            region = region,
            topic = topic,
            addedAt = 0,
        )

    @Test
    fun knownNamesMapToTheirConstants() {
        val source = entity(SourceKind.YOUTUBE.name, Region.WORLD.name, Topic.TOP.name).toModel()
        assertEquals(SourceKind.YOUTUBE, source.kind)
        assertEquals(Region.WORLD, source.region)
        assertEquals(Topic.TOP, source.topic)
    }

    @Test
    fun unknownNamesFallBackInsteadOfFailing() {
        val source = entity("GOPHER", "MARS", "GOSSIP").toModel()
        assertEquals(SourceKind.WEB, source.kind)
        assertNull(source.region)
        assertNull(source.topic)
    }

    @Test
    fun storedFetchErrorsReadBackAsKinds() {
        assertNull(sourceError(null))
        assertEquals(SourceError.Http(404), sourceError("HTTP 404"))
        assertEquals(SourceError.NotAFeed, sourceError(NOT_A_FEED))
        assertEquals(SourceError.Offline, sourceError("Unable to resolve host \"a.org\""))
    }
}
