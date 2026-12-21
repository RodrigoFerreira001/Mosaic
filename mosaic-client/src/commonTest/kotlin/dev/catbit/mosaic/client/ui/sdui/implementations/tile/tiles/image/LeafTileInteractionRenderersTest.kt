package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image

import dev.catbit.mosaic.client.test.support.anyTileRenderer
import dev.catbit.mosaic.client.test.support.tileTest
import dev.catbit.mosaic.client.test.support.TileSwitcher
import kotlin.reflect.KClass
import kotlinx.coroutines.test.TestResult
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.generated.resources.Res
import dev.catbit.mosaic.client.generated.resources.ic_mosaic_logo
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.badges.badge.BadgeTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.async_image.AsyncImageTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.icon.IconTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.image.ImageTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.badges.BadgeTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.AsyncImageTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.ImageTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class LeafTileInteractionRenderersTest : PlatformUiTest() {

    private val drawables = mapOf("logo" to Res.drawable.ic_mosaic_logo)

    private fun events(vararg triggers: EventTrigger): List<EventSchema> =
        triggers.mapIndexed { index, trigger -> TriggerEventEventSchema("e$index", trigger, null, "target") }

    private fun immutable(list: List<EventSchema>) = persistentListOf(*list.toTypedArray())

    private fun icon(list: List<EventSchema> = emptyList(), description: String? = null) = IconTileSchema(
        id = "icon",
        events = immutable(list),
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        icon = IconSchema(name = "star"),
        contentDescription = description
    )

    private fun image(list: List<EventSchema> = emptyList()) = ImageTileSchema(
        id = "image",
        events = immutable(list),
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        resourceName = "logo",
        contentDescription = "Logo",
        contentScale = ImageTileSchema.ContentScale.FIT,
        alpha = 1f,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private val fixedStyle = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Fixed(48),
            height = SizeSchema.Behavior.Vertical.Fixed(48)
        )
    )

    private fun asyncImage(list: List<EventSchema> = emptyList()) = AsyncImageTileSchema(
        id = "async_image",
        events = immutable(list),
        style = fixedStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        model = AsyncImageTileSchema.Model.Url("http://localhost:1/none.png"),
        contentDescription = "Remote",
        contentScale = AsyncImageTileSchema.ContentScale.FIT,
        alpha = 1f,
        clipToBounds = true,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun badge(list: List<EventSchema> = emptyList()) = BadgeTileSchema(
        id = "badge",
        events = immutable(list),
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        content = "3"
    )

    private data class Leaf(val name: String, val build: (List<EventSchema>) -> TileSchema)

    private fun leaves(): List<Leaf> = listOf(
        Leaf("Icon") { icon(it) },
        Leaf("Image") { image(it) },
        Leaf("AsyncImage") { asyncImage(it) },
        Leaf("Badge") { badge(it) }
    )

    private val leafRenderers = mapOf<KClass<out TileSchema>, TileRenderer<*>>(
        IconTileSchema::class to IconTileRenderer,
        ImageTileSchema::class to ImageTileRenderer,
        AsyncImageTileSchema::class to AsyncImageTileRenderer,
        BadgeTileSchema::class to BadgeTileRenderer
    )

    private fun leafTest(block: suspend TileSwitcher<TileSchema>.(received: MutableList<UIEvent>) -> Unit): TestResult {
        val received = mutableListOf<UIEvent>()
        return tileTest(anyTileRenderer, onEvent = { received += it }, childRenderers = leafRenderers, drawables = drawables) {
            block(received)
        }
    }

    private fun firedEvents(received: List<UIEvent>) =
        received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }

    @Test
    fun aTapFiresTheOnClickEventOfEveryLeaf() = leafTest { received ->
        val onClick = events(EventTriggers.onClick())

        leaves().forEach { leaf ->
            received.clear()
            show(leaf.build(onClick))
            onNode(hasClickAction()).performClick()
            waitForIdle()

            assertEquals(onClick, firedEvents(received), leaf.name)
        }
    }

    @Test
    fun aLongPressFiresTheOnLongPressEventAndNotTheTapOne() = leafTest { received ->
        val onLongPress = events(EventTriggers.onLongPress())

        leaves().forEach { leaf ->
            received.clear()
            show(leaf.build(onLongPress))
            onNode(hasClickAction()).performTouchInput { longClick() }
            waitForIdle()

            assertEquals(onLongPress, firedEvents(received), leaf.name)
        }
    }

    @Test
    fun aLeafWithOnlyALongPressEventIgnoresATap() = leafTest { received ->
        leaves().forEach { leaf ->
            received.clear()
            show(leaf.build(events(EventTriggers.onLongPress())))
            onNode(hasClickAction()).performClick()
            waitForIdle()

            assertTrue(firedEvents(received).isEmpty(), leaf.name)
        }
    }

    @Test
    fun aLeafWithoutEventsHasNoClickAction() = leafTest {
        leaves().forEach { leaf ->
            show(leaf.build(emptyList()))
            onAllNodes(hasClickAction()).assertCountEquals(0)
        }
    }

    @Test
    fun anAsyncImageStillFiresItsLoadFailureTrigger() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val onFailure = events(EventTriggers.onAsyncImageLoadFailure())

        renderTile(AsyncImageTileRenderer, asyncImage(onFailure), onEvent = { received += it })
        waitUntil(timeoutMillis = 10_000) { firedEvents(received).isNotEmpty() }
        waitForIdle()

        assertEquals(onFailure, firedEvents(received).distinct())
    }

    @Test
    fun anIconExposesItsDescriptionAndNoneWhenAbsent() = tileTest(IconTileRenderer) {
        show(icon(description = "Favorite"))
        onNode(hasContentDescription("Favorite")).assertExists()

        show(icon())
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription)).assertCountEquals(0)
    }
}
