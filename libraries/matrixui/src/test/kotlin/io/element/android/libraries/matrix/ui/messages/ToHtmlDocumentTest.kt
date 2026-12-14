/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2023-2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.matrix.ui.messages

import android.net.Uri
import com.google.common.truth.Truth.assertThat
import io.element.android.libraries.matrix.api.core.UserId
import io.element.android.libraries.matrix.api.permalink.PermalinkData
import io.element.android.libraries.matrix.api.permalink.PermalinkParser
import io.element.android.libraries.matrix.api.timeline.item.event.FormattedBody
import io.element.android.libraries.matrix.api.timeline.item.event.MessageFormat
import io.element.android.libraries.matrix.test.permalink.FakePermalinkParser
import io.element.android.tests.testutils.robolectric.RobolectricTest
import org.junit.Test

class ToHtmlDocumentTest : RobolectricTest() {
    @Test
    fun `toHtmlDocument - returns null if format is not HTML`() {
        val body = FormattedBody(
            format = MessageFormat.UNKNOWN,
            body = "Hello world"
        )

        val document = body.toHtmlDocument(permalinkParser = FakePermalinkParser())

        assertThat(document).isNull()
    }

    @Test
    fun `toHtmlDocument - returns a Document if the format is HTML`() {
        val body = FormattedBody(
            format = MessageFormat.HTML,
            body = "<p>Hello world</p>"
        )

        val document = body.toHtmlDocument(permalinkParser = FakePermalinkParser())
        assertThat(document).isNotNull()
        assertThat(document?.text()).isEqualTo("Hello world")
    }

    @Test
    fun `toHtmlDocument - returns a Document with a prefix if provided`() {
        val body = FormattedBody(
            format = MessageFormat.HTML,
            body = "<p>Hello world</p>"
        )

        val document = body.toHtmlDocument(
            permalinkParser = FakePermalinkParser(),
            prefix = "@Jorge:"
        )
        assertThat(document).isNotNull()
        assertThat(document?.text()).isEqualTo("@Jorge: Hello world")
    }

    @Test
    fun `toHtmlDocument - if a mention is found without an '@' prefix, it will be added`() {
        val body = FormattedBody(
            format = MessageFormat.HTML,
            body = "Hey <a href='https://matrix.to/#/@alice:matrix.org'>Alice</a>!"
        )

        val document = body.toHtmlDocument(permalinkParser = object : PermalinkParser {
            override fun parse(uriString: String): PermalinkData {
                return PermalinkData.UserLink(UserId("@alice:matrix.org"))
            }
        })
        assertThat(document?.text()).isEqualTo("Hey @Alice!")
    }

    @Test
    fun `toHtmlDocument - if a mention is found with an '@' prefix, nothing will be done`() {
        val body = FormattedBody(
            format = MessageFormat.HTML,
            body = "Hey <a href='https://matrix.to/#/@alice:matrix.org'>@Alice</a>!"
        )

        val document = body.toHtmlDocument(permalinkParser = object : PermalinkParser {
            override fun parse(uriString: String): PermalinkData {
                return PermalinkData.UserLink(UserId("@alice:matrix.org"))
            }
        })
        assertThat(document?.text()).isEqualTo("Hey @Alice!")
    }

    @Test
    fun `toHtmlDocument - if a link is not a mention, nothing will be done for it`() {
        val body = FormattedBody(
            format = MessageFormat.HTML,
            body = "Hey <a href='https://matrix.org'>Alice</a>!"
        )

        val document = body.toHtmlDocument(permalinkParser = object : PermalinkParser {
            override fun parse(uriString: String): PermalinkData {
                return PermalinkData.FallbackLink(uri = Uri.parse("https://matrix.org"))
            }
        })
        assertThat(document?.text()).isEqualTo("Hey Alice!")
    }

    @Test
    fun `toHtmlDocument - returns null if the body only contains unsupported tags`() {
        val body = FormattedBody(
            format = MessageFormat.HTML,
            // Custom emoticons are supported, see the tests below, but not other media
            body = """<video src="mxc://matrix.org/aVideo"></video><img src="https://example.org/anImage.png" />"""
        )

        val document = body.toHtmlDocument(permalinkParser = FakePermalinkParser())

        assertThat(document).isNull()
    }

    @Test
    fun `toHtmlDocument - returns a Document if some text survives next to unsupported tags`() {
        val body = FormattedBody(
            format = MessageFormat.HTML,
            body = """Look at this <img src="mxc://matrix.org/anImage" alt="cat" />!"""
        )

        val document = body.toHtmlDocument(permalinkParser = FakePermalinkParser())

        assertThat(document?.text()).isEqualTo("Look at this !")
    }

    @Test
    fun `toHtmlDocument - keeps the mx-reply element so its contents can be stripped later`() {
        val body = FormattedBody(
            format = MessageFormat.HTML,
            body = "<mx-reply><blockquote>In reply to</blockquote></mx-reply>Hello world"
        )

        val document = body.toHtmlDocument(permalinkParser = FakePermalinkParser())

        assertThat(document?.getElementsByTag("mx-reply")?.single()?.text()).isEqualTo("In reply to")
    }

    @Test
    fun `toHtmlDocument - keeps custom emoticons from the media repository only`() {
        val body = FormattedBody(
            format = MessageFormat.HTML,
            body = """Hi <img data-mx-emoticon src="mxc://example.org/a" alt=":a:" onerror="x">""" +
                """<img data-mx-emoticon src="https://evil.example/b.png" alt=":b:">""",
        )

        val document = body.toHtmlDocument(permalinkParser = FakePermalinkParser())!!
        val images = document.select("img")
        assertThat(images).hasSize(2)
        assertThat(images[0].attr("src")).isEqualTo("mxc://example.org/a")
        assertThat(images[0].hasAttr("data-mx-emoticon")).isTrue()
        assertThat(images[0].hasAttr("onerror")).isFalse()
        assertThat(images[1].hasAttr("src")).isFalse()
        assertThat(document.hasEmoticons()).isTrue()
    }

    @Test
    fun `toHtmlDocument - a body made of a custom emoticon only is not dropped`() {
        val body = FormattedBody(
            format = MessageFormat.HTML,
            body = """<img data-mx-emoticon src="mxc://example.org/a" alt=":a:">""",
        )

        assertThat(body.toHtmlDocument(permalinkParser = FakePermalinkParser())).isNotNull()
    }

    @Test
    fun `withImagesAsText - replaces images with their alt text and leaves the original alone`() {
        val document = FormattedBody(
            format = MessageFormat.HTML,
            body = """Hi <img data-mx-emoticon src="mxc://example.org/a" alt=":a:">!""",
        ).toHtmlDocument(permalinkParser = FakePermalinkParser())!!

        val withText = document.withImagesAsText()
        assertThat(withText.select("img")).isEmpty()
        assertThat(withText.text()).isEqualTo("Hi :a:!")
        assertThat(document.select("img")).hasSize(1)
    }
}
