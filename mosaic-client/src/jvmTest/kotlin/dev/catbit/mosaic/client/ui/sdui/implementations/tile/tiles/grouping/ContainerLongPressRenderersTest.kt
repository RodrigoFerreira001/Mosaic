package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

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
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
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

@OptIn(ExperimentalTestApi::class)
class ContainerLongPressRenderersTest {

    private class Container(
        val name: String,
        val firesOnClick: Boolean,
        val render: ComposeUiTest.(List<EventSchema>, MutableList<UIEvent>) -> Unit
    )

    private val boxRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(BoxTileSchema::class to BoxTileRenderer)

    private val containerStyle = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Fixed(200),
            height = SizeSchema.Behavior.Vertical.Fixed(80)
        )
    )

    private fun events(vararg triggers: EventTrigger): List<EventSchema> =
        triggers.mapIndexed { index, trigger -> TriggerEventEventSchema("e$index", trigger, null, "target") }

    private fun immutable(list: List<EventSchema>) = persistentListOf(*list.toTypedArray())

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

    private fun <T : TileSchema> ComposeUiTest.show(renderer: TileRenderer<T>, tile: T, received: MutableList<UIEvent>) =
        renderTile(renderer, tile, onEvent = { received += it }, childRenderers = boxRenderers, density = 1f)

    private val containers = listOf(
        Container("FlowRow", true) { list, received ->
            show(
                FlowRowTileRenderer,
                FlowRowTileSchema(
                    id = "c", tiles = persistentListOf(child()), events = immutable(list), style = containerStyle,
                    searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE
                ),
                received
            )
        },
        Container("FlexBox", true) { list, received ->
            show(
                FlexBoxTileRenderer,
                FlexBoxTileSchema(
                    id = "c", tiles = persistentListOf(child()), events = immutable(list), style = containerStyle,
                    searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE
                ),
                received
            )
        },
        Container("LazyColumn", true) { list, received ->
            show(
                LazyColumnTileRenderer,
                LazyColumnTileSchema(
                    id = "c", tiles = persistentListOf(child()), events = immutable(list), style = containerStyle,
                    searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
                    arrangement = ArrangementSchema.Vertical.Top, alignment = AlignmentSchema.Horizontal.Start
                ),
                received
            )
        },
        Container("LazyRow", true) { list, received ->
            show(
                LazyRowTileRenderer,
                LazyRowTileSchema(
                    id = "c", tiles = persistentListOf(child()), events = immutable(list), style = containerStyle,
                    searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
                    arrangement = ArrangementSchema.Horizontal.Start, alignment = AlignmentSchema.Vertical.Top
                ),
                received
            )
        },
        Container("Carousel", false) { list, received ->
            show(
                CarouselTileRenderer,
                CarouselTileSchema(
                    id = "c", tiles = persistentListOf(child(), child()), events = immutable(list), style = containerStyle,
                    searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
                    type = CarouselTileSchema.CarouselTypeSchema.Uncontained(itemWidth = 60)
                ),
                received
            )
        },
        Container("Pager", false) { list, received ->
            show(
                PagerTileRenderer,
                PagerTileSchema(
                    id = "c", tiles = persistentListOf(child(), child()), events = immutable(list), style = containerStyle,
                    searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE
                ),
                received
            )
        }
    )

    private val hasLongClick = SemanticsMatcher.keyIsDefined(SemanticsActions.OnLongClick)

    private fun fired(received: List<UIEvent>) =
        received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }

    @Test
    fun aLongPressFiresTheOnLongPressEventOfEveryContainer() {
        containers.forEach { container ->
            val received = mutableListOf<UIEvent>()
            val onLongPress = events(EventTriggers.onLongPress())

            runComposeUiTest {
                container.render(this, onLongPress, received)
                onNode(hasLongClick).performTouchInput { longClick() }
            }

            assertEquals(onLongPress, fired(received), container.name)
        }
    }

    @Test
    fun aPlainTapFiresNoOnLongPressEvent() {
        containers.forEach { container ->
            val received = mutableListOf<UIEvent>()

            runComposeUiTest {
                container.render(this, events(EventTriggers.onLongPress()), received)
                onNode(hasClickAction()).performClick()
            }

            assertTrue(fired(received).isEmpty(), container.name)
        }
    }

    @Test
    fun aContainerWithoutAnEventHasNoLongClickAction() {
        containers.forEach { container ->
            runComposeUiTest {
                container.render(this, emptyList(), mutableListOf())
                onAllNodes(hasLongClick).assertCountEquals(0)
            }
        }
    }

    @Test
    fun onClickStillFiresOnTheFourContainersThatHaveIt() {
        containers.filter { it.firesOnClick }.forEach { container ->
            val received = mutableListOf<UIEvent>()
            val onClick = events(EventTriggers.onClick())

            runComposeUiTest {
                container.render(this, onClick, received)
                onNode(hasClickAction()).performClick()
            }

            assertEquals(onClick, fired(received), container.name)
        }
    }

    @Test
    fun theCarouselAndThePagerNeverFireOnClick() {
        containers.filter { !it.firesOnClick }.forEach { container ->
            val received = mutableListOf<UIEvent>()

            runComposeUiTest {
                container.render(this, events(EventTriggers.onClick()), received)
                onAllNodes(hasClickAction()).assertCountEquals(0)
            }

            assertTrue(fired(received).isEmpty(), container.name)
        }
    }
}
