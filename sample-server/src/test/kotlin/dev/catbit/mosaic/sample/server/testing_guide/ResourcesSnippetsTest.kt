package dev.catbit.mosaic.sample.server.testing_guide

import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema.Permissions
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.incomingUpdateData
import dev.catbit.mosaic.server.builder.event.builders.file.SaveFile
import dev.catbit.mosaic.server.builder.event.builders.image.TakePicture
import dev.catbit.mosaic.server.builder.event.builders.networking.DownloadFileToDisk
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.event.builders.security.RequestPermission
import dev.catbit.mosaic.server.builder.event.builders.system.CheckIfHasInternetConnection
import dev.catbit.mosaic.server.builder.graph.Graph
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.test.DeviceResources
import dev.catbit.mosaic.server.test.MosaicTestSession
import dev.catbit.mosaic.server.test.TestResponse
import dev.catbit.mosaic.server.test.lambdaServer
import dev.catbit.mosaic.server.test.mosaicTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ResourcesSnippetsTest {

    // region resources/server
    private fun deviceServer() = lambdaServer {
        graph { Graph(startEntryId = "device") { entry("device") } }
        screen("device") {
            Screen(id = "device") {
                Column(id = "device_root") {
                    Button(
                        id = "photo",
                        text = "Photo",
                        events = {
                            TakePicture(
                                id = "camera",
                                trigger = EventTriggers.onClick(),
                                events = { SaveFile(id = "save_photo", trigger = EventTriggers.onSuccess(), fileName = "photo.png", overrideIfExists = true) }
                            )
                        }
                    )
                    Button(
                        id = "video",
                        text = "Video",
                        events = {
                            DownloadFileToDisk(
                                id = "fetch_video",
                                trigger = EventTriggers.onClick(),
                                url = "https://cdn.example.com/video.bin",
                                method = httpGet(),
                                targetFileName = "video.bin"
                            )
                        }
                    )
                    Button(
                        id = "catalog",
                        text = "Catalog",
                        events = {
                            SendNetworkRequest(
                                id = "fetch_catalog",
                                trigger = EventTriggers.onClick(),
                                url = "https://api.example.com/catalog",
                                method = httpGet(),
                                events = {
                                    UpdateData(id = "store_catalog", trigger = EventTriggers.onSuccess(), updates = { update(plainDataBase(), incomingUpdateData()) })
                                }
                            )
                        }
                    )
                    Button(
                        id = "location",
                        text = "Location",
                        events = { RequestPermission(id = "ask_location", trigger = EventTriggers.onClick(), permissions = listOf(Permissions.LOCATION)) }
                    )
                    Button(
                        id = "online",
                        text = "Online?",
                        events = { CheckIfHasInternetConnection(id = "check_online", trigger = EventTriggers.onClick()) }
                    )
                }
            }
        }
        route("GET", "/video.bin") { TestResponse(status = 200, body = ByteArray(50_000)) }
        route("GET", "/catalog") { TestResponse.json("""{"catalog":"${"x".repeat(1_000_000)}"}""") }
    }

    private fun MosaicTestSession.tap(id: String) {
        tile(id).click()
        waitForIdle()
    }

    private fun MosaicTestSession.fired(eventId: String) =
        timeline.steps().filter { it.startsWith("trigger:$eventId:") }.map { it.substringAfterLast(":") }
    // endregion

    // region resources/disk
    @Test
    fun `over the disk quota, saving and downloading fail and leave no file`() = mosaicTest(deviceServer()) {
        start()
        resources.camera(available = true, image = ByteArray(5_000) { 1 })
        resources.diskQuota(resources.diskUsedBytes + 1_000)

        tap("photo")
        assertEquals(listOf("OnFailure"), fired("save_photo"))
        assertNull(savedFile("photo.png"))

        tap("video")
        assertEquals("OnInsufficientDiskSpace", fired("fetch_video").last())
        assertNull(savedFile("video.bin"))

        resources.diskQuota(null)
        tap("photo")
        assertEquals(listOf("OnFailure", "OnSuccess"), fired("save_photo"))
        assertContentEquals(ByteArray(5_000) { 1 }, savedFile("photo.png"))
    }

    @Test
    fun `the database gets the space left when it opens`() =
        mosaicTest(deviceServer(), resources = DeviceResources(diskQuotaBytes = 400_000)) {
            start()
            tap("catalog")
            assertEquals(listOf("OnFailure"), fired("store_catalog"))
            assertNull(savedPlainData("catalog"))
        }
    // endregion

    // region resources/permissions
    @Test
    fun `a denied permission fires OnPermissionsDenied, and granting it lets it through`() = mosaicTest(
        deviceServer(),
        resources = DeviceResources(deniedPermissions = setOf(Permissions.LOCATION))
    ) {
        start()
        tap("location")
        assertEquals(listOf("OnPermissionsDenied", "OnFailure"), fired("ask_location"))

        resources.grant(Permissions.LOCATION)
        tap("location")
        assertEquals(listOf("OnPermissionsAcquired", "OnSuccess"), fired("ask_location").drop(2))
    }
    // endregion

    // region resources/camera
    @Test
    fun `without a camera the picture fails, with one it returns the image`() = mosaicTest(
        deviceServer(),
        resources = DeviceResources(cameraAvailable = false)
    ) {
        start()
        tap("photo")
        assertEquals(listOf("OnFailure"), fired("camera"))

        val image = byteArrayOf(7, 7, 7)
        resources.camera(available = true, image = image)
        tap("photo")
        assertContentEquals(image, savedFile("photo.png"))
    }
    // endregion

    // region resources/connectivity
    @Test
    fun `without connectivity every request is refused`() = mosaicTest(deviceServer()) {
        start()
        resources.connectivity(false)
        tap("online")
        tap("catalog")
        assertEquals(listOf("OnStart", "OnFailure"), fired("check_online"))
        assertEquals("Connection refused: the device has no connectivity (simulated)", requests.to("/catalog").single().failure)

        resources.connectivity(true)
        tap("online")
        assertEquals(listOf("OnStart", "OnFailure", "OnStart", "OnSuccess"), fired("check_online"))
    }
    // endregion
}
