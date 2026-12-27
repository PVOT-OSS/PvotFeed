// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.feed

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.prauga.pvot.designsystem.motion.PvotPageTransitions
import kotlinx.serialization.Serializable
import org.prauga.feed.feed.FeedScreen
import org.prauga.feed.feed.FeedViewModel
import org.prauga.feed.lists.ListsScreen
import org.prauga.feed.lists.ListsViewModel
import org.prauga.feed.lists.ThreadScreen
import org.prauga.feed.lists.ThreadViewModel
import org.prauga.feed.reader.ReaderScreen
import org.prauga.feed.reader.ReaderViewModel
import org.prauga.feed.settings.AboutScreen
import org.prauga.feed.settings.SettingsScreen
import org.prauga.feed.settings.SettingsViewModel
import org.prauga.feed.setup.SetupScreen
import org.prauga.feed.setup.SetupViewModel
import org.prauga.feed.sources.SourcesScreen
import org.prauga.feed.sources.SourcesViewModel
import org.prauga.feed.story.StoryScreen
import org.prauga.feed.story.StoryViewModel

@Serializable data object SetupKey : NavKey

@Serializable data object FeedKey : NavKey

@Serializable data class StoryKey(val id: Long) : NavKey

@Serializable data class ReaderKey(val articleId: Long) : NavKey

@Serializable data class SourcesKey(val link: String? = null) : NavKey

@Serializable data object TopicsKey : NavKey

@Serializable data object ListsKey : NavKey

@Serializable data class ThreadKey(val key: String, val messageId: Long) : NavKey

@Serializable data object SettingsKey : NavKey

@Serializable data object AboutKey : NavKey

@Composable
fun FeedNavigation(container: AppContainer, sharedLink: String?, onSharedLinkHandled: () -> Unit) {
    val setupDone by container.preferences.setupDone.collectAsStateWithLifecycle(null)
    var setupAtStart by rememberSaveable { mutableStateOf<Boolean?>(null) }
    if (setupAtStart == null) setupAtStart = setupDone
    val start = setupAtStart ?: return
    FeedNavDisplay(
        container,
        if (start) FeedKey else SetupKey,
        setupDone == true,
        sharedLink,
        onSharedLinkHandled,
    )
}

@Composable
private fun FeedNavDisplay(
    container: AppContainer,
    start: NavKey,
    setupDone: Boolean,
    sharedLink: String?,
    onSharedLinkHandled: () -> Unit,
) {
    val backStack = rememberNavBackStack(start)
    val back: () -> Unit = { backStack.removeLastOrNull() }

    LaunchedEffect(sharedLink) {
        if (sharedLink != null) {
            if (setupDone) backStack.add(SourcesKey(sharedLink))
            onSharedLinkHandled()
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = back,
        transitionSpec = { PvotPageTransitions.push() },
        popTransitionSpec = { PvotPageTransitions.pop() },
        predictivePopTransitionSpec = { PvotPageTransitions.pop() },
        entryDecorators =
            listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
        entryProvider =
            entryProvider {
                setupEntries(container, backStack, back)
                newsEntries(container, backStack, back)
                manageEntries(container, backStack, back)
            },
    )
}

private fun EntryProviderScope<NavKey>.setupEntries(
    container: AppContainer,
    backStack: NavBackStack<NavKey>,
    back: () -> Unit,
) {
    entry<SetupKey> {
        SetupScreen(
            viewModel =
                viewModel {
                    SetupViewModel(
                        container.packs,
                        container.sources,
                        container.preferences,
                    )
                },
            onDone = {
                backStack.clear()
                backStack.add(FeedKey)
            },
            onBack = null,
        )
    }
    entry<TopicsKey> {
        SetupScreen(
            viewModel =
                viewModel {
                    SetupViewModel(
                        container.packs,
                        container.sources,
                        container.preferences,
                    )
                },
            onDone = back,
            onBack = back,
        )
    }
}

private fun EntryProviderScope<NavKey>.newsEntries(
    container: AppContainer,
    backStack: NavBackStack<NavKey>,
    back: () -> Unit,
) {
    entry<FeedKey> {
        FeedScreen(
            viewModel =
                viewModel {
                    FeedViewModel(container.feed, container.sources, container.lists)
                },
            onOpenLists = { backStack.add(ListsKey) },
            onOpenStory = { story ->
                if (story.articles.size == 1) backStack.add(ReaderKey(story.lead.article.id))
                else backStack.add(StoryKey(story.id))
            },
            onOpenSources = { backStack.add(SourcesKey()) },
            onOpenSettings = { backStack.add(SettingsKey) },
        )
    }
    entry<StoryKey> { key ->
        StoryScreen(
            viewModel =
                viewModel(key = "story-${key.id}") { StoryViewModel(key.id, container.feed) },
            onOpenArticle = { backStack.add(ReaderKey(it)) },
            onBack = back,
        )
    }
    entry<ReaderKey> { key ->
        ReaderScreen(
            viewModel =
                viewModel(key = "reader-${key.articleId}") {
                    ReaderViewModel(
                        key.articleId,
                        container.reader,
                        container.feed,
                        container.preferences,
                    )
                },
            onBack = back,
        )
    }
}

private fun EntryProviderScope<NavKey>.manageEntries(
    container: AppContainer,
    backStack: NavBackStack<NavKey>,
    back: () -> Unit,
) {
    entry<SourcesKey> { key ->
        SourcesScreen(
            viewModel = viewModel { SourcesViewModel(container.sources, container.feed) },
            initialLink = key.link,
            onChooseTopics = { backStack.add(TopicsKey) },
            onBack = back,
        )
    }
    entry<SettingsKey> {
        SettingsScreen(
            viewModel = viewModel { SettingsViewModel(container.preferences, container.sources) },
            onOpenSources = { backStack.add(SourcesKey()) },
            onOpenAbout = { backStack.add(AboutKey) },
            onBack = back,
        )
    }
    entry<AboutKey> { AboutScreen(onBack = back) }
    entry<ListsKey> {
        ListsScreen(
            viewModel = viewModel { ListsViewModel(container.lists) },
            onOpenThread = { thread ->
                thread.messages.firstOrNull()?.let { backStack.add(ThreadKey(thread.key, it.id)) }
            },
            onAddList = { backStack.add(SourcesKey()) },
            onBack = back,
        )
    }
    entry<ThreadKey> { key ->
        ThreadScreen(
            viewModel =
                viewModel(key = "thread-${key.key}") {
                    ThreadViewModel(key.key, key.messageId, container.lists)
                },
            onBack = back,
        )
    }
}
