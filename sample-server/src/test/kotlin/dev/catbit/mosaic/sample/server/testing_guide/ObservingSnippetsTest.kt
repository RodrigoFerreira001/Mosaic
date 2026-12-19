package dev.catbit.mosaic.sample.server.testing_guide

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.ASSERT_IN_ORDER_OUTPUT
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.GOLDEN_FILES_OUTPUT
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.GOLDEN_MISMATCH_OUTPUT
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.MISSING_GOLDEN_OUTPUT
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.REQUESTS_DESCRIBE_OUTPUT
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.TIMELINE_DESCRIBE_OUTPUT
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.TIMELINE_STEPS_OUTPUT
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.data.segmentedDataBase
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitUpdateData
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.graph.Graph
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.test.GoldenConfig
import dev.catbit.mosaic.server.test.GoldenTolerance
import dev.catbit.mosaic.server.test.NetworkProfile
import dev.catbit.mosaic.server.test.Origin
import dev.catbit.mosaic.server.test.TimelineEntry
import dev.catbit.mosaic.server.test.lambdaServer
import dev.catbit.mosaic.server.test.mosaicTest
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ObservingSnippetsTest {

    // region requests/log
    @Test
    fun `the request log holds every request with its timing and outcome`() =
        mosaicTest(checkoutServer(), network = NetworkProfile.fourG) {
            start()
            tile("checkout").click()
            waitForIdle()

            val order = requests.assertRequested("/orders", times = 1)
            assertEquals("POST", order.method)
            assertEquals("""{"items":2}""", order.bodyText)
            assertEquals(200, order.status)
            assertTrue(order.matched)
            assertTrue(order.finishedAt!! > order.sentAt)
            order.assertHeader("x-mosaic-platform-name", "Android")
            order.assertMosaicHeaders(platformName = "Android", locale = "en-US")

            requests.assertNotRequested("/refunds")
            assertEquals(1, requests.toScreen("done").size)
            assertEquals(emptyList(), requests.unmatched)
        }
    // endregion

    @Test
    fun `describe lists every request with its outcome`() = mosaicTest(checkoutServer(), network = NetworkProfile.fourG) {
        start()
        tile("checkout").click()
        waitForIdle()
        assertEquals(REQUESTS_DESCRIBE_OUTPUT, requests.describe().trimIndent())
    }

    // region timeline/steps
    private fun likeServer() = lambdaServer {
        graph { Graph(startEntryId = "post") { entry("post"); entry("liked") } }
        screen("post") {
            Screen(id = "post") {
                Column(id = "post_root") {
                    Button(
                        id = "like",
                        text = "Like",
                        events = {
                            UpdateData(
                                id = "save_like",
                                trigger = EventTriggers.onClick(),
                                updates = { update(plainDataBase(), explicitUpdateData("liked", true)) },
                                events = {
                                    Navigate(id = "open_liked", trigger = EventTriggers.onSuccess(), destination = "liked", navigatorId = "root")
                                }
                            )
                        }
                    )
                }
            }
        }
        screen("liked") { Screen(id = "liked") { SimpleText(id = "liked_title", text = "Liked") } }
    }

    @Test
    fun `the timeline lists what ran, in order, with what started it`() = mosaicTest(likeServer()) {
        start()
        tile("like").click()
        waitForIdle()

        timeline.assertInOrder("tile:like:OnClick", "start:save_like", "trigger:save_like:OnSuccess", "start:open_liked")
        assertEquals(listOf("save_like", "open_liked"), timeline.startedEventIds.filter { it in setOf("save_like", "open_liked") })

        val started = timeline.entries.filterIsInstance<TimelineEntry.EventStarted>().associateBy { it.eventId }
        assertEquals(Origin.Tile("like"), started.getValue("save_like").origin)
        assertEquals(Origin.Event("save_like"), started.getValue("open_liked").origin)
        assertEquals("UpdateData", started.getValue("save_like").eventType)
        assertTrue("end:save_like" in timeline.steps(includeFinished = true))
    }
    // endregion

    @Test
    fun `steps and describe, as the showroom shows them`() = mosaicTest(likeServer()) {
        start()
        tile("like").click()
        waitForIdle()
        assertEquals(TIMELINE_STEPS_OUTPUT, timeline.steps(includeFinished = true).joinToString("\n"))
        assertEquals(TIMELINE_DESCRIBE_OUTPUT, timeline.describe().trimIndent())
    }

    @Test
    fun `assertInOrder fails naming the missing step`() = mosaicTest(likeServer()) {
        start()
        tile("like").click()
        waitForIdle()
        val error = assertFailsWith<AssertionError> { timeline.assertInOrder("start:open_liked", "start:save_like") }
        assertEquals(ASSERT_IN_ORDER_OUTPUT, error.message!!)
    }

    // region timeline/origin
    private fun reactionsServer() = lambdaServer {
        graph { Graph(startEntryId = "reactions") { entry("reactions") } }
        screen("reactions") {
            Screen(id = "reactions") {
                Column(id = "reactions_root") {
                    Button(id = "like", text = "Like", events = {
                        UpdateData(id = "save_like", trigger = EventTriggers.onClick(), updates = { update(plainDataBase(), explicitUpdateData("reaction", "like")) })
                    })
                    Button(id = "love", text = "Love", events = {
                        UpdateData(id = "save_love", trigger = EventTriggers.onClick(), updates = { update(plainDataBase(), explicitUpdateData("reaction", "love")) })
                    })
                    Button(id = "share", text = "Share")
                }
            }
        }
    }

    @Test
    fun `each tile is credited with its own events, and every trigger is recorded`() = mosaicTest(reactionsServer()) {
        start()
        tile("love").click()
        waitForIdle()
        tile("like").click()
        waitForIdle()
        tile("share").click()
        waitForIdle()

        val started = timeline.entries.filterIsInstance<TimelineEntry.EventStarted>().associateBy { it.eventId }
        assertEquals(Origin.Tile("love"), started.getValue("save_love").origin)
        assertEquals(Origin.Tile("like"), started.getValue("save_like").origin)
        assertEquals(Origin.Tile("mosaic::root"), started.getValue("reactions::getScreen").origin)
        timeline.assertInOrder("tile:love:OnClick", "start:save_love", "tile:like:OnClick", "start:save_like", "tile:share:OnClick")
    }
    // endregion

    // region saved/data
    private fun settingsServer() = lambdaServer {
        graph { Graph(startEntryId = "settings") { entry("settings") } }
        screen("settings") {
            Screen(id = "settings") {
                Column(id = "settings_root") {
                    Button(
                        id = "dark",
                        text = "Dark theme",
                        events = {
                            UpdateData(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update(plainDataBase(), explicitUpdateData("theme", "dark"))
                                    update(segmentedDataBase("profile"), explicitUpdateData("theme_changes", 1))
                                }
                            )
                        }
                    )
                }
            }
        }
    }

    @Test
    fun `seeded data is there on start, and what the app saves survives a process death`() = mosaicTest(settingsServer()) {
        seedPlainData("theme", "light")
        seedSegmentedData("profile", "name", "Ada")
        start()
        assertEquals("light", savedPlainData("theme"))

        tile("dark").click()
        waitForIdle()
        killAndRestore()

        assertEquals("settings", currentScreen)
        assertEquals("dark", savedPlainData("theme"))
        assertEquals("Ada", savedSegmentedData("profile", "name"))
        assertEquals(1, savedSegmentedData("profile", "theme_changes"))
        assertEquals(null, savedPlainData("missing"))
    }
    // endregion

    // region saved/lifecycle
    private fun lifecycleServer() = lambdaServer {
        graph { Graph(startEntryId = "player") { entry("player") } }
        screen("player") {
            Screen(
                id = "player",
                events = {
                    UpdateData(id = "paused", trigger = EventTriggers.onPause(), updates = { update(plainDataBase(), explicitUpdateData("state", "paused")) })
                    UpdateData(id = "resumed", trigger = EventTriggers.onResume(), updates = { update(plainDataBase(), explicitUpdateData("state", "playing")) })
                }
            ) { SimpleText(id = "player_title", text = "Player") }
        }
    }

    @Test
    fun `background and foreground fire the screen's lifecycle triggers`() = mosaicTest(lifecycleServer()) {
        start()
        sendToBackground()
        waitForIdle()
        assertEquals("paused", savedPlainData("state"))

        bringToForeground()
        waitForIdle()
        assertEquals("playing", savedPlainData("state"))
        val lifecycle = timeline.steps().filter { it.startsWith("tile:mosaic::root:") }
        assertEquals(
            listOf("tile:mosaic::root:OnPause", "tile:mosaic::root:OnScreenStop", "tile:mosaic::root:OnScreenStart", "tile:mosaic::root:OnResume"),
            lifecycle.takeLast(4)
        )
    }
    // endregion

    // region goldens/compare
    @Test
    fun `the confirmation screen looks the same`() {
        val goldens = GoldenConfig(directory = Files.createTempDirectory("goldens").toFile(), record = true)
        mosaicTest(checkoutServer()) {
            start()
            tile("checkout").click()
            waitForIdle()
            assertScreenMatchesGolden("confirmation", config = goldens)
            tile("thanks").assertMatchesGolden("thanks", tolerance = GoldenTolerance.Exact, config = goldens)

            val compare = goldens.copy(record = false)
            assertScreenMatchesGolden("confirmation", config = compare)
            assertEquals(824 to 1830, capture().width to capture().height)
        }
    }
    // endregion

    @Test
    fun `a missing golden and a different capture fail with what to do`() {
        val directory = Files.createTempDirectory("goldens").toFile()
        val goldens = GoldenConfig(directory = directory, record = false)
        mosaicTest(checkoutServer()) {
            start()
            val missing = assertFailsWith<AssertionError> { assertScreenMatchesGolden("cart", config = goldens) }
            assertEquals(MISSING_GOLDEN_OUTPUT, missing.message!!.withoutPaths(directory))

            assertScreenMatchesGolden("cart", config = goldens.copy(record = true))
            tile("checkout").click()
            waitForIdle()
            val different = assertFailsWith<AssertionError> { assertScreenMatchesGolden("cart", config = goldens) }
            assertEquals(GOLDEN_MISMATCH_OUTPUT.withoutRatios(), different.message!!.withoutPaths(directory).withoutRatios())
            val files = directory.walk().filter { it.isFile }.map { it.relativeTo(directory).path.replace(OS_FOLDER, "<os>/") }.sorted()
            assertEquals(GOLDEN_FILES_OUTPUT, files.joinToString("\n"))
        }
        File(directory.path).deleteRecursively()
    }

    private fun String.withoutPaths(directory: File) = replace(directory.path, "<goldens>").replace(OS_FOLDER, "<os>/")

    private fun String.withoutRatios() = replace(Regex("""\d+\.\d+%"""), "#%")

    private companion object {
        val OS_FOLDER = Regex("(macos|linux|windows)/")
    }
}
