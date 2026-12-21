package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.carousel.CarouselTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.flex_box.FlexBoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.flow_row.FlowRowTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_column.LazyColumnTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_row.LazyRowTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.pager.PagerTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CarouselTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlowRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PagerTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.column.ColumnTileRenderer
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag

@OptIn(ExperimentalTestApi::class)
class ContainerLongPressRenderersTest : PlatformUiTest() {

    private class Container(val id: String, val firesOnClick: Boolean, val build: (SerializableImmutableList<EventSchema>) -> TileSchema)

    private val containerStyle = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Fixed(200),
            height = SizeSchema.Behavior.Vertical.Fixed(80)
        )
    )

    private fun events(vararg triggers: EventTrigger): List<EventSchema> =
        triggers.mapIndexed { index, trigger -> TriggerEventEventSchema("e$index", trigger, null, "target") }

    private fun child() = BoxTileSchema(
        id = "child",
        tiles = persistentListOf(),
        events = null,
        style = StyleSchema(
            size = SizeSchema(
                width = SizeSchema.Behavior.Horizontal.Fixed(40),
                height = SizeSchema.Behavior.Vertical.Fixed(40)
            )
        ),
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private val containers = listOf(
        Container("FlowRow", true) { events ->
            FlowRowTileSchema(
                id = "FlowRow", tiles = persistentListOf(child()), events = events, style = containerStyle,
                searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE
            )
        },
        Container("FlexBox", true) { events ->
            FlexBoxTileSchema(
                id = "FlexBox", tiles = persistentListOf(child()), events = events, style = containerStyle,
                searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE
            )
        },
        Container("LazyColumn", true) { events ->
            LazyColumnTileSchema(
                id = "LazyColumn", tiles = persistentListOf(child()), events = events, style = containerStyle,
                searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
                arrangement = ArrangementSchema.Vertical.Top, alignment = AlignmentSchema.Horizontal.Start
            )
        },
        Container("LazyRow", true) { events ->
            LazyRowTileSchema(
                id = "LazyRow", tiles = persistentListOf(child()), events = events, style = containerStyle,
                searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
                arrangement = ArrangementSchema.Horizontal.Start, alignment = AlignmentSchema.Vertical.Top
            )
        },
        Container("Carousel", false) { events ->
            CarouselTileSchema(
                id = "Carousel", tiles = persistentListOf(child(), child()), events = events, style = containerStyle,
                searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
                type = CarouselTileSchema.CarouselTypeSchema.Uncontained(itemWidth = 60)
            )
        },
        Container("Pager", false) { events ->
            PagerTileSchema(
                id = "Pager", tiles = persistentListOf(child(), child()), events = events, style = containerStyle,
                searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE
            )
        }
    )

    private val renderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(
        BoxTileSchema::class to BoxTileRenderer,
        FlowRowTileSchema::class to FlowRowTileRenderer,
        FlexBoxTileSchema::class to FlexBoxTileRenderer,
        LazyColumnTileSchema::class to LazyColumnTileRenderer,
        LazyRowTileSchema::class to LazyRowTileRenderer,
        CarouselTileSchema::class to CarouselTileRenderer,
        PagerTileSchema::class to PagerTileRenderer
    )

    private suspend fun ComposeUiTest.renderAll(events: List<EventSchema>, received: MutableList<UIEvent>) = renderTile(
        ColumnTileRenderer,
        ColumnTileSchema(
            id = "all",
            tiles = persistentListOf(*containers.map { it.build(persistentListOf(*events.toTypedArray())) }.toTypedArray()),
            events = null, style = StyleSchema.default(), searchableTerms = null, filterChildrenByTerm = null,
            visibility = TileSchema.Visibility.VISIBLE,
            arrangement = ArrangementSchema.Vertical.Top, alignment = AlignmentSchema.Horizontal.Start
        ),
        onEvent = { received += it },
        childRenderers = renderers,
        density = 1f
    )

    private val hasLongClick = SemanticsMatcher.keyIsDefined(SemanticsActions.OnLongClick)

    private fun inside(container: Container) = hasTestTag(container.id) or hasAnyAncestor(hasTestTag(container.id))

    private fun fired(received: List<UIEvent>, container: Container) = received
        .filterIsInstance<UIEvent.EventSchemaHolderUIEvent>()
        .filter { it.originTileId == container.id }
        .flatMap { it.events }

    @Test
    fun aLongPressFiresTheOnLongPressEventOfEveryContainer() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val onLongPress = events(EventTriggers.onLongPress())
        renderAll(onLongPress, received)

        containers.forEach { container ->
            onNode(hasTestTag(container.id)).performTouchInput { longClick() }
            waitForIdle()

            assertEquals(onLongPress, fired(received, container), container.id)
        }
    }

    @Test
    fun aPlainTapFiresNoOnLongPressEvent() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        renderAll(events(EventTriggers.onLongPress()), received)

        containers.forEach { container ->
            onNode(hasTestTag(container.id)).performClick()
            waitForIdle()

            assertTrue(fired(received, container).isEmpty(), container.id)
        }
    }

    @Test
    fun aContainerWithoutAnEventHasNoLongClickAction() = runComposeUiTest {
        renderAll(emptyList(), mutableListOf())

        containers.forEach { container ->
            onAllNodes(hasLongClick and inside(container)).assertCountEquals(0)
        }
    }

    @Test
    fun onClickStillFiresOnTheFourContainersThatHaveIt() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val onClick = events(EventTriggers.onClick())
        renderAll(onClick, received)

        containers.filter { it.firesOnClick }.forEach { container ->
            onNode(hasClickAction() and hasTestTag(container.id)).performClick()
            waitForIdle()

            assertEquals(onClick, fired(received, container), container.id)
        }
    }

    @Test
    fun theCarouselAndThePagerNeverFireOnClick() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        renderAll(events(EventTriggers.onClick()), received)

        containers.filter { !it.firesOnClick }.forEach { container ->
            onAllNodes(hasClickAction() and inside(container)).assertCountEquals(0)
            onNode(hasTestTag(container.id)).performClick()
            waitForIdle()

            assertTrue(fired(received, container).isEmpty(), container.id)
        }
    }
}
