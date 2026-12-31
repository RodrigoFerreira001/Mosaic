package dev.catbit.mosaic.client.test.support

import kotlinx.coroutines.test.TestResult
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.catbit.material_symbols.MaterialSymbolFontsConfig
import dev.catbit.material_symbols.MaterialSymbolsRenderingScope
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalScreenTilesBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalTileRendererManager
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.resources.DrawableResourcesHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRendererManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import org.jetbrains.compose.resources.DrawableResource
import org.koin.compose.KoinIsolatedContext
import org.koin.core.module.Module
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.reflect.KClass

/** A style whose width and height wrap the content, so a capture holds only the tile. */
val wrapStyle = StyleSchema(
    size = SizeSchema(
        width = SizeSchema.Behavior.Horizontal.Wrap,
        height = SizeSchema.Behavior.Vertical.Wrap
    )
)

/** Pure red, for colors a test sets and then finds in a capture. */
val redColor = Color(0xFFFF0000)

/** Pure blue, for colors a test sets and then finds in a capture. */
val blueColor = Color(0xFF0000FF)

/**
 * Renders [tile] with [renderer] alone, without an app: inside a `MaterialTheme`, the Material
 * Symbols scope and a white box with 8 dp of padding, in a [TileRenderingScope] whose UI events go
 * to [onEvent]. Every `triggerEvent` call reaches [onEvent] as an `EventSchemaHolderUIEvent`, with an
 * empty `events` list when none of the tile's events listens to the trigger.
 *
 * @param childRenderers renderers for the tile's children, by schema class.
 * @param drawables resources an `Image` resolves its `resourceName` to.
 * @param density overrides `LocalDensity` when not `null`.
 * @param broadcastChannel the screen's broadcast channel the tile listens to.
 * @param koinModule bindings the renderer gets through Koin; with it or [drawables], the content
 * runs in an isolated Koin context.
 * @param providers extra composition locals.
 * Returns once the UI has settled, including fonts and images the browser loads asynchronously.
 *
 * @return a function that replaces the rendered tile with another one and waits for the UI to
 * settle. The new tile starts with fresh state, as if it had been rendered on its own; a test
 * renders several variants this way, since `setContent` runs once per `runComposeUiTest`.
 */
@OptIn(ExperimentalTestApi::class)
suspend fun <T : TileSchema> ComposeUiTest.renderTile(
    renderer: TileRenderer<T>,
    tile: T,
    onEvent: (UIEvent) -> Unit = {},
    childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = emptyMap(),
    drawables: Map<String, DrawableResource>? = null,
    density: Float? = null,
    broadcastChannel: ScreenTilesBroadcastChannel = ScreenTilesBroadcastChannel(),
    koinModule: Module? = null,
    providers: Array<ProvidedValue<*>> = emptyArray()
): suspend (T) -> Unit {
    val shown = mutableStateOf(tile)
    setContent {
        val content: @Composable () -> Unit = {
            val base: @Composable () -> Unit = {
                MaterialTheme {
                    MaterialSymbolsRenderingScope(MaterialSymbolFontsConfig()) {
                        CompositionLocalProvider(
                            LocalTileRendererManager provides TileRendererManager(childRenderers),
                            LocalScreenTilesBroadcastChannel provides broadcastChannel,
                            *providers
                        ) {
                            Box(Modifier.background(Color.White).padding(8.dp)) {
                                val current = shown.value
                                key(current) {
                                    val scope = TileRenderingScope(current.id, current.events, onEvent)
                                    with(renderer) { scope.Render(current) }
                                }
                            }
                        }
                    }
                }
            }
            if (density == null) base() else CompositionLocalProvider(LocalDensity provides Density(density)) { base() }
        }
        if (drawables == null && koinModule == null) {
            content()
        } else {
            val modules = listOfNotNull(drawables?.let { map -> module { single { DrawableResourcesHolder(map) } } }, koinModule)
            KoinIsolatedContext(context = koinApplication { modules(modules) }) {
                content()
            }
        }
    }
    awaitWebResources()
    return { next ->
        runOnIdle { shown.value = next }
        awaitWebResources()
    }
}

/**
 * Shows tiles one after another in a single compose test: the first [show] renders the tile, each
 * later one replaces it, and the new tile starts with fresh state. It is the [ComposeUiTest] it runs
 * in, so finders and actions are called on it directly.
 */
@OptIn(ExperimentalTestApi::class)
class TileSwitcher<T : TileSchema>(
    private val test: ComposeUiTest,
    private val renderer: TileRenderer<T>,
    private val onEvent: (UIEvent) -> Unit,
    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>>,
    private val forcedDensity: Float?,
    private val drawables: Map<String, DrawableResource>? = null,
    private val koinModule: Module? = null
) : ComposeUiTest by test {

    private var replace: (suspend (T) -> Unit)? = null

    /** Renders [tile], or replaces the tile shown with it, and waits for the UI to settle. */
    suspend fun show(tile: T) {
        val current = replace
        if (current == null) {
            replace = test.renderTile(renderer, tile, onEvent, childRenderers, drawables, forcedDensity, koinModule = koinModule)
        } else {
            current(tile)
        }
    }

    /** Shows [tile] and returns what [measure] reads from the UI. */
    suspend fun <R> withTile(tile: T, measure: ComposeUiTest.() -> R): R {
        show(tile)
        return test.measure()
    }
}

/** Runs [block] as one compose test whose tiles [renderer] draws, shown in turn by a [TileSwitcher]. */
@OptIn(ExperimentalTestApi::class)
fun <T : TileSchema> tileTest(
    renderer: TileRenderer<T>,
    onEvent: (UIEvent) -> Unit = {},
    childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = emptyMap(),
    density: Float? = null,
    drawables: Map<String, DrawableResource>? = null,
    koinModule: Module? = null,
    block: suspend TestCase<TileSwitcher<T>>.() -> Unit
): TestResult = runComposeUiTest {
    testCase(TileSwitcher(this, renderer, onEvent, childRenderers, density, drawables, koinModule)) { block() }
}

/** The pixel at [x], [y], converted to sRGB. */
fun PixelMap.at(x: Int, y: Int): Color = this[x, y].convert(ColorSpaces.Srgb)

/** A color of the default light `MaterialTheme` color scheme. */
fun themeColor(select: ColorScheme.() -> Color): Color = lightColorScheme().select()
