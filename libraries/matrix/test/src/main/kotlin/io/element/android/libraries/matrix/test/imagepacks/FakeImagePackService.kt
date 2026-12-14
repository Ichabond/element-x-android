/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.matrix.test.imagepacks

import io.element.android.libraries.matrix.api.core.RoomId
import io.element.android.libraries.matrix.api.imagepacks.ImagePack
import io.element.android.libraries.matrix.api.imagepacks.ImagePackImage
import io.element.android.libraries.matrix.api.imagepacks.ImagePackService
import io.element.android.libraries.matrix.test.A_ROOM_ID

class FakeImagePackService(
    private val availableImagePacksResult: (RoomId) -> Result<List<ImagePack>> = { Result.success(emptyList()) },
    private val roomImagePacksResult: (RoomId) -> Result<List<ImagePack>> = { Result.success(emptyList()) },
) : ImagePackService {
    override suspend fun availableImagePacks(roomId: RoomId): Result<List<ImagePack>> = availableImagePacksResult(roomId)

    override suspend fun roomImagePacks(roomId: RoomId): Result<List<ImagePack>> = roomImagePacksResult(roomId)
}

fun anImagePack(
    roomId: RoomId = A_ROOM_ID,
    stateKey: String = "",
    displayName: String? = "Cats",
    avatarUrl: String? = null,
    isEmoticonPack: Boolean = true,
    isStickerPack: Boolean = false,
    isEnabledGlobally: Boolean = false,
    attribution: String? = null,
    images: List<ImagePackImage> = listOf(anImagePackImage()),
) = ImagePack(
    roomId = roomId,
    stateKey = stateKey,
    displayName = displayName,
    avatarUrl = avatarUrl,
    isEmoticonPack = isEmoticonPack,
    isStickerPack = isStickerPack,
    isEnabledGlobally = isEnabledGlobally,
    attribution = attribution,
    images = images,
)

fun anImagePackImage(
    shortcode: String = "cat_wave",
    url: String = "mxc://example.org/abc123",
    body: String = "a waving cat",
) = ImagePackImage(
    shortcode = shortcode,
    url = url,
    body = body,
    info = null,
)
