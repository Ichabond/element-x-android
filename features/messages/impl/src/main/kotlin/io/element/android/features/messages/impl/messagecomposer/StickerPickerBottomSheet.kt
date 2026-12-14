/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.messages.impl.messagecomposer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.element.android.compound.theme.ElementTheme
import io.element.android.libraries.designsystem.theme.components.ModalBottomSheet
import io.element.android.libraries.designsystem.theme.components.Text
import io.element.android.libraries.matrix.api.imagepacks.ImagePack
import io.element.android.libraries.matrix.api.media.MediaSource
import io.element.android.libraries.matrixmedia.api.MediaRequestData

/**
 * Lets the user pick a sticker from the room's sticker packs (MSC2545 image packs), shown big as stickers are meant to be seen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StickerPickerBottomSheet(
    state: MessageComposerState,
    modifier: Modifier = Modifier,
) {
    if (!state.showStickerPicker) return
    ModalBottomSheet(
        modifier = modifier,
        onDismissRequest = { state.eventSink(MessageComposerEvent.DismissStickerPicker) },
        // The grid scrolls by itself
        scrollable = false,
    ) {
        LazyVerticalGrid(
            modifier = Modifier.navigationBarsPadding(),
            columns = GridCells.Adaptive(minSize = 88.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        ) {
            state.stickerPacks.forEach { pack ->
                item(key = pack.id, span = { GridItemSpan(maxLineSpan) }) {
                    StickerPackHeader(pack)
                }
                items(pack.images, key = { "${pack.id}/${it.shortcode}" }) { image ->
                    AsyncImage(
                        model = MediaRequestData(MediaSource(image.url), MediaRequestData.Kind.Content),
                        contentDescription = image.body,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .aspectRatio(1f)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { state.eventSink(MessageComposerEvent.SendSticker(image)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun StickerPackHeader(pack: ImagePack) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp)
    ) {
        Text(
            text = pack.displayName ?: pack.stateKey,
            style = ElementTheme.typography.fontBodyLgMedium,
            color = ElementTheme.colors.textPrimary,
        )
        pack.attribution?.let {
            Text(
                text = it,
                style = ElementTheme.typography.fontBodySmRegular,
                color = ElementTheme.colors.textSecondary,
            )
        }
    }
}
