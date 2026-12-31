package dev.catbit.mosaic.sample.server.testing_guide

import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.testingPages
import dev.catbit.mosaic.sample.server.sampleTest
import dev.catbit.mosaic.server.test.MosaicTestSession
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TestingGuideNavigationTest {

    private val page = testingPages.first()

    private fun MosaicTestSession.openTheFirstPage() {
        start()
        openDeepLink("home/testing")
        waitForIdle()
        tile("doc_card_${page.id}").scrollTo().click()
        waitForIdle()
    }

    @Test
    fun `a guide page opens from the Testing hub`() = sampleTest {
        whenever { openTheFirstPage() }

        then {
            assertEquals(listOf("home", "docPage"), backStack)
            assertEquals(page.id, requests.toScreen("docPage").last().queryParameter("page"))
        }
    }

    @Test
    fun `back from a guide page returns to the hub`() = sampleTest {
        given { openTheFirstPage() }

        val went = whenever { back().also { waitForIdle() } }

        then {
            assertTrue(went)
            assertEquals(listOf("home"), backStack)
            assertEquals("testing", backStack("home").last())
            tile("testing_screen_root").assertExists()
        }
    }

    @Test
    fun `every guide page opens by its docs link`() = sampleTest {
        given { start() }

        forEachCase(testingPages.associateBy { it.id }) { (id, page) ->
            whenever {
                openDeepLink("docs/$id")
                waitForIdle()
            }

            then {
                assertEquals("docPage", currentScreen)
                assertEquals(id, requests.toScreen("docPage").last().queryParameter("page"))
                tile("doc_page_root").assertText(page.title, substring = true)
            }
        }
    }
}
