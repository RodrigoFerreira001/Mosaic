package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.file.GetFile
import dev.catbit.mosaic.server.builder.event.builders.file.SaveFile
import dev.catbit.mosaic.server.builder.event.builders.file.platformFile
import dev.catbit.mosaic.server.builder.event.builders.image.TakePicture
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import java.io.ByteArrayInputStream
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class DeviceFakesDetailTest {

    private fun server() = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                Button(
                    id = "photo",
                    text = "Photo",
                    events = {
                        TakePicture(
                            id = "camera",
                            trigger = EventTriggers.onClick(),
                            events = { SaveFile(id = "save", trigger = EventTriggers.onSuccess(), fileName = "photo.png", overrideIfExists = true) }
                        )
                    }
                )
                Button(
                    id = "read",
                    text = "Read",
                    events = { GetFile(id = "read", trigger = EventTriggers.onClick(), fileName = "photo.png", outputType = platformFile()) }
                )
                Button(
                    id = "read_missing",
                    text = "Read missing",
                    events = { GetFile(id = "read_missing", trigger = EventTriggers.onClick(), fileName = "nothing.png", outputType = platformFile()) }
                )
            }
        }
    }

    private fun MosaicTestSession.fired(eventId: String) =
        timeline.entries.filterIsInstance<TimelineEntry.TriggerFired>().filter { it.eventId == eventId }.map { it.triggerName }

    @Test
    fun `a camera without a configured image takes a small blank picture, saved without a quota`() = mosaicTestCase(server()) {
        given {
            start()
            tile("photo").click()
            waitForIdle()
        }

        val picture = whenever { ImageIO.read(ByteArrayInputStream(assertNotNull(savedFile("photo.png")))) }

        then {
            assertEquals(4 to 4, picture.width to picture.height)
            assertEquals(listOf("OnSuccess"), fired("save"))
        }
    }

    @Test
    fun `saving over a file counts only the growth against the quota`() = mosaicTestCase(server()) {
        given {
            start()
            resources.camera(available = true, image = ByteArray(5_000) { 1 })
            tile("photo").click()
            waitForIdle()
            resources.diskQuota(resources.diskUsedBytes + 1_000)
        }

        whenever {
            tile("photo").click()
            waitForIdle()
        }

        then { assertEquals(listOf("OnSuccess", "OnSuccess"), fired("save")) }
    }

    @Test
    fun `a saved file can be read back as a platform file, and a missing one is not found`() = mosaicTestCase(server()) {
        given {
            start()
            tile("photo").click()
            waitForIdle()
        }

        whenever {
            tile("read").click()
            tile("read_missing").click()
            waitForIdle()
        }

        then {
            assertEquals(listOf("OnSuccess"), fired("read"))
            assertEquals(listOf("OnFailure"), fired("read_missing"))
        }
    }

    @Test
    fun `a session that never starts closes without a database to close`() = mosaicTestCase(server()) {
        val screen = whenever { currentScreen }

        then { assertNull(screen) }
    }
}
