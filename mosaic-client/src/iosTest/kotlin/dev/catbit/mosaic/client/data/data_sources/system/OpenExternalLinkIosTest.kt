package dev.catbit.mosaic.client.data.data_sources.system

import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.failureOf
import kotlin.test.assertEquals
import kotlin.test.Test

/** A link that can be opened needs a real app, which the tests of iOS do not have. */
class OpenExternalLinkIosTest {

    @Test
    fun aLinkThatIsNotAnAddressFails() = coroutineTestCase {
        val failure = whenever { failureOf { openExternalLink("http://host:port") } }

        then { assertEquals("'http://host:port' is not an address", failure?.message) }
    }
}
