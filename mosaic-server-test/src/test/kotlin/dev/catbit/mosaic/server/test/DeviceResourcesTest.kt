package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema.Permissions
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.file.DeleteFiles
import dev.catbit.mosaic.server.builder.event.builders.file.SaveFile
import dev.catbit.mosaic.server.builder.event.builders.file.singleFile
import dev.catbit.mosaic.server.builder.event.builders.image.TakePicture
import dev.catbit.mosaic.server.builder.event.builders.networking.DownloadFileToDisk
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.event.builders.security.RequestPermission
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.incomingUpdateData
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DeviceResourcesTest {

    private fun EventSchemaBuilderScope.savePhoto(id: String, fileName: String) = TakePicture(
        id = "${id}_camera",
        trigger = EventTriggers.onClick(),
        events = { SaveFile(id = id, trigger = EventTriggers.onSuccess(), fileName = fileName, overrideIfExists = true) }
    )

    private fun server() = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                Button(id = "save_a", text = "Save A", events = { savePhoto("save_a", "a.bin") })
                Button(id = "save_b", text = "Save B", events = { savePhoto("save_b", "b.bin") })
                Button(
                    id = "delete_a",
                    text = "Delete A",
                    events = { DeleteFiles(id = "delete_a", trigger = EventTriggers.onClick(), target = singleFile("a.bin")) }
                )
                Button(
                    id = "download",
                    text = "Download",
                    events = {
                        DownloadFileToDisk(
                            id = "download",
                            trigger = EventTriggers.onClick(),
                            url = "https://cdn.example.com/big.bin",
                            method = httpGet(),
                            targetFileName = "big.bin"
                        )
                    }
                )
                Button(
                    id = "ask_camera",
                    text = "Ask camera",
                    events = { RequestPermission(id = "ask_camera", trigger = EventTriggers.onClick(), permissions = listOf(Permissions.CAMERA)) }
                )
                Button(
                    id = "store_big",
                    text = "Store big",
                    events = {
                        SendNetworkRequest(
                            id = "fetch_big",
                            trigger = EventTriggers.onClick(),
                            url = "https://api.example.com/big.json",
                            method = httpGet(),
                            events = {
                                UpdateData(
                                    id = "store_big",
                                    trigger = EventTriggers.onSuccess(),
                                    updates = { update(plainDataBase(), incomingUpdateData()) }
                                )
                            }
                        )
                    }
                )
                Button(
                    id = "ping",
                    text = "Ping",
                    events = {
                        SendNetworkRequest(id = "ping", trigger = EventTriggers.onClick(), url = "https://api.example.com/ping", method = httpGet())
                    }
                )
            }
        }
        route("GET", "/big.bin") { TestResponse(status = 200, body = ByteArray(50_000)) }
        route("GET", "/big.json") { TestResponse.json("""{"big":"${"x".repeat(1_000_000)}"}""") }
        route("GET", "/ping") { TestResponse.json("{}") }
    }

    private fun MosaicTestSession.fired(eventId: String) =
        timeline.entries.filterIsInstance<TimelineEntry.TriggerFired>().filter { it.eventId == eventId }.map { it.triggerName }

    private fun MosaicTestSession.tap(id: String) {
        tile(id).click()
        waitForIdle()
    }

    @Test
    fun `a save over the disk quota fails and leaves no file`() = mosaicTest(server()) {
        start()
        resources.camera(available = true, image = ByteArray(5_000) { 1 })
        resources.diskQuota(resources.diskUsedBytes + 1_000)
        tap("save_a")
        assertEquals(listOf("OnFailure"), fired("save_a"))
        assertNull(savedFile("a.bin"))
    }

    @Test
    fun `a save within the disk quota succeeds and the file holds the bytes`() = mosaicTest(server()) {
        start()
        val photo = ByteArray(500) { 2 }
        resources.camera(available = true, image = photo)
        resources.diskQuota(resources.diskUsedBytes + 1_000)
        tap("save_a")
        assertEquals(listOf("OnSuccess"), fired("save_a"))
        assertContentEquals(photo, savedFile("a.bin"))
    }

    @Test
    fun `space freed by deleting a file can be used by the next save`() = mosaicTest(server()) {
        start()
        resources.camera(available = true, image = ByteArray(5_000) { 3 })
        resources.diskQuota(resources.diskUsedBytes + 6_000)
        tap("save_a")
        tap("save_b")
        assertEquals(listOf("OnFailure"), fired("save_b"))
        tap("delete_a")
        tap("save_b")
        assertEquals(listOf("OnFailure", "OnSuccess"), fired("save_b"))
        assertNull(savedFile("a.bin"))
        assertNotNull(savedFile("b.bin"))
    }

    @Test
    fun `a download over the disk quota fires OnInsufficientDiskSpace and leaves no partial file`() = mosaicTest(server()) {
        start()
        resources.diskQuota(resources.diskUsedBytes + 10_000)
        tap("download")
        assertTrue("OnInsufficientDiskSpace" in fired("download"), timeline.describe())
        assertNull(savedFile("big.bin"))
    }

    @Test
    fun `a database write beyond the disk quota fails and saves nothing`() = mosaicTest(
        server(),
        resources = DeviceResources(diskQuotaBytes = 400_000)
    ) {
        start()
        tap("store_big")
        assertTrue("OnSuccess" in fired("fetch_big"), timeline.describe())
        assertEquals(listOf("OnFailure"), fired("store_big"))
        assertNull(savedPlainData("big"))
    }

    @Test
    fun `a denied permission fires the denied and failure triggers, and granting it lets it through`() = mosaicTest(
        server(),
        resources = DeviceResources(deniedPermissions = setOf(Permissions.CAMERA))
    ) {
        start()
        tap("ask_camera")
        assertEquals(listOf("OnPermissionsDenied", "OnFailure"), fired("ask_camera"))
        resources.grant(Permissions.CAMERA)
        tap("ask_camera")
        assertEquals(listOf("OnPermissionsDenied", "OnFailure", "OnPermissionsAcquired", "OnSuccess"), fired("ask_camera"))
        resources.revoke(Permissions.CAMERA)
        tap("ask_camera")
        assertEquals(listOf("OnPermissionsDenied", "OnFailure"), fired("ask_camera").takeLast(2))
    }

    @Test
    fun `without a camera taking a picture fires its failure trigger`() = mosaicTest(
        server(),
        resources = DeviceResources(cameraAvailable = false)
    ) {
        start()
        tap("save_a")
        assertEquals(listOf("OnFailure"), fired("save_a_camera"))
        assertEquals(emptyList(), fired("save_a"))
    }

    @Test
    fun `without connectivity a request fails even on a good network profile`() = mosaicTest(server(), network = NetworkProfile.wifi) {
        start()
        resources.connectivity(false)
        tap("ping")
        assertTrue("OnFailure" in fired("ping"), timeline.describe())
        assertTrue(requests.to("/ping").single().failure!!.contains("no connectivity"))
        resources.connectivity(true)
        tap("ping")
        assertTrue("OnSuccess" in fired("ping"))
    }

    @Test
    fun `a quota too small to start returns from start on the failure screen at once`() {
        val startedAt = System.currentTimeMillis()
        mosaicTest(server(), resources = DeviceResources(diskQuotaBytes = 20_000)) {
            start()
            assertNull(currentScreen)
            assertTrue(requests.all.none { it.path == "/initialGraph" })
        }
        val real = System.currentTimeMillis() - startedAt
        assertTrue(real < 10_000, "took $real ms; the idle timeout is 15 000 ms")
    }
}
