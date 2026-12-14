/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.emoji.impl.picker

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalInspectionMode
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesBinding
import io.element.android.emojibasebindings.Emoji
import io.element.android.libraries.core.coroutine.CoroutineDispatchers
import io.element.android.libraries.designsystem.theme.components.IconSource
import io.element.android.libraries.designsystem.theme.components.SearchBarResultState
import io.element.android.libraries.di.SessionScope
import io.element.android.libraries.emoji.api.custom.CustomEmoji
import io.element.android.libraries.emoji.api.custom.GetCustomEmojiPacks
import io.element.android.libraries.emoji.api.picker.EmojiPickerPresenter
import io.element.android.libraries.emoji.api.picker.EmojiPickerState
import io.element.android.libraries.emoji.api.recentemojis.GetRecentEmojis
import io.element.android.libraries.emoji.impl.EmojibaseProvider
import io.element.android.libraries.emoji.impl.R
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

@AssistedInject
class DefaultEmojiPickerPresenter(
    private val emojibaseProvider: EmojibaseProvider,
    @Assisted private val getRecentEmojis: GetRecentEmojis,
    @Assisted private val getCustomEmojiPacks: GetCustomEmojiPacks,
    private val coroutineDispatchers: CoroutineDispatchers,
) : EmojiPickerPresenter {
    @AssistedFactory
    @ContributesBinding(SessionScope::class)
    interface Factory : EmojiPickerPresenter.Factory {
        override fun create(getRecentEmojis: GetRecentEmojis, getCustomEmojiPacks: GetCustomEmojiPacks): DefaultEmojiPickerPresenter
    }

    @Composable
    override fun present(): EmojiPickerState {
        val queryState = rememberTextFieldState()
        var isSearchActive by remember { mutableStateOf(false) }
        var emojiResults by remember { mutableStateOf<SearchBarResultState<ImmutableList<Emoji>>>(SearchBarResultState.Initial) }
        var customEmojiResults by remember { mutableStateOf<ImmutableList<CustomEmoji>>(persistentListOf()) }

        val data by produceState(EmojiPickerData.Empty) {
            val storeDeferred = async { emojibaseProvider.getStore() }
            val recentsDeferred = async { getRecentEmojis().getOrNull() ?: persistentListOf() }
            val customPacksDeferred = async { getCustomEmojiPacks().getOrNull() ?: persistentListOf() }
            val store = storeDeferred.await()
            val recentEmojiUnicodes = recentsDeferred.await()
            val customPacks = customPacksDeferred.await().filter { it.emojis.isNotEmpty() }
            value = withContext(coroutineDispatchers.computation) {
                val baseCategories = store.categories.map { (category, emojis) ->
                    EmojiCategory(
                        titleId = category.title,
                        icon = IconSource.Vector(category.icon),
                        emojis = emojis,
                    )
                }
                val recentEmojis = recentEmojiUnicodes
                    .mapNotNull { unicode -> store.allEmojis.find { it.unicode == unicode } }
                    .toImmutableList()
                val recentCategories = if (recentEmojis.isEmpty()) {
                    emptyList()
                } else {
                    listOf(
                        EmojiCategory(
                            titleId = R.string.emoji_picker_category_recent,
                            icon = IconSource.Resource(io.element.android.compound.R.drawable.ic_compound_history),
                            emojis = recentEmojis,
                        )
                    )
                }
                // Custom emojis go between the recent ones and the standard ones
                val customCategories = customPacks.map { CustomEmojiCategory(it) }
                val categories: List<PickerCategory> = recentCategories + customCategories + baseCategories
                EmojiPickerData(
                    categories = categories.toImmutableList(),
                    allEmojis = store.allEmojis,
                    allCustomEmojis = customPacks.flatMap { it.emojis }.toImmutableList(),
                )
            }
        }

        val searchQuery = queryState.text.toString()
        LaunchedEffect(searchQuery, data) {
            if (searchQuery.isEmpty() || data.allEmojis.isEmpty()) {
                emojiResults = SearchBarResultState.Initial
                customEmojiResults = persistentListOf()
                return@LaunchedEffect
            }
            delay(100.milliseconds)
            val lowercaseQuery = searchQuery.lowercase()
            customEmojiResults = withContext(coroutineDispatchers.computation) {
                data.allCustomEmojis
                    .asSequence()
                    .filter { emoji -> emoji.shortcode.lowercase().contains(lowercaseQuery) || emoji.body.lowercase().contains(lowercaseQuery) }
                    .take(60)
                    .toImmutableList()
            }
            val results = withContext(coroutineDispatchers.computation) {
                data.allEmojis
                    .asSequence()
                    .filter { emoji ->
                        emoji.tags.orEmpty().any { it.contains(lowercaseQuery) } ||
                            emoji.shortcodes.any { it.contains(lowercaseQuery) }
                    }
                    .take(60)
                    .toImmutableList()
            }
            emojiResults = SearchBarResultState.Results(results)
        }

        val isInPreview = LocalInspectionMode.current
        fun handleEvent(event: EmojiPickerEvent) {
            when (event) {
                is EmojiPickerEvent.ToggleSearchActive -> if (!isInPreview) {
                    isSearchActive = event.isActive
                }
            }
        }

        return DefaultEmojiPickerState(
            categories = data.categories,
            searchQuery = queryState,
            isSearchActive = isSearchActive,
            searchResults = emojiResults,
            eventSink = ::handleEvent,
            customSearchResults = customEmojiResults,
        )
    }
}

private data class EmojiPickerData(
    val categories: ImmutableList<PickerCategory>,
    val allEmojis: ImmutableList<Emoji>,
    val allCustomEmojis: ImmutableList<CustomEmoji>,
) {
    companion object {
        val Empty = EmojiPickerData(persistentListOf(), persistentListOf(), persistentListOf())
    }
}
