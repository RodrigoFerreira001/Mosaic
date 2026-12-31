package dev.catbit.mosaic.client.test.support

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.resources.DrawableResourcesHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.MosaicScreen
import dev.catbit.mosaic.client.ui.theme.MosaicColorMode
import dev.catbit.mosaic.client.ui.theme.MosaicColors
import dev.catbit.mosaic.client.ui.theme.MosaicTheme
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update.UpdateData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import kotlin.math.roundToInt
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.DrawableResource
import org.koin.compose.KoinIsolatedContext
import org.koin.compose.koinInject
import org.koin.core.module.Module
import org.koin.dsl.module

private const val MAX_FRAMES = 60

/** The id [TileScreen]'s functions look for when none is given. */
const val TILE = "tile"

/** A style of a fixed [width] and [height], in dp; a `null` one wraps the content. */
fun fixedStyle(width: Int? = null, height: Int? = null) = StyleSchema(
    size = SizeSchema(
        width = width?.let { SizeSchema.Behavior.Horizontal.Fixed(it) } ?: SizeSchema.Behavior.Horizontal.Wrap,
        height = height?.let { SizeSchema.Behavior.Vertical.Fixed(it) } ?: SizeSchema.Behavior.Vertical.Wrap
    )
)

/**
 * Shows tiles the way an app does: the real `MosaicScreen` in the `MosaicTheme`, light, over the real graph, so a tile goes through
 * its registered holder builder, holder and renderer, and its events run. Each [show] starts a fresh
 * screen. It is the [ComposeUiTest] it runs in, so finders and actions are called on it directly.
 */
@OptIn(ExperimentalTestApi::class)
class TileScreen(private val test: ComposeUiTest, private val pixelsPerDp: Float) : ComposeUiTest by test {

    private val shown = mutableStateOf<EventHarness?>(null)
    private var started = false
    private var composed: EventHarness? = null

    /** The drawables the client has, by the name the server calls them. Set before [show]. */
    var drawables: Map<String, DrawableResource> = emptyMap()

    /** What the graph of the screen gets besides the client's own modules, such as a server. Set before [show]. */
    var additionalModule: Module = module { }

    /** Whether the user is on a keyboard, which can focus what a finger cannot. Set before [show]. */
    var onKeyboard = false

    /** The size of the window as the tiles read it, or `null` for the real one. */
    var window: DpSize? by mutableStateOf(null)

    /** The lifecycle of the app, or `null` for the real one. Set before [show]. */
    var lifecycle: LifecycleOwner? = null

    private class Window(real: WindowInfo, override val containerDpSize: DpSize, private val density: Density) : WindowInfo by real {
        override val containerSize get() = with(density) { containerDpSize.toSize().let { IntSize(it.width.roundToInt(), it.height.roundToInt()) } }
    }

    private val keyboardMode = object : InputModeManager {
        override val inputMode = InputMode.Keyboard
        override fun requestInputMode(inputMode: InputMode) = inputMode == InputMode.Keyboard
    }

    /** Every url a tile asked the platform to open. */
    val openedUrls = mutableListOf<String>()

    private val uriHandler = object : UriHandler {
        override fun openUri(uri: String) {
            openedUrls += uri
        }
    }

    private val backGesture = BackGesture()

    /** Goes back while a popup is showing, the way its window tells it on each platform. */
    fun goBack() {
        runOnIdle { backGesture.release() }
        test.pressBackOnPopup()
        waitForIdle()
    }

    /** Starts the back gesture and drags it to [progress], from 0 to 1, without letting go. */
    fun dragBack(progress: Float) = runOnIdle { backGesture.drag(progress) }

    /** Lets the back gesture go, which goes back. */
    fun releaseBack() = runOnIdle { backGesture.release() }

    /** The screen shown now, with what its events received. */
    val harness get() = checkNotNull(shown.value)

