package dev.catbit.mosaic.server.test.support

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.v2.runComposeUiTest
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
 */
@OptIn(ExperimentalTestApi::class)
fun <T : TileSchema> ComposeUiTest.renderTile(
    renderer: TileRenderer<T>,
    tile: T,
    onEvent: (UIEvent) -> Unit = {},
    childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = emptyMap(),
    drawables: Map<String, DrawableResource>? = null,
    density: Float? = null,
    broadcastChannel: ScreenTilesBroadcastChannel = ScreenTilesBroadcastChannel(),
    koinModule: Module? = null,
    providers: Array<ProvidedValue<*>> = emptyArray()
) {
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
                                val scope = TileRenderingScope(tile.id, tile.events, onEvent)
                                with(renderer) { scope.Render(tile) }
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
}

/** Captures the only clickable node as pixels; fails when there is none or more than one. */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.clickablePixels(): PixelMap = onNode(hasClickAction()).captureToImage().toPixelMap()

/** The pixel at [x], [y], converted to sRGB. */
fun PixelMap.at(x: Int, y: Int): Color = this[x, y].convert(ColorSpaces.Srgb)

/** A color of the default light `MaterialTheme` color scheme, read in a throwaway composition. */
@OptIn(ExperimentalTestApi::class)
fun themeColor(select: androidx.compose.material3.ColorScheme.() -> Color): Color {
    var color = Color.Unspecified
    runComposeUiTest { setContent { MaterialTheme { color = MaterialTheme.colorScheme.select() } } }
    return color
}
