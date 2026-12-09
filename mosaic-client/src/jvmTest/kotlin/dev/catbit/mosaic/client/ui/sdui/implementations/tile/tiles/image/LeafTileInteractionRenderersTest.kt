package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image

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
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.wrapStyle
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
class LeafTileInteractionRenderersTest {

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

    private data class Leaf<T : TileSchema>(
        val name: String,
        val renderer: TileRenderer<T>,
        val build: (List<EventSchema>) -> T,
        val drawables: Map<String, org.jetbrains.compose.resources.DrawableResource>? = null
    )

    private fun leaves(): List<Leaf<out TileSchema>> = listOf(
        Leaf("Icon", IconTileRenderer, { icon(it) }),
        Leaf("Image", ImageTileRenderer, { image(it) }, drawables),
        Leaf("AsyncImage", AsyncImageTileRenderer, { asyncImage(it) }),
        Leaf("Badge", BadgeTileRenderer, { badge(it) })
    )

    private fun <T : TileSchema> ComposeUiTest.render(leaf: Leaf<T>, list: List<EventSchema>, received: MutableList<UIEvent>) =
        renderTile(leaf.renderer, leaf.build(list), onEvent = { received += it }, drawables = leaf.drawables)

    private fun firedEvents(received: List<UIEvent>) =
        received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }

    @Test
    fun aTapFiresTheOnClickEventOfEveryLeaf() {
        leaves().forEach { leaf ->
            val received = mutableListOf<UIEvent>()
            val onClick = events(EventTriggers.onClick())

            runComposeUiTest {
                render(leaf, onClick, received)
                onNode(hasClickAction()).performClick()
            }

            assertEquals(onClick, firedEvents(received), leaf.name)
        }
    }

    @Test
    fun aLongPressFiresTheOnLongPressEventAndNotTheTapOne() {
        leaves().forEach { leaf ->
            val received = mutableListOf<UIEvent>()
            val onLongPress = events(EventTriggers.onLongPress())

            runComposeUiTest {
                render(leaf, onLongPress, received)
                onNode(hasClickAction()).performTouchInput { longClick() }
            }

            assertEquals(onLongPress, firedEvents(received), leaf.name)
        }
    }

    @Test
    fun aLeafWithOnlyALongPressEventIgnoresATap() {
        leaves().forEach { leaf ->
            val received = mutableListOf<UIEvent>()

            runComposeUiTest {
                render(leaf, events(EventTriggers.onLongPress()), received)
                onNode(hasClickAction()).performClick()
            }

            assertTrue(firedEvents(received).isEmpty(), leaf.name)
        }
    }

    @Test
    fun aLeafWithoutEventsHasNoClickAction() {
        leaves().forEach { leaf ->
            runComposeUiTest {
                render(leaf, emptyList(), mutableListOf())
                onAllNodes(hasClickAction()).assertCountEquals(0)
            }
        }
    }

    @Test
    fun anAsyncImageStillFiresItsLoadFailureTrigger() {
        val received = mutableListOf<UIEvent>()
        val onFailure = events(EventTriggers.onAsyncImageLoadFailure())

        runComposeUiTest {
            renderTile(AsyncImageTileRenderer, asyncImage(onFailure), onEvent = { received += it })
            waitUntil(timeoutMillis = 10_000) { firedEvents(received).isNotEmpty() }
        }

        assertEquals(onFailure, firedEvents(received).distinct())
    }

    @Test
    fun anIconExposesItsDescriptionAndNoneWhenAbsent() {
        runComposeUiTest {
            renderTile(IconTileRenderer, icon(description = "Favorite"))
            onNode(hasContentDescription("Favorite")).assertExists()
        }
        runComposeUiTest {
            renderTile(IconTileRenderer, icon())
            onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription)).assertCountEquals(0)
        }
    }
}
