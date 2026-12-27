// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.core.feeds

import org.junit.Assert.assertEquals
import org.junit.Test
import org.kxml2.io.KXmlParser

class OpmlTest {
    private val opml = Opml { KXmlParser() }

    @Test
    fun readsWhatItWrites() {
        val written =
            opml.write("Mine", listOf(Opml.Outline("A & B", "https://a.org/feed", "https://a.org")))
        assertEquals(
            listOf(Opml.Outline("A & B", "https://a.org/feed", "https://a.org")),
            opml.read(written.toByteArray()),
        )
    }

    @Test(expected = FeedFormatException::class)
    fun plainTextIsNotOpml() {
        opml.read("not an opml file".toByteArray())
    }

    @Test(expected = FeedFormatException::class)
    fun otherXmlIsNotOpml() {
        opml.read("<rss><channel/></rss>".toByteArray())
    }
}
