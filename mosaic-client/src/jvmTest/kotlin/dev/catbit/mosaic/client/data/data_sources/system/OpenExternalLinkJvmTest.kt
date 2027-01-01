package dev.catbit.mosaic.client.data.data_sources.system

import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.failureOf
import org.junit.Assume.assumeTrue
import java.awt.Desktop
import java.net.URISyntaxException
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.Test

/** A link that can be opened would open the browser of whoever runs the tests. */
class OpenExternalLinkJvmTest {

    @Test
    fun aLinkThatIsNotAnAddressFails() = coroutineTestCase {
        given { assumeTrue("needs a desktop", Desktop.isDesktopSupported()) }

        val failure = whenever { failureOf { openExternalLink("not an address") } }

        then { assertEquals("not an address", assertIs<URISyntaxException>(failure).input) }
    }
}
