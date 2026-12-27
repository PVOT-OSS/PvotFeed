// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.core.data

import android.content.ContentResolver
import android.net.Uri
import java.io.FileNotFoundException
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Files the reader picked with the system file picker, by their content URI. */
class DocumentFiles(
    private val resolver: ContentResolver,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    /** The file's bytes, or null when it can't be opened or read. */
    suspend fun read(uri: String): ByteArray? =
        withContext(io) {
            try {
                resolver.openInputStream(Uri.parse(uri))?.use { it.readBytes() }
            } catch (_: IOException) {
                null
            } catch (_: SecurityException) {
                null
            }
        }

    /** Replaces the file's content; false when it can't be written. */
    suspend fun write(uri: String, bytes: ByteArray): Boolean =
        withContext(io) {
            try {
                resolver.openOutputStream(Uri.parse(uri), "wt")?.use { it.write(bytes) } != null
            } catch (_: FileNotFoundException) {
                false
            } catch (_: IOException) {
                false
            } catch (_: SecurityException) {
                false
            }
        }
}
