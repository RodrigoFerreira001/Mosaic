package dev.catbit.mosaic.server.test

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isEnabled
import dev.catbit.mosaic.client.ui.modifiers.APP_FAILURE_RETRY_TEST_TAG
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import dev.catbit.mosaic.client.application.MosaicApplication
import dev.catbit.mosaic.client.application.MosaicNavigationConfig
import dev.catbit.mosaic.client.application.mosaicDependencyInjectionConfig
import dev.catbit.mosaic.client.data.data_sources.database.MosaicRoomDatabase
import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.data.repository.MosaicRepository
import dev.catbit.mosaic.client.ui.sdui.foundation.camera.CameraManager
import dev.catbit.mosaic.client.ui.sdui.foundation.events.MosaicEventClock
import dev.catbit.mosaic.client.ui.sdui.foundation.events.MosaicRuntimeObserver
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionManager
import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema.Permissions
import dev.catbit.mosaic.server.test.internal.ActivityTracker
import dev.catbit.mosaic.server.test.internal.QuotaFileSystem
import dev.catbit.mosaic.server.test.internal.ResourcesState
import dev.catbit.mosaic.server.test.internal.SessionDatabase
import dev.catbit.mosaic.server.test.internal.SessionStorage
import dev.catbit.mosaic.server.test.internal.TEST_BASE_URL
import dev.catbit.mosaic.server.test.internal.TestCameraManager
import dev.catbit.mosaic.server.test.internal.TestPermissionManager
import dev.catbit.mosaic.server.test.internal.TestTransport
import dev.catbit.mosaic.server.test.internal.TimelineRecorder
import io.ktor.client.HttpClient
import java.io.File
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import kotlin.test.fail
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.runBlocking
import org.koin.core.Koin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

internal const val DEVICE_TAG = "mosaic-test-device"

private val PRESET_WINDOW_SIDE = listOf(DeviceProfile.phone(), DeviceProfile.tablet(), DeviceProfile.desktop())
    .map { maxOf(it.widthPx, it.heightPx) }
    .max()

private val sessionLock = ReentrantLock()

/**
 * Runs the real Mosaic client offscreen, connected in process to [server], for the duration of
 * [block], and releases everything when [block] ends, also when it throws.
 *
 * The client is the unmodified `mosaic-client` (holders, event runners, navigation, renderers,
 * repository, Room database, file system, serializer); only the HTTP engine (an in-memory
 * transport to [server]), the clock behind the network, the device and the platform services
 * (permissions, camera) are simulated. Each session starts from a clean app in its own temporary
 * directory, with its own application id; nothing is shared between sessions.
 *
 * Sessions in one JVM run one at a time: the client keeps its dependency graph in Koin's global
 * context. Run test classes that use this function sequentially, or they wait for each other.
 *
 * ```kotlin
 * @Test
 * fun `save shows the confirmation`() = mosaicTest(server = ktorServer { module() }) {
 *     start()
 *     tile("save").click()
 *     waitForIdle()
 *     tile("confirmation").assertVisible()
 * }
 * ```
 *
 * @param server the backend the client talks to: [ktorServer] or [lambdaServer]. Closed when the
 * session ends.
 * @param device the simulated device; [DeviceProfile.phone] by default.
 * @param network the simulated network; [NetworkProfile.wifi] by default.
 * @param resources the simulated disk, permissions, camera and connectivity.
 * @param options custom tiles, events, triggers and Koin bindings of the backend's client, the
 * initial deep link and the idle timeout.
 */
@OptIn(ExperimentalTestApi::class)
fun mosaicTest(
    server: MosaicTestServer,
    device: DeviceProfile = DeviceProfile.phone(),
    network: NetworkProfile = NetworkProfile.wifi,
    resources: DeviceResources = DeviceResources(),
    options: MosaicTestOptions = MosaicTestOptions(),
    block: MosaicTestSession.() -> Unit
) = sessionLock.withLock {
    val side = maxOf(device.widthPx, device.heightPx, PRESET_WINDOW_SIDE)
    val insets = SessionWindowInsets(device)
    runSessionUiTest(side, insets) {
        val session = MosaicTestSession(this, server, device, network, resources, options, side, insets)
        try {
            session.block()
        } finally {
            session.close()
        }
    }
}

