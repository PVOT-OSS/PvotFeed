// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed.story

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prauga.pvot.coreui.PvotEmptyContent
import com.prauga.pvot.designsystem.components.PvotCard
import com.prauga.pvot.designsystem.components.PvotSubScreen
import com.prauga.pvot.designsystem.motion.pvotReveal
import com.prauga.pvot.designsystem.theme.PvotShapes
import com.prauga.pvot.designsystem.theme.PvotSpacing
import org.prauga.feed.R
import org.prauga.feed.common.Picture
import org.prauga.feed.common.SourceIcon
import org.prauga.feed.common.timeAgo
import org.prauga.feed.core.model.SourcedArticle
import org.prauga.feed.core.model.Story

/** One event: the lead picture and headline, then every outlet's take, newest first. */
@Composable
fun StoryScreen(viewModel: StoryViewModel, onOpenArticle: (Long) -> Unit, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StoryLayout(state, onOpenArticle, onBack)
}

@Composable
private fun StoryLayout(
    state: StoryUiState,
    onOpenArticle: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PvotSubScreen(
        stringResource(R.string.story_title),
        onBack,
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.M),
    ) {
        val story = state.story
        when {
            !state.loaded -> Unit
            story == null ->
                item(key = "missing") {
                    PvotEmptyContent(
                        message = stringResource(R.string.story_missing),
                        icon = { Icon(painterResource(R.drawable.ic_circle_check), null) },
                        actionLabel = stringResource(R.string.story_back_to_feed),
                        onAction = onBack,
                        modifier = Modifier.fillMaxWidth().padding(top = MISSING_TOP),
                    )
                }
            else -> {
                item(key = "head") { StoryHead(story) }
                itemsIndexed(state.articles, key = { _, row -> row.article.id }) { index, article ->
                    ArticleRow(article, Modifier.pvotReveal(index)) {
                        onOpenArticle(article.article.id)
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryHead(story: Story) {
    Column(verticalArrangement = Arrangement.spacedBy(PvotSpacing.M)) {
        story.imageUrl?.let {
            Picture(it, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(PvotShapes.Card))
        }
        Text(
            story.lead.article.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            pluralStringResource(R.plurals.story_coverage, story.outlets.size, story.outlets.size),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = PvotSpacing.XS),
        )
    }
}

@Composable
private fun ArticleRow(item: SourcedArticle, modifier: Modifier, onClick: () -> Unit) {
    PvotCard(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            Modifier.padding(PvotSpacing.L),
            horizontalArrangement = Arrangement.spacedBy(PvotSpacing.M),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(PvotSpacing.S)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S),
                ) {
                    SourceIcon(item.source, size = ROW_ICON)
                    Text(
                        stringResource(
                            R.string.meta_pair,
                            item.source.title,
                            timeAgo(item.article.publishedAt),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    item.article.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (item.article.read) FontWeight.Normal else FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            item.article.imageUrl?.let {
                Picture(it, Modifier.size(THUMBNAIL).clip(PvotShapes.Small))
            }
        }
    }
}

private val MISSING_TOP = 64.dp
private val ROW_ICON = 18.dp
private val THUMBNAIL = 72.dp
