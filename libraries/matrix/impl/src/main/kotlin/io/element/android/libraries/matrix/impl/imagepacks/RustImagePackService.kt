/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.matrix.impl.imagepacks

import io.element.android.libraries.core.extensions.runCatchingExceptions
import io.element.android.libraries.matrix.api.core.RoomId
import io.element.android.libraries.matrix.api.imagepacks.ImagePack
import io.element.android.libraries.matrix.api.imagepacks.ImagePackImage
import io.element.android.libraries.matrix.api.imagepacks.ImagePackService
import io.element.android.libraries.matrix.impl.media.map
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.matrix.rustcomponents.sdk.Client
import org.matrix.rustcomponents.sdk.Room
import org.matrix.rustcomponents.sdk.SpaceService
import org.matrix.rustcomponents.sdk.ImagePack as RustImagePack
import org.matrix.rustcomponents.sdk.ImagePackImage as RustImagePackImage

class RustImagePackService(
    private val innerClient: Client,
    private val innerSpaceService: SpaceService,
    private val sessionDispatcher: CoroutineDispatcher,
) : ImagePackService {
    override suspend fun availableImagePacks(roomId: RoomId): Result<List<ImagePack>> = withRoom(roomId) { room ->
        room.availableImagePacks(innerSpaceService).map { it.map() }
    }

    override suspend fun roomImagePacks(roomId: RoomId): Result<List<ImagePack>> = withRoom(roomId) { room ->
        room.roomImagePacks().map { it.map() }
    }

    private suspend fun <T> withRoom(roomId: RoomId, block: suspend (Room) -> T): Result<T> = withContext(sessionDispatcher) {
        runCatchingExceptions {
            val room = innerClient.getRoom(roomId.value) ?: error("Could not find room $roomId")
            room.use { block(it) }
        }
    }
}

internal fun RustImagePack.map(): ImagePack = ImagePack(
    roomId = RoomId(roomId),
    stateKey = stateKey,
    displayName = displayName,
    avatarUrl = avatarUrl,
    isEmoticonPack = isEmoticonPack,
    isStickerPack = isStickerPack,
    isEnabledGlobally = isEnabledGlobally,
    attribution = attribution,
    images = images.map { it.map() },
)

internal fun RustImagePackImage.map(): ImagePackImage = ImagePackImage(
    shortcode = shortcode,
    url = url,
    body = body,
    info = info?.map(),
)
