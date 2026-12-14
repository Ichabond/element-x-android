/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.emoji.api.picker

import io.element.android.libraries.architecture.Presenter
import io.element.android.libraries.emoji.api.custom.GetCustomEmojiPacks
import io.element.android.libraries.emoji.api.recentemojis.GetRecentEmojis

fun interface EmojiPickerPresenter : Presenter<EmojiPickerState> {
    /**
     * Creates a presenter for one picker instance.
     */
    fun interface Factory {
        /**
         * @param getRecentEmojis how the picker sources its recent tab; pass [io.element.android.libraries.emoji.api.recentemojis.EmptyGetRecentEmojis]
         * for a picker that should have no recent tab at all.
         * @param getCustomEmojiPacks the packs of custom emoji to offer after the recent tab, each as its own category; pass
         * [io.element.android.libraries.emoji.api.custom.EmptyGetCustomEmojiPacks] for a picker with the standard emojis only.
         */
        fun create(getRecentEmojis: GetRecentEmojis, getCustomEmojiPacks: GetCustomEmojiPacks): EmojiPickerPresenter
    }
}
