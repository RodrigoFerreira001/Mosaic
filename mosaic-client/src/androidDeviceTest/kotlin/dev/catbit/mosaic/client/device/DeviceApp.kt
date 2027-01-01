package dev.catbit.mosaic.client.device

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Insets
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.provider.MediaStore
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.schemas.event.events.file.SaveFileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update.UpdateData
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import org.koin.core.context.stopKoin
import java.io.File
import java.util.regex.Pattern

private const val TIMEOUT = 20_000L
private const val BUTTON = "button"

/** The app on the device and the system around it. */
class DeviceApp(private val scenario: ActivityScenario<DeviceAppActivity>) {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    val device: UiDevice = UiDevice.getInstance(instrumentation)
    val context: Context = instrumentation.targetContext

    fun shell(command: String): ByteArray =
        ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(command)).use { it.readBytes() }

    fun grant(permission: String) = instrumentation.uiAutomation.grantRuntimePermission(context.packageName, permission)

    /** What the app keeps under [name], where the file events write. */
    fun saved(name: String): ByteArray = File(context.filesDir, name).readBytes()

    /** Puts a file with [content] in the [collection] the system pickers show, and takes it away after [block]. */
    fun <T> withSharedFile(collection: Uri, name: String, type: String, content: ByteArray, block: () -> T): T {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, type)
        }
        val file = checkNotNull(resolver.insert(collection, values))
        try {
            checkNotNull(resolver.openOutputStream(file)).use { it.write(content) }
            return block()
        } finally {
            resolver.delete(file, null, null)
        }
    }

    /** What the system covers of the app's window, which is the whole screen. */
    fun covered(type: Int): Insets {
        var insets = Insets.NONE
        scenario.onActivity { insets = it.window.decorView.rootWindowInsets.getInsets(type) }
        return insets
    }

    fun find(selector: BySelector): UiObject2 = checkNotNull(device.wait(Until.findObject(selector), TIMEOUT)) {
        val shown = device.findObjects(By.pkg(Pattern.compile(".*"))).mapNotNull { it.text ?: it.contentDescription }
        "$selector is not on the screen, which shows $shown"
    }

    fun waitUntil(condition: () -> Boolean) {
        val end = SystemClock.uptimeMillis() + TIMEOUT
        while (!condition()) {
            check(SystemClock.uptimeMillis() < end) { "the system did not get there in $TIMEOUT ms" }
            SystemClock.sleep(50)
        }
    }

    fun tap(selector: BySelector) = find(selector).click()

    fun tapButton() = tap(By.text("Start"))

    /** Waits until the event has ended and the button says how. */
    fun assertEnds(outcome: String) {
        find(By.text("Ended: $outcome"))
    }
}

/** A listener that shows [outcome] on the button when [trigger] fires. */
fun ends(outcome: String, trigger: EventTrigger): EventSchema = UpdateTilesEventSchema(
    id = outcome,
    trigger = trigger,
    events = null,
    updates = persistentListOf(UpdateTilesEventSchema.Update(BUTTON, UpdateData.Inline(mapOf("text" to "Ended: $outcome"))))
)

/** A listener that keeps what [trigger] carries in the file [name] of the app and then shows that it did. */
fun saves(name: String, trigger: EventTrigger): EventSchema =
    SaveFileEventSchema("save", trigger, persistentListOf(ends("saved", EventTriggers.onSuccess())), name, overrideIfExists = true)

/** Runs [block] with the app open on a button that fires [event], built with the url of the device's own server. */
fun deviceTest(files: Map<String, ByteArray> = emptyMap(), event: (url: String) -> EventSchema, block: TestCase<DeviceApp>.() -> Unit) =
    deviceScreenTest(
        files = files,
        tile = { url ->
            ButtonTileSchema(
                id = BUTTON,
                events = persistentListOf(event(url)),
                style = StyleSchema.default(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                text = "Start"
            )
        },
        block = block
    )

/** Runs [block] with the app open on a screen with [tile], built with the url of the device's own server. */
fun deviceScreenTest(files: Map<String, ByteArray> = emptyMap(), tile: (url: String) -> TileSchema, block: TestCase<DeviceApp>.() -> Unit) {
    val answers = HashMap(files)
    DeviceServer(answers).use { server ->
        val entry = GraphResponse.Entry("home", persistentListOf(tile(server.url)), persistentListOf(), persistentListOf(), persistentListOf())
        answers["/initialGraph"] = MosaicSerializer().encodeToString(GraphResponse(persistentListOf(entry), "home")).encodeToByteArray()
        answers["/version"] = """{"version":1}""".encodeToByteArray()

        // An id of its own keeps what an earlier test cached out of this one.
        val open = Intent(InstrumentationRegistry.getInstrumentation().targetContext, DeviceAppActivity::class.java)
            .putExtra(DeviceAppActivity.SERVER, server.url)
            .putExtra(DeviceAppActivity.ID, "device${System.nanoTime()}")
        try {
            ActivityScenario.launch<DeviceAppActivity>(open).use { scenario ->
                val app = DeviceApp(scenario)
                testCase(app, block)
                app.device.pressHome()
            }
        } finally {
            // The graph of the app outlives its activity, and the next test would be shown this one's screen.
            stopKoin()
        }
    }
}