    /**
     * Shows a screen whose content is [tiles], and waits until it has settled. With a clock that does not
     * advance by itself, it returns on the first frame the tiles are on.
     */
    suspend fun show(vararg tiles: TileSchema) {
        val next = EventHarness(tiles.toList(), additionalModule = module { includes(this@TileScreen.additionalModule); single { DrawableResourcesHolder(drawables) } })
        next.screen.koin.get<MosaicColorMode>().setMode(MosaicColorMode.ColorMode.LIGHT)
        if (started) runOnIdle { shown.value = next } else {
            started = true
            shown.value = next
            setContent {
                CompositionLocalProvider(LocalDensity provides Density(pixelsPerDp), LocalUriHandler provides uriHandler, LocalNavigationEventDispatcherOwner provides backGesture, LocalLifecycleOwner provides (lifecycle ?: LocalLifecycleOwner.current), LocalInputModeManager provides if (onKeyboard) keyboardMode else LocalInputModeManager.current, LocalWindowInfo provides (window?.let { Window(LocalWindowInfo.current, it, Density(pixelsPerDp)) } ?: LocalWindowInfo.current)) {
                    val current = harness
                    key(current) {
                        KoinIsolatedContext(current.screen.application) {
                            MosaicTheme(colors = koinInject<MosaicColors>()) {
                                MosaicScreen(
                                    navigatorId = NavigatorsHolder.ROOT_NAVIGATOR_ID,
                                    screenId = "home",
                                    navigationData = ScreenNavKey.NavigationData(null),
                                    parent = null,
                                    stateHolder = current.screen.holder
                                )
                            }
                        }
                        SideEffect { composed = current }
                    }
                }
            }
        }
        if (!mainClock.autoAdvance) advanceUntilComposed(next, tiles.first().id)
        test.awaitWebResources()
    }

    /**
     * Waits for work outside the test's clock, such as an image being loaded, until [condition] holds, and
     * then for the UI to settle. `waitUntil` alone is not enough: it does not let Robolectric's main looper
     * run nor gives the browser its thread back.
     */
    suspend fun awaitUntil(condition: () -> Boolean) {
        val start = TimeSource.Monotonic.markNow()
        while (!condition()) {
            check(start.elapsedNow() < 10.seconds) { "Still waiting after 10 s; the events that ran are ${harness.ran}" }
            test.awaitWebResources()
            runCatching {
                waitUntil(timeoutMillis = 20) {
                    waitForIdle()
                    condition()
                }
            }
        }
        waitForIdle()
        test.awaitWebResources()
    }

