/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.messages.impl.imagepacks

import io.element.android.libraries.emoji.api.custom.CustomEmoji
import io.element.android.libraries.emoji.api.custom.CustomEmojiPack
import io.element.android.libraries.emoji.api.custom.GetCustomEmojiPacks
import io.element.android.libraries.matrix.api.core.RoomId
import io.element.android.libraries.matrix.api.imagepacks.ImagePack
import io.element.android.libraries.matrix.api.imagepacks.ImagePackService
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/**
 * The custom emoji packs (MSC2545 image packs used as emoticons) that can be used in the room [roomId].
 */
class RoomCustomEmojiPacks(
    private val imagePackService: ImagePackService,
    private val roomId: RoomId,
) : GetCustomEmojiPacks {
    override suspend fun invoke(): Result<ImmutableList<CustomEmojiPack>> {
        return imagePackService.availableImagePacks(roomId).map { packs ->
            packs.filter { it.isEmoticonPack }.map { it.toCustomEmojiPack() }.toImmutableList()
        }
    }
}

internal fun ImagePack.toCustomEmojiPack() = CustomEmojiPack(
    id = id,
    name = displayName ?: stateKey,
    avatarUrl = avatarUrl,
    emojis = images.map { image ->
        CustomEmoji(
            id = "$id/${image.shortcode}",
            shortcode = image.shortcode,
            url = image.url,
            body = image.body,
        )
    }.toImmutableList(),
)
