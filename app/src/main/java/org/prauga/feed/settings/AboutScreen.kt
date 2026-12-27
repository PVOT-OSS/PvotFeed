// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.prauga.pvot.designsystem.components.PvotSubScreen
import com.prauga.pvot.designsystem.components.list.PvotListGroup
import com.prauga.pvot.designsystem.components.list.PvotListRow
import com.prauga.pvot.designsystem.theme.PvotSpacing
import org.prauga.feed.BuildConfig
import org.prauga.feed.R
import org.prauga.feed.common.openLink

@Composable
fun AboutScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    PvotSubScreen(
        stringResource(R.string.about),
        onBack,
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.L),
    ) {
        item { AboutHeader() }
        item { AboutPrivacy() }
        item { AboutContact() }
        item { AboutLinks() }
    }
}

@Composable
private fun AboutHeader() {
    Column(
        Modifier,
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.XS),
    ) {
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AboutPrivacy() {
    PvotListGroup(title = stringResource(R.string.about_privacy_title)) {
        item {
            Text(
                stringResource(R.string.about_privacy),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(PvotSpacing.L),
            )
        }
        item {
            Text(
                stringResource(R.string.about_content),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(PvotSpacing.L),
            )
        }
    }
}

@Composable
private fun AboutContact() {
    val context = LocalContext.current
    PvotListGroup(title = stringResource(R.string.contact_title)) {
        item {
            Text(
                stringResource(R.string.contact_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(PvotSpacing.L),
            )
        }
        item {
            PvotListRow(
                stringResource(R.string.contact_email),
                supportingText = stringResource(R.string.contact_email_address),
                onClick = { openLink(context, CONTACT_MAIL) },
                leading = { Icon(painterResource(R.drawable.ic_mail), null) },
            )
        }
        item {
            PvotListRow(
                stringResource(R.string.contact_website),
                supportingText = stringResource(R.string.contact_website_summary),
                onClick = { openLink(context, CONTACT_WEBSITE) },
                leading = { Icon(painterResource(R.drawable.ic_world), null) },
            )
        }
        item {
            PvotListRow(
                stringResource(R.string.contact_issues),
                supportingText = stringResource(R.string.contact_issues_summary),
                onClick = {
                    openLink(context, "https://github.com/PVOT-OSS/PvotFeed/issues")
                },
            )
        }
    }
}

@Composable
private fun AboutLinks() {
    val context = LocalContext.current
    PvotListGroup {
        item {
            PvotListRow(
                stringResource(R.string.about_source),
                supportingText = stringResource(R.string.about_source_summary),
                onClick = { openLink(context, "https://github.com/PVOT-OSS/PvotFeed") },
            )
        }
        item {
            PvotListRow(
                stringResource(R.string.about_licence),
                supportingText = stringResource(R.string.about_licence_summary),
                onClick = {
                    openLink(context, "https://www.apache.org/licenses/LICENSE-2.0")
                },
            )
        }
        item {
            PvotListRow(
                stringResource(R.string.about_icons),
                supportingText = stringResource(R.string.about_icons_summary),
                onClick = { openLink(context, "https://tabler.io/icons") },
            )
        }
    }
}

private const val CONTACT_WEBSITE = "https://pvot-oss.github.io/contact/"