    private fun advanceUntilComposed(next: EventHarness, firstTile: String) {
        repeat(MAX_FRAMES) {
            waitForIdle()
            if (composed === next && onAllNodesWithTag(firstTile, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) return
            mainClock.advanceTimeByFrame()
        }
        error("The screen did not show '$firstTile' in $MAX_FRAMES frames")
    }

    /** The node of the tile, or of the item, tagged [tag]. */
    fun node(tag: String = TILE) = onNodeWithTag(tag, useUnmergedTree = true)

    /** The text layout of the node tagged [tag]. */
    fun textLayout(tag: String = TILE): TextLayoutResult = mutableListOf<TextLayoutResult>().also { results ->
        runOnIdle { node(tag).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(results) }
    }.single()

    /** What the node tagged [tag] shows. */
    fun pixels(tag: String = TILE): PixelMap = node(tag).captureToImage().toPixelMap()

    /** Shows [tile] and returns what it looks like, after [afterMillis] of its animations when given. */
    suspend fun looks(tile: TileSchema, afterMillis: Long? = null): PixelMap {
        if (afterMillis != null) mainClock.autoAdvance = false
        show(tile)
        if (afterMillis != null) {
            // Robolectric only draws when captured, and some animations start on the first draw.
            pixels(tile.id)
            mainClock.advanceTimeBy(afterMillis)
        }
        val map = pixels(tile.id)
        mainClock.autoAdvance = true
        return map
    }

    /** Runs [events] on the screen and waits until the UI has settled. */
    fun run(vararg events: EventSchema, data: Any? = null) {
        runOnIdle { harness.run(*events, data = data) }
        waitForIdle()
    }

    /** Merges [fields] into the tile [id] with an `UpdateTiles` event. */
    fun update(vararg fields: Pair<String, Any>, id: String = TILE) =
        run(UpdateTilesEventSchema("update", EventTriggers.onClick(), null, persistentListOf(Update(id, UpdateData.Inline(mapOf(*fields))))))

    internal fun marker() = BoxTileSchema(
        id = "marker", events = null, tiles = persistentListOf(), style = fixedStyle(10, 10),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, alignment = AlignmentSchema.TwoDimensional.TopStart
    )
}

/** Matches a node that offers no click and no long click. */
val isNotInteractive = SemanticsMatcher("offers no click and no long click") {
    SemanticsActions.OnClick !in it.config && SemanticsActions.OnLongClick !in it.config
}

/** Runs [block] as a [TestCase] whose phases run on a [TileScreen] of [density] pixels per dp. */
@OptIn(ExperimentalTestApi::class)
fun tileScreenTest(density: Float = 1f, block: suspend TestCase<TileScreen>.() -> Unit) =
    runComposeUiTest { testCase(TileScreen(this, density)) { block() } }

/** How a tile of some visibility is shown: where the one under it starts, what is drawn, whether it is in the tree and in the holder. */
private class Placed(val top: Float, val pixels: PixelMap, val exists: Boolean, val keepsTheSchema: Boolean)

/**
 * Checks what every tile does with its base fields, for the tile [make] builds with id [TILE]:
 * the screen keeps its schema as declared, its node carries its id as test tag, `INVISIBLE` keeps
 * its space without drawing it, and `GONE` removes it.
 */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.followsTheBaseContract(make: (TileSchema.Visibility) -> TileSchema) {
    val placed = whenever {
        TileSchema.Visibility.entries.associateWith { visibility ->
            val tile = make(visibility)
            mainClock.autoAdvance = false
            show(column("root", tile, marker()))
            mainClock.advanceTimeBy(100)
            Placed(
                top = node("marker").fetchSemanticsNode().positionInRoot.y,
                pixels = pixels("root"),
                exists = onAllNodes(hasTestTag(TILE), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
                keepsTheSchema = harness.screen.find(TILE) == tile
            ).also { mainClock.autoAdvance = true }
        }
    }

    then {
        val (visible, invisible, gone) = listOf(TileSchema.Visibility.VISIBLE, TileSchema.Visibility.INVISIBLE, TileSchema.Visibility.GONE).map { placed.getValue(it) }
        assertEquals(emptySet(), placed.filterValues { !it.keepsTheSchema }.keys, "the holder keeps the schema")
        assertTrue(visible.exists, "a visible tile is in the tree")
        assertFalse(gone.exists, "a gone tile is not in the tree")
        assertEquals(visible.top, invisible.top, "an invisible tile keeps its space")
        assertNotEquals(visible.top, gone.top, "a gone tile leaves its space")
        assertEquals(false, visible.pixels.sameAs(invisible.pixels), "an invisible tile is not drawn")
        val background = invisible.pixels[invisible.pixels.width - 1, 0]
        val rows = (visible.top - gone.top).toInt()
        assertEquals(true, (0 until rows).all { y -> (0 until invisible.pixels.width).all { x -> invisible.pixels[x, y] == background } }, "an invisible tile draws nothing")
    }
}

/**
 * Checks that the tile [make] builds with the given events fires `OnClick` for a tap and `OnLongPress`
 * for a long press, without data and only when declared, and offers no action without them. Runs of the
 * event [ignored] do not count.
 */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.firesOnlyTheGesturesItDeclares(ignored: String? = null, make: (List<EventSchema>) -> TileSchema) {
    val onClick = given { listener("click", EventTriggers.onClick()) }
    val onLongPress = given { listener("long", EventTriggers.onLongPress()) }

    fun TileScreen.received() = harness.received.filter { it.first != ignored }

    case("a tap and a long press on one that declares both") {
        given { show(make(listOf(onClick, onLongPress))) }

        whenever {
            node().performTouchInput { click() }
            waitForIdle()
            node().performTouchInput { longClick() }
            waitForIdle()
        }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("click" to null, "long" to null), received()) }
    }

    case("a tap on one that declares only the long press") {
        given { show(make(listOf(onLongPress))) }

        whenever {
            node().performTouchInput { click() }
            waitForIdle()
        }

        then { assertEquals(emptyList(), received()) }
    }

    case("one that declares no event") {
        whenever { show(make(emptyList())) }

        then { node().assert(isNotInteractive) }
    }
}
