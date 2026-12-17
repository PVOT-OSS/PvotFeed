// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.core.data.db

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeedDatabaseMigrationTest {
    @get:Rule
    val helper =
        MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), FeedDatabase::class.java)

    @Test
    fun version1KeepsSourcesAndArticlesAndAddsReplyTo() {
        helper.createDatabase(DB, 1).use { db ->
            db.execSQL(
                "INSERT INTO sources (id, feed_url, title, kind, from_pack, muted, added_at, " +
                    "failures, icon_checked) " +
                    "VALUES (1, 'https://a.org/feed', 'A', 'WEB', 0, 0, 10, 0, 0)"
            )
            db.execSQL(
                "INSERT INTO articles (id, source_id, guid, url, title, summary, published_at, " +
                    "fetched_at, image_checked) " +
                    "VALUES (7, 1, 'g', 'https://a.org/1', 'Title', 'Summary', 20, 30, 0)"
            )
        }

        helper.runMigrationsAndValidate(DB, 2, true).use { db ->
            db.query("SELECT title, reply_to FROM articles WHERE id = 7").use { row ->
                assertTrue(row.moveToFirst())
                assertEquals("Title", row.getString(0))
                assertTrue(row.isNull(1))
            }
            db.query("SELECT COUNT(*) FROM sources").use { row ->
                assertTrue(row.moveToFirst())
                assertEquals(1, row.getInt(0))
            }
        }
    }

    private companion object {
        const val DB = "migration-test.db"
    }
}
