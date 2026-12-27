// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.common

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import org.prauga.feed.R

internal fun openLink(context: Context, url: String) {
    start(context, Intent(Intent.ACTION_VIEW, url.toUri()), R.string.no_app_for_link)
}

internal fun shareLink(context: Context, title: String, url: String) {
    val send =
        Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_SUBJECT, title)
            .putExtra(Intent.EXTRA_TEXT, "$title\n$url")
    start(context, Intent.createChooser(send, null), R.string.no_app_for_share)
}

private fun start(context: Context, intent: Intent, missing: Int) {
    try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, missing, Toast.LENGTH_SHORT).show()
    }
}
