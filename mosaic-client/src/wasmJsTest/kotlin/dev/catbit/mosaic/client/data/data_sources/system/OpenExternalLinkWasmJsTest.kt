@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.catbit.mosaic.client.data.data_sources.system

import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.failureOf
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.BeforeTest
import kotlin.test.Test

@JsFun("() => { window.__mosaicOpen = { open: window.open, calls: [] }; window.open = (...args) => { window.__mosaicOpen.calls.push(args.slice(0, 2).join(' ')); return window.__mosaicOpen.blocked ? null : window; }; }")
private external fun recordOpen()

@JsFun("() => { window.open = window.__mosaicOpen.open; }")
private external fun restoreOpen()

@JsFun("() => { window.__mosaicOpen.blocked = true; }")
private external fun blockTabs()

@JsFun("() => window.__mosaicOpen.calls.join()")
private external fun opened(): String

class OpenExternalLinkWasmJsTest {

    @BeforeTest
    fun record() = recordOpen()

    @AfterTest
    fun restore() = restoreOpen()

    @Test
    fun aLinkOpensInATabOfItsOwn() = coroutineTestCase {
        whenever { openExternalLink("https://example.test/page?x=1#top") }

        then { assertEquals("https://example.test/page?x=1#top _blank", opened()) }
    }

    @Test
    fun aTabTheBrowserBlocksFails() = coroutineTestCase {
        given { blockTabs() }

        val failure = whenever { failureOf { openExternalLink("https://example.test") } }

        then { assertEquals("The browser blocked the tab of 'https://example.test'", failure?.message) }
    }
}
