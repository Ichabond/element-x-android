/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.emoji.api.custom

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * A pack of custom emoji (MSC2545 image packs), shown by the emoji picker as its own category.
 *
 * @property id a stable identifier for the pack, unique among the packs given to a picker.
 * @property name the name of the pack, shown as the title of its category.
 * @property avatarUrl the `mxc://` URL of the pack's icon; the picker falls back to its first emoji.
 * @property emojis the custom emoji of the pack.
 */
@Immutable
data class CustomEmojiPack(
    val id: String,
    val name: String,
    val avatarUrl: String?,
    val emojis: ImmutableList<CustomEmoji>,
)

/**
 * A custom emoji: an image with a shortcode.
 *
 * @property id a stable identifier for the emoji, unique among the emojis given to a picker.
 * @property shortcode the shortcode of the emoji, without surrounding colons.
 * @property url the `mxc://` URL of the image. It's also the key of a reaction made with the emoji (MSC4027).
 * @property body a textual description of the emoji.
 */
@Immutable
data class CustomEmoji(
    val id: String,
    val shortcode: String,
    val url: String,
    val body: String,
)

/**
 * Returns the packs of custom emoji the picker should offer, in the order to show them.
 */
fun interface GetCustomEmojiPacks {
    suspend operator fun invoke(): Result<ImmutableList<CustomEmojiPack>>
}

/**
 * A [GetCustomEmojiPacks] that never returns any pack, for pickers that only offer the standard emojis.
 */
object EmptyGetCustomEmojiPacks : GetCustomEmojiPacks {
    override suspend fun invoke(): Result<ImmutableList<CustomEmojiPack>> = Result.success(persistentListOf())
}
