package dev.catbit.mosaic.sample.server.testing_guide

import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.testingPages
import dev.catbit.mosaic.sample.server.sampleTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TestingGuideNavigationTest {

    @Test
    fun `a guide page opens from the Testing hub and back returns to the hub`() = sampleTest {
        start()
        openDeepLink("home/testing")
        waitForIdle()
        val page = testingPages.first()

        tile("doc_card_${page.id}").scrollTo().click()
        waitForIdle()

        assertEquals(listOf("home", "docPage"), backStack)
        assertEquals(page.id, requests.toScreen("docPage").last().queryParameter("page"))
        assertTrue(back())
        waitForIdle()
        assertEquals(listOf("home"), backStack)
        assertEquals("testing", backStack("home").last())
        tile("testing_screen_root").assertExists()
    }

    @Test
    fun `every guide page opens by its docs link`() = sampleTest {
        start()
        testingPages.forEach { page ->
            openDeepLink("docs/${page.id}")
            waitForIdle()
            assertEquals("docPage", currentScreen, page.id)
            assertEquals(page.id, requests.toScreen("docPage").last().queryParameter("page"), page.id)
            tile("doc_page_root").assertText(page.title, substring = true)
        }
    }
}
