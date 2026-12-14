/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.matrix.api.imagepacks

import io.element.android.libraries.matrix.api.core.RoomId
import io.element.android.libraries.matrix.api.media.ImageInfo

/**
 * An image pack (MSC2545, `m.room.image_pack`): custom emoticons and/or stickers defined in a room's state.
 *
 * @property roomId the room whose state defines the pack.
 * @property stateKey the state key of the pack's `m.room.image_pack` event, unique per room.
 * @property displayName the name of the pack, if it has one.
 * @property avatarUrl the `mxc://` URL of the pack's avatar, if it has one.
 * @property isEmoticonPack whether the pack's images can be used as custom emoji, in messages and reactions.
 * @property isStickerPack whether the pack's images can be sent as stickers.
 * @property isEnabledGlobally whether the user enabled the pack for every room (`m.image_pack.rooms`).
 * @property attribution who made the pack or where it comes from, if known.
 * @property images the images of the pack.
 */
data class ImagePack(
    val roomId: RoomId,
    val stateKey: String,
    val displayName: String?,
    val avatarUrl: String?,
    val isEmoticonPack: Boolean,
    val isStickerPack: Boolean,
    val isEnabledGlobally: Boolean,
    val attribution: String?,
    val images: List<ImagePackImage>,
) {
    /** A stable identifier for the pack, unique across rooms. */
    val id: String get() = "${roomId.value}/$stateKey"
}

/**
 * An image of an [ImagePack].
 *
 * @property shortcode the shortcode of the image, unique within its pack, without surrounding colons.
 * @property url the `mxc://` URL of the image.
 * @property body a textual description of the image, falling back to its shortcode.
 * @property info metadata about the image, if known.
 */
data class ImagePackImage(
    val shortcode: String,
    val url: String,
    val body: String,
    val info: ImageInfo?,
)
