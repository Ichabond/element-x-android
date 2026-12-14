/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2023-2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.matrix.ui.messages

import io.element.android.libraries.matrix.api.permalink.PermalinkData
import io.element.android.libraries.matrix.api.permalink.PermalinkParser
import io.element.android.libraries.matrix.api.timeline.item.event.FormattedBody
import io.element.android.libraries.matrix.api.timeline.item.event.MessageFormat
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Document.OutputSettings
import org.jsoup.nodes.Element
import org.jsoup.nodes.TextNode
import org.jsoup.safety.Safelist

/**
 * Converts the HTML string [FormattedBody.body] to a [Document] by parsing it.
 * If the message is not formatted, the format is not [MessageFormat.HTML], or nothing renderable is left once the
 * unsupported tags have been removed, we return `null` so that the plain text body is used instead.
 *
 * This will also make sure mentions are prefixed with `@`.
 *
 * @param permalinkParser the parser to use to parse the mentions.
 * @param prefix if not null, the prefix will be inserted at the beginning of the message.
 */
fun FormattedBody.toHtmlDocument(
    permalinkParser: PermalinkParser,
    prefix: String? = null,
): Document? {
    return takeIf { it.format == MessageFormat.HTML }?.body
        // Trim whitespace at the end to avoid having wrong rendering of the message.
        // We don't trim the start in case it's used as indentation.
        ?.trimEnd()
        ?.let { formattedBody ->
            val dom = if (prefix != null) {
                CustomHtmlToDomParser.document("$prefix $formattedBody")
            } else {
                CustomHtmlToDomParser.document(formattedBody)
            }

            // Prepend `@` to mentions
            fixMentions(dom, permalinkParser)

            dom.takeIf { it.text().isNotBlank() || it.hasEmoticons() }
        }
}

/**
 * The CSS selector of the custom emoticons (MSC2545 image packs) in a formatted body: `<img data-mx-emoticon src="mxc://...">`.
 */
const val EMOTICON_SELECTOR = "img[data-mx-emoticon][src^=mxc://]"

/**
 * Whether the [Document] contains custom emoticons, see [EMOTICON_SELECTOR].
 */
fun Document.hasEmoticons(): Boolean = selectFirst(EMOTICON_SELECTOR) != null

/**
 * Returns the text to show in place of a custom emoticon or an inline image where it can't be drawn: its `alt` text, else its `title`.
 */
fun Element.imageFallbackText(): String = attr("alt").ifBlank { attr("title") }

/**
 * Returns this [Document], or a copy of it where images are replaced with their alt text if it has any.
 * To be used where images can't be drawn, like when converting the HTML to spans.
 */
fun Document.withImagesAsText(): Document {
    if (selectFirst("img") == null) return this
    return clone().apply {
        select("img").forEach { it.replaceWith(TextNode(it.imageFallbackText())) }
    }
}

private fun fixMentions(
    dom: Document,
    permalinkParser: PermalinkParser,
) {
    val links = dom.getElementsByTag("a")
    links.forEach {
        if (it.hasAttr("href")) {
            val link = permalinkParser.parse(it.attr("href"))
            if (link is PermalinkData.UserLink && !it.text().startsWith("@")) {
                it.prependText("@")
            }
        }
    }
}

private object HtmlToDomCleaner {
    fun clean(html: String): String {
        val outputSettings = OutputSettings().prettyPrint(false).indentAmount(0)
        return Jsoup.clean(html, "", safeList, outputSettings)
    }

    private val safeList = Safelist()
        .addTags(
            "a",
            "b",
            "strong",
            "i",
            "em",
            "u",
            "del",
            "code",
            "ul",
            "ol",
            "li",
            "pre",
            "blockquote",
            "p",
            "br",
            "h1",
            "h2",
            "h3",
            "h4",
            "h5",
            "h6",
            // Add custom `mx-reply` tag, even if it's just to remove its contents from the plain text version of the message
            "mx-reply",
            // Custom emoticons (MSC2545 image packs), see EMOTICON_SELECTOR
            "img",
        )
        .addAttributes("img", "src", "alt", "title", "height", "width", "data-mx-emoticon")
        // Only allow images from the media repository: other images would leak the user's IP address to their server
        .addProtocols("img", "src", "mxc")
        .addAttributes("a", "href", "data-mention-type", "contenteditable")
        .addAttributes("ol", "start")
}

/** Custom Html to DOM parser, based on the one included in the rich text editor library. */
private object CustomHtmlToDomParser {
    fun document(html: String): Document {
        return Jsoup.parse(HtmlToDomCleaner.clean(html))
    }
}
