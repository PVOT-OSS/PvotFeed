// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.core.data

import android.content.Context
import android.content.SharedPreferences
import java.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.prauga.feed.core.model.Region
import org.prauga.feed.core.model.Topic

/**
 * The reader's choices. SharedPreferences load from disk on first use, so every read is off Main.
 */
class FeedPreferences(
    context: Context,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("feed", Context.MODE_PRIVATE)

    val setupDone: Flow<Boolean> = observe { getBoolean(SETUP_DONE, false) }

    val lastRefresh: Flow<Instant?> = observe {
        getLong(LAST_REFRESH, 0).takeIf { it > 0 }?.let(Instant::ofEpochMilli)
    }

    val textScale: Flow<Float> = observe { getFloat(TEXT_SCALE, 1f) }

    val backgroundRefresh: Flow<Boolean> = observe { getBoolean(BACKGROUND_REFRESH, true) }

    suspend fun isSetupDone(): Boolean = setupDone.first()

    suspend fun regions(): Set<Region> = read {
        getStringSet(REGIONS, null)?.mapNotNull { enumOrNull<Region>(it) }?.toSet()
            ?: Region.entries.toSet()
    }

    suspend fun topics(): Set<Topic> = read {
        getStringSet(TOPICS, null)?.mapNotNull { enumOrNull<Topic>(it) }?.toSet()
            ?: setOf(Topic.TOP)
    }

    suspend fun saveChoices(regions: Set<Region>, topics: Set<Topic>) = write {
        putStringSet(REGIONS, regions.map { it.name }.toSet())
        putStringSet(TOPICS, topics.map { it.name }.toSet())
        putBoolean(SETUP_DONE, true)
    }

    suspend fun setLastRefresh(value: Instant) = write {
        putLong(LAST_REFRESH, value.toEpochMilli())
    }

    suspend fun setTextScale(value: Float) = write { putFloat(TEXT_SCALE, value) }

    suspend fun setBackgroundRefresh(value: Boolean) = write {
        putBoolean(BACKGROUND_REFRESH, value)
    }

    private suspend fun <T> read(block: SharedPreferences.() -> T): T =
        withContext(io) { prefs.block() }

    private suspend fun write(block: SharedPreferences.Editor.() -> Unit) =
        withContext(io) { prefs.edit().apply(block).apply() }

    private fun <T> observe(read: SharedPreferences.() -> T): Flow<T> = callbackFlow {
        trySend(prefs.read())
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { p, _ ->
            trySend(p.read())
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
        .distinctUntilChanged()
        .flowOn(io)

    private companion object {
        const val SETUP_DONE = "setup_done"
        const val REGIONS = "regions"
        const val TOPICS = "topics"
        const val LAST_REFRESH = "last_refresh"
        const val TEXT_SCALE = "text_scale"
        const val BACKGROUND_REFRESH = "background_refresh"
    }
}