/**
 * A running test session: the verbs a test uses to drive the client like a user and to inspect
 * what happened. Obtained only inside [mosaicTest].
 *
 * The app starts with [start]. Interactions ([MosaicTile.click], [back], [openDeepLink]…) run the
 * client's real handlers and wait until Compose is idle, but they do not move the [clock]: a request
 * delayed by the network profile stays pending until [advanceTimeBy] or [waitForIdle].
 */
@OptIn(ExperimentalTestApi::class)
class MosaicTestSession internal constructor(
    internal val ui: ComposeUiTest,
    private val server: MosaicTestServer,
    initialDevice: DeviceProfile,
    initialNetwork: NetworkProfile,
    initialResources: DeviceResources,
    private val options: MosaicTestOptions,
    private val windowSide: Int,
    private val windowInsets: SessionWindowInsets
) {
    /** The virtual clock behind the network and the timeouts. */
    val clock = VirtualClock()

    private val activity = ActivityTracker()
    private val transport = TestTransport(server, clock, initialNetwork, initialDevice, activity)
    private val recorder = TimelineRecorder(clock, activity)
    private val resourcesState = ResourcesState(initialResources).also { transport.connectivity = initialResources.connectivity }

    private val applicationId = "mosaic-test-" + UUID.randomUUID().toString().take(8)
    private val storage = SessionStorage(applicationId).also { it.install() }
    private val database = SessionDatabase(
        path = File(storage.root, "databases/${applicationId}_database.db"),
        storageRoot = storage.root,
        state = resourcesState
    )

    private val previousLocale: Locale = Locale.getDefault()
    private val previousTimeZone: TimeZone = TimeZone.getDefault()
    private val deepLinks = MutableSharedFlow<String>(extraBufferCapacity = 16)
    private val lifecycle = TestLifecycle()
    private val seeds = mutableListOf<suspend (MosaicRepository) -> Unit>()

    private var deviceState by mutableStateOf(initialDevice)
    private var shown by mutableStateOf(false)
    private var generation by mutableStateOf(0)
    private var savedState: Map<String, List<Any?>>? = null
    private lateinit var registry: SaveableStateRegistry
    private var grownWindowSide = windowSide
    private var viewModelOwner = newViewModelOwner()
    private var started = false

    /** Every request the client sent, in order. */
    val requests: RequestLog get() = transport.log

    /** Every tile trigger, event and event trigger, in order. */
    val timeline = Timeline(recorder::snapshot)

    /** The current network conditions; assign to change them while the app runs. */
    var network: NetworkProfile
        get() = transport.network
        set(value) {
            transport.network = value
        }

    /**
     * The current device. Assign to change it while the app runs (the composition is kept).
     *
     * The test window is a square sized when the session starts, to the larger of the starting
     * device's longest side and the presets' (so any preset fits, rotated or not). A larger device
     * grows the window: layout and interactions follow it, but [capture] and goldens fail for it,
     * because Compose cuts captures to the window's starting size.
     */
    var device: DeviceProfile
        get() = deviceState
        set(value) {
            ui.runOnIdle {
                val needed = maxOf(value.widthPx, value.heightPx)
                if (needed > grownWindowSide) {
                    grownWindowSide = needed
                    ui.resizeWindow(needed)
                }
                deviceState = value
                windowInsets.device = value
                transport.device = value
                Locale.setDefault(Locale.forLanguageTag(value.locale))
                TimeZone.setDefault(value.timezone.let { if (it == null) previousTimeZone else TimeZone.getTimeZone(it) })
            }
            ui.waitForIdle()
        }

    /** The device's resources, changeable while the app runs. */
    val resources = ResourceControls()

    init {
        Locale.setDefault(Locale.forLanguageTag(initialDevice.locale))
        initialDevice.timezone?.let { TimeZone.setDefault(TimeZone.getTimeZone(it)) }
        transport.beforeFirstRequest {
            val repository = koin().get<MosaicRepository>()
            seeds.forEach { it(repository) }
        }
        ui.setContent { Content() }
    }

    /** Changes the simulated resources of a running session. */
    inner class ResourceControls internal constructor() {

        /** The resources as they are now. */
        val current: DeviceResources get() = resourcesState.resources

        /** Bytes the app's storage holds now: saved files, downloads and the local database. */
        val diskUsedBytes: Long get() = storage.root.walkBottomUp().filter { it.isFile }.sumOf { it.length() }

        /** Sets the disk quota; `null` removes it. The database only sees a new quota after a restart. */
        fun diskQuota(bytes: Long?) = update { it.copy(diskQuotaBytes = bytes) }

        /** Grants [permission] for the next requests. */
        fun grant(permission: Permissions) = update { it.copy(deniedPermissions = it.deniedPermissions - permission) }

        /** Denies [permission] for the next requests. */
        fun deny(permission: Permissions) = update { it.copy(deniedPermissions = it.deniedPermissions + permission) }

        /** Revokes a granted [permission]: the next request for it is denied. */
        fun revoke(permission: Permissions) = deny(permission)

        /** Makes the camera available or not. */
        fun camera(available: Boolean, image: ByteArray? = current.cameraImage) =
            update { it.copy(cameraAvailable = available, cameraImage = image) }

        /** Turns the device's connectivity on or off. */
        fun connectivity(connected: Boolean) {
            update { it.copy(connectivity = connected) }
            transport.connectivity = connected
        }

        private fun update(change: (DeviceResources) -> DeviceResources) {
            resourcesState.resources = change(resourcesState.resources)
        }
    }

    /** Saves [value] under [key] in the app's plain data before it starts, as an earlier run would have. */
    fun seedPlainData(key: String, value: Any) {
        check(!started) { "Seed data before start()" }
        seeds += { it.savePlainData(key, value).getOrThrow() }
    }

    /** Saves [value] under [key] of [segment] in the app's segmented data before it starts. */
    fun seedSegmentedData(segment: String, key: String, value: Any) {
        check(!started) { "Seed data before start()" }
        seeds += { it.saveSegmentedData(segment, key, value).getOrThrow() }
    }

    /**
     * Starts the app: mounts `MosaicApplication`, which loads the initial graph from the server.
     * With [waitForIdle] (the default) it returns once the first screen has loaded and every event it
     * started has settled, advancing virtual time as needed. When the app gives up starting it returns on
     * the client's failure screen, whatever the cause (offline, the server answers an error, the
     * client cannot write its caches), as soon as the screen's retry button is enabled; [clickText]
     * can press it: `clickText("Try again")`.
     */
    fun start(waitForIdle: Boolean = true) {
        check(!started) { "The session has already started" }
        started = true
        lifecycle.resume()
        ui.runOnIdle { shown = true }
        awaitAppStarted()
        if (waitForIdle) waitForIdle() else ui.waitForIdle()
    }

    private fun awaitAppStarted() {
        val deadline = realMillis() + options.idleTimeoutMillis
        fun showsFailureScreen() = ui.onAllNodes(hasTestTag(APP_FAILURE_RETRY_TEST_TAG) and isEnabled(), useUnmergedTree = true)
            .fetchSemanticsNodes().isNotEmpty()
        while (currentScreen == null && !showsFailureScreen()) {
            if (realMillis() > deadline) {
                fail("The app showed no screen within ${options.idleTimeoutMillis} ms of starting.\nRequests:\n${requests.describe()}")
            }
            ui.waitForIdle()
            if (clock.nextDue != null && !activity.isBusy) clock.advanceToNext()
            Thread.sleep(POLL_MILLIS)
        }
    }

    /**
     * Waits until the app is idle: Compose has nothing left to do, no event is running, no request
     * is being answered and nothing has changed for a short while. Pending virtual waits (latency,
     * transfers, timeouts) are jumped one at a time, earliest first, until none is left.
     *
     * Fails after [MosaicTestOptions.idleTimeoutMillis] of real time if the app never settles, for
     * instance an event that never finishes, listing the events still running and the requests.
     */
    fun waitForIdle() = settle(advanceClock = true)

    private fun settle(advanceClock: Boolean) {
        val deadline = realMillis() + options.idleTimeoutMillis
        var lastVersion = -1L
        var quietSince = realMillis()
        while (true) {
            if (realMillis() > deadline) {
                fail(
                    "The app did not become idle within ${options.idleTimeoutMillis} ms.\n" +
                        "Events running: ${recorder.runningEvents}\nRequests:\n${requests.describe()}"
                )
            }
            ui.waitForIdle()
            val version = activity.current
            val now = realMillis()
            if (version != lastVersion || activity.isBusy) {
                lastVersion = version
                quietSince = now
            } else if (now - quietSince >= QUIET_MILLIS) {
                val waitingOnClock = clock.nextDue != null
                when {
                    waitingOnClock && advanceClock -> {
                        clock.advanceToNext()
                        quietSince = now
                        continue
                    }
                    waitingOnClock && now - quietSince >= IDLE_MILLIS -> return
                    recorder.runningEvents.isEmpty() && now - quietSince >= IDLE_MILLIS -> return
                }
            }
            Thread.sleep(POLL_MILLIS)
        }
    }

    /**
     * Waits, letting the app run, until [condition] holds, and fails after [timeoutMillis] of real
     * time naming [description]. For what [waitForIdle] cannot see coming, such as work a custom
     * runner does in real time in a job of its own. It does not move virtual time: the time events
     * (`StartCountdownTimer`, `StartTimeLoop`) advance only with [advanceTimeBy].
     */
    fun waitUntil(
        description: String,
        timeoutMillis: Long = options.idleTimeoutMillis,
        condition: MosaicTestSession.() -> Boolean
    ) {
        val deadline = realMillis() + timeoutMillis
        while (true) {
            waitForIdle()
            if (condition()) return
            if (realMillis() > deadline) {
                fail("Timed out after $timeoutMillis ms waiting for $description.\nTimeline:\n${timeline.describe()}")
            }
            Thread.sleep(UNTIL_POLL_MILLIS)
        }
    }

    /**
     * Moves virtual time forward by [millis]: first lets the app reach the point where it only waits
     * on time (a click's request has reached the network), then walks the clock from one pending wait
     * to the next, network and time events alike, letting the app settle after each one so a wait it
     * starts in response (the next tick of a countdown) is timed from that moment. Compose's frame
     * clock moves by the same amounts. Waits due after [millis] stay pending.
     */
    fun advanceTimeBy(millis: Long) {
        require(millis >= 0) { "Time cannot go back ($millis ms)" }
        val target = clock.now + millis
        settle(advanceClock = false)
        while (true) {
            val due = clock.nextDueOfAny ?: break
            if (due > target) break
            moveClocks(due - clock.now)
            settle(advanceClock = false)
        }
        moveClocks(target - clock.now)
        ui.waitForIdle()
    }

    private fun moveClocks(millis: Long) {
        clock.advanceBy(millis)
        ui.mainClock.advanceTimeBy(millis)
    }

    /**
     * The whole screen as an image, at the device's size in pixels ([DeviceProfile.widthPx] by
     * [DeviceProfile.heightPx]). Waits until Compose is idle first. Fails for a device assigned after
     * start that is larger than the test window; see [device].
     */
    fun capture(): ImageBitmap {
        requireCapturable()
        ui.waitForIdle()
        return ui.onNode(hasTestTag(DEVICE_TAG), useUnmergedTree = true).captureToImage()
    }

    /** Captures the screen and fails unless it matches the golden [name]; see [assertMatchesGolden]. */
    fun assertScreenMatchesGolden(
        name: String,
        tolerance: GoldenTolerance = GoldenTolerance(),
        config: GoldenConfig = GoldenConfig()
    ) = capture().assertMatchesGolden(name, tolerance, config)

    /** The tile with id [id] on the screen as it is now. Nothing is looked up until a verb runs. */
    fun tile(id: String) = MosaicTile(this, id, "Tile '$id'")

    /** The item [itemId] of the tile [tileId] (a menu entry, a tab, a navigation bar item…). */
    fun item(tileId: String, itemId: String) =
        MosaicTile(this, dev.catbit.mosaic.client.ui.modifiers.itemTestTag(tileId, itemId), "Item '$itemId' of '$tileId'")

    /**
     * Clicks the node that shows [text], for client UI that is not a tile and so has no id: the
     * built-in failure screen's "Try again", for instance. Fails listing the texts on screen when no
     * node, or more than one, shows it.
     */
    fun clickText(text: String, substring: Boolean = false) {
        val matcher = hasText(text, substring = substring) and hasClickAction()
        val clickable = ui.onAllNodes(matcher, useUnmergedTree = false).fetchSemanticsNodes(atLeastOneRootRequired = false)
        if (clickable.size != 1) {
            val texts = ui.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                .fetchSemanticsNodes(atLeastOneRootRequired = false)
                .flatMap { node -> node.config[SemanticsProperties.Text].map { it.text } }
            fail("Expected one clickable node showing '$text', found ${clickable.size}. Texts on screen: $texts")
        }
        ui.onNode(matcher, useUnmergedTree = false).performClick()
        ui.waitForIdle()
    }

    /** Id of the screen on top of the root navigator, `null` before the first one is shown. */
    val currentScreen: String? get() = ui.runOnIdle { navigators()?.topScreenId() }

    /** Screen ids of the root navigator's stack, bottom first. */
    val backStack: List<String> get() = backStack(NavigatorsHolder.ROOT_NAVIGATOR_ID)

    /** Screen ids of the stack of [navigatorId] (a nested graph's navigator id), bottom first. */
    fun backStack(navigatorId: String): List<String> = ui.runOnIdle {
        navigators()?.screenIdsFromTop(navigatorId).orEmpty().reversed()
    }

    /**
     * Goes back the way the system back gesture does: pops the innermost navigator that can pop.
     * Returns `false` when nothing could be popped (the root screen of the app).
     */
    fun back(): Boolean {
        val popped = ui.runOnIdle { navigators()?.goBackInnermost() ?: false }
        ui.waitForIdle()
        return popped
    }

    /** Opens [link] the way a link received while the app runs is, through the graph's deep links. */
    fun openDeepLink(link: String) {
        runBlocking { deepLinks.emit(link) }
        ui.waitForIdle()
    }

    /** The value the app saved under [key] in its plain data, `null` when none. */
    fun savedPlainData(key: String): Any? = runBlocking { koin().get<MosaicRepository>().getPlainData(key).getOrNull() }

    /** The value the app saved under [key] of [segment], `null` when none. */
    fun savedSegmentedData(segment: String, key: String): Any? =
        runBlocking { koin().get<MosaicRepository>().getSegmentedData(segment, key).getOrNull() }

    /**
     * The content of [fileName] in the app's file storage, read the way the app's `GetFile` reads it,
     * `null` when there is no such file.
     */
    fun savedFile(fileName: String): ByteArray? = runBlocking { koin().get<MosaicFileSystem>().getFile(fileName) }

    /** Sends the app to the background: the screens get `OnPause` then `OnScreenStop`. */
    fun sendToBackground() {
        ui.runOnIdle { lifecycle.stop() }
        ui.waitForIdle()
    }

    /** Brings the app back: the screens get `OnScreenStart` then `OnResume`. */
    fun bringToForeground() {
        ui.runOnIdle { lifecycle.resume() }
        ui.waitForIdle()
    }

    /**
     * Kills the process and restores it the way the system does: the app first goes to the
     * background (`OnPause`, `OnScreenStop`), its saved state is kept, everything in memory (Koin
     * graph, view models, in-memory holders) is lost, and the app is recreated from the saved state
     * and brought to the foreground. Files and the local database survive, as on a device. Waits for
     * idle afterwards; if the app gives up starting again, it returns on the failure screen, as
     * [start] does.
     */
    fun killAndRestore() {
        check(started) { "Start the app before killing it" }
        sendToBackground()
        waitForIdle()
        ui.runOnIdle {
            savedState = registry.performSave()
            shown = false
        }
        ui.waitForIdle()
        database.close()
        stopKoin()
        viewModelOwner.viewModelStore.clear()
        viewModelOwner = newViewModelOwner()
        ui.runOnIdle {
            generation++
            shown = true
            lifecycle.resume()
        }
        awaitAppStarted()
        waitForIdle()
    }

    /** Turns the device 90 degrees; the app keeps its state and lays out for the new size. */
    fun rotate() {
        device = device.rotated()
    }

    internal fun close() {
        if (started) runCatching {
            sendToBackground()
            waitForIdle()
        }
        runCatching {
            ui.runOnIdle { shown = false }
            ui.waitForIdle()
        }
        runCatching { database.close() }
        runCatching { stopKoin() }
        runCatching { viewModelOwner.viewModelStore.clear() }
        runCatching { transport.close() }
        runCatching { server.close() }
        runCatching { storage.delete() }
        Locale.setDefault(previousLocale)
        TimeZone.setDefault(previousTimeZone)
    }

    internal fun requireCapturable() {
        val side = maxOf(device.widthPx, device.heightPx)
        if (side > windowSide) {
            fail(
                "Cannot capture a ${device.widthPx}x${device.heightPx} px device: the test window was sized to " +
                    "${windowSide}x$windowSide px when the session started, and captures are cut to it. " +
                    "Start the session with this device to capture it."
            )
        }
    }

    internal fun koin(): Koin = KoinPlatform.getKoin()

    // The waits measure real time on the monotonic clock: a jump of the wall clock (the machine
    // waking from sleep, a clock adjustment) must not expire them while the app was not running.
    private fun realMillis() = System.nanoTime() / 1_000_000

    private fun navigators(): NavigatorsHolder? = runCatching { koin().get<NavigatorsHolder>() }.getOrNull()

    private fun newViewModelOwner() = object : ViewModelStoreOwner {
        override val viewModelStore = ViewModelStore()
    }

    @Composable
    private fun Content() {
        val profile = deviceState
        val outer = LocalDensity.current
        val window = LocalWindowInfo.current
        Box(
            Modifier
                .requiredSize(with(outer) { profile.widthPx.toDp() }, with(outer) { profile.heightPx.toDp() })
                .testTag(DEVICE_TAG)
        ) {
            val windowInfo = remember(profile, window) {
                object : WindowInfo by window {
                    override val containerSize = IntSize(profile.widthPx, profile.heightPx)
                }
            }
            SystemTheme(dark = profile.darkMode) {
                CompositionLocalProvider(
                    LocalDensity provides Density(profile.density, profile.fontScale),
                    LocalWindowInfo provides windowInfo,
                    LocalLifecycleOwner provides lifecycle
                ) {
                    if (shown) App()
                }
            }
        }
    }

    @Composable
    private fun App() {
        val currentGeneration = generation
        val stateRegistry = remember(currentGeneration) {
            SaveableStateRegistry(savedState) { true }.also { registry = it }
        }
        val owner = remember(currentGeneration) { viewModelOwner }
        CompositionLocalProvider(
            LocalSaveableStateRegistry provides stateRegistry,
            LocalViewModelStoreOwner provides owner
        ) {
            MosaicApplication(
                applicationId = applicationId,
                baseUrl = TEST_BASE_URL,
                appVersion = deviceState.appVersion,
                dependencyInjectionConfig = mosaicDependencyInjectionConfig(
                    additionalKoinModule = module { includes(listOfNotNull(options.additionalKoinModule, sessionModule())) },
                    tileDefinitions = options.tileDefinitions,
                    eventDefinitions = options.eventDefinitions,
                    eventTriggerDefinition = options.eventTriggerDefinitions,
                    additionalSerializersModule = options.additionalSerializersModule,
                    drawableResources = options.drawableResources
                ),
                navigationConfig = MosaicNavigationConfig(
                    initialDeepLink = options.initialDeepLink,
                    deepLinks = deepLinks
                ),
                appSplash = { }
            )
        }
    }

    private fun sessionModule() = module {
        single<HttpClient> { transport.client }
        single<PermissionManager> { TestPermissionManager(resourcesState) }
        single<CameraManager> { TestCameraManager(resourcesState) }
        single<MosaicFileSystem> { QuotaFileSystem(storage.root, storage.filesRoot, resourcesState) }
        single<MosaicRoomDatabase> { database.open() }
        single<MosaicRuntimeObserver> { recorder }
        single<MosaicEventClock> { MosaicEventClock { clock.delayTimeEvent(it.inWholeMilliseconds) } }
    }

    private class TestLifecycle : LifecycleOwner {
        override val lifecycle: Lifecycle
            field = LifecycleRegistry.createUnsafe(this)

        fun resume() {
            lifecycle.currentState = Lifecycle.State.RESUMED
        }

        fun stop() {
            lifecycle.currentState = Lifecycle.State.CREATED
        }
    }

    private companion object {
        const val POLL_MILLIS = 5L
        const val QUIET_MILLIS = 20L
        const val IDLE_MILLIS = 100L
        const val UNTIL_POLL_MILLIS = 20L
    }
}
