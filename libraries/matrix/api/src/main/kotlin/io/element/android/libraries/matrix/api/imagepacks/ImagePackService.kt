/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.matrix.api.imagepacks

import io.element.android.libraries.matrix.api.core.RoomId

/**
 * Gives access to the image packs (MSC2545) usable in a room: custom emoticons and stickers.
 */
interface ImagePackService {
    /**
     * The packs that can be used in the room [roomId]: first the ones the user enabled globally, then the room's own,
     * then the ones of the spaces the room is in. Only the stable `m.room.image_pack` events are read.
     */
    suspend fun availableImagePacks(roomId: RoomId): Result<List<ImagePack>>

    /**
     * The packs defined in the state of the room [roomId] itself.
     */
    suspend fun roomImagePacks(roomId: RoomId): Result<List<ImagePack>>
}
