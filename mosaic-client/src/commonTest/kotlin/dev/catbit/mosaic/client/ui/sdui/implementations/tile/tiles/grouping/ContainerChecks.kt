package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.isNotInteractive
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

/** What a tap or a long press on a container does. */
internal enum class Gestures { CLICK_AND_LONG_PRESS, ONLY_LONG_PRESS, NONE }

/** The fields every tile has, for a check to fill. */
internal class Base(
    val tiles: List<TileSchema>,
    val events: List<EventSchema> = emptyList(),
    val visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
    val style: StyleSchema = fixedStyle(100, 100)
)

/** A tile of [width] by [height] that draws its [color], if any. */
internal fun block(
    id: String,
    width: Int,
    height: Int,
    color: String? = null,
    terms: List<String>? = null,
    events: List<EventSchema>? = null,
    style: StyleSchema = fixedStyle(width, height)
): TileSchema = BoxTileSchema(
    id = id, tiles = persistentListOf(), events = events?.toPersistentList(),
    style = style.copy(background = color?.let { BackgroundSchema.SolidColor(ColorSchema.Hex(it)) }),
    searchableTerms = terms?.toPersistentList(), visibility = TileSchema.Visibility.VISIBLE, alignment = AlignmentSchema.TwoDimensional.TopStart
)

/** The text [text] at [fontSize], as wide and tall as it needs. */
internal fun text(id: String, text: String, fontSize: Int = 16): TileSchema = decodeTile(
    """{"type":"SimpleText","id":"$id","visibility":"VISIBLE","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"text":"$text","fontSize":$fontSize}"""
)

/** A style of the given [width] and [height], each wrapping the content when not given. */
internal fun sized(
    width: SizeSchema.Behavior.Horizontal = SizeSchema.Behavior.Horizontal.Wrap,
    height: SizeSchema.Behavior.Vertical = SizeSchema.Behavior.Vertical.Wrap
) = StyleSchema(size = SizeSchema(width = width, height = height))

/** Where each of the tiles named `i0`, `i1`… starts, as `x,y`. */
internal fun TileScreen.starts(count: Int) = List(count) { place("i$it").substringBefore(" ") }

/** The width and height of the tile [id], as `widthxheight`. */
internal fun TileScreen.sizeOf(id: String) = place(id).substringAfter(" ")

/** Whether the tile [id] is on the screen. */
@OptIn(ExperimentalTestApi::class)
internal fun TileScreen.isShown(id: String) =
    onAllNodes(hasTestTag(id), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

/**
 * Checks what every container does with the fields all tiles have, for the one [make] builds: the base contract, one
 * `OnDisplay` for as long as it is on the screen, and the [gestures] it reacts to, only when it declares them, which
 * a child with its own events keeps for itself.
 */
@OptIn(ExperimentalTestApi::class)
internal suspend fun TileScreen.isAContainer(gestures: Gestures = Gestures.CLICK_AND_LONG_PRESS, displays: Boolean = true, make: (Base) -> TileSchema) {
    val child = block("i0", 40, 40, "#00FF00")
    followsTheBaseContract { make(Base(listOf(child), visibility = it)) }

    val display = listener("display", EventTriggers.onDisplay())
    show(make(Base(listOf(child), listOf(display))))
    update("visibility" to "INVISIBLE")
    update("visibility" to "VISIBLE")
    assertEquals(if (displays) listOf("display") else emptyList(), harness.ran, "it tells once that it is on the screen")

    val onClick = listener("click", EventTriggers.onClick())
    val onLongPress = listener("long", EventTriggers.onLongPress())
    when (gestures) {
        Gestures.CLICK_AND_LONG_PRESS -> {
            firesOnlyTheGesturesItDeclares { make(Base(listOf(child), it)) }

            show(make(Base(listOf(child), listOf(onClick))))
            node().performTouchInput { click() }
            waitForIdle()
            assertEquals(listOf("click"), harness.ran, "a container with only OnClick")
        }
        Gestures.ONLY_LONG_PRESS -> {
            show(make(Base(listOf(child), listOf(onClick, onLongPress))))
            node().performTouchInput { click() }
            waitForIdle()
            assertEquals(emptyList(), harness.ran, "a tap")
            node().performTouchInput { longClick() }
            waitForIdle()
            assertEquals<List<Pair<String, Any?>>>(listOf("long" to null), harness.received, "a long press")

            show(make(Base(listOf(child))))
            node().assert(isNotInteractive)
        }
        Gestures.NONE -> {
            show(make(Base(listOf(child), listOf(onClick, onLongPress))))
            node().performTouchInput { click() }
            waitForIdle()
            node().performTouchInput { longClick() }
            waitForIdle()
            assertEquals(emptyList(), harness.ran)
            node().assert(isNotInteractive)
        }
    }

    val clickable = block("i0", 40, 40, "#00FF00", events = listOf(listener("child", EventTriggers.onClick())))
    show(make(Base(listOf(clickable), listOf(onClick, onLongPress))))
    node("i0").performTouchInput { click() }
    waitForIdle()
    assertEquals(listOf("child"), harness.ran, "a tap on a child that has its own OnClick")
}

/** Checks which children a filter leaves on the screen, for the container [make] builds with a term and those children. */
internal suspend fun TileScreen.filtersItsChildren(make: (String?, List<TileSchema>) -> TileSchema) {
    val children = listOf(
        block("green apple", 10, 10, terms = listOf("Green", "Apple")),
        block("grape", 10, 10, terms = listOf("grape")),
        block("banana", 10, 10, terms = listOf("banana")),
        block("no term", 10, 10),
        block("empty", 10, 10, terms = emptyList())
    )
    fun shown() = children.map { it.id }.filter { isShown(it) }
    val all = children.map { it.id }

    mapOf(
        null to all,
        "" to all,
        "apple" to listOf("green apple"),
        "AP" to listOf("green apple", "grape"),
        "an" to listOf("banana"),
        "kiwi" to emptyList()
    ).forEach { (term, expected) ->
        show(make(term, children))
        assertEquals(expected, shown(), "filtered by $term")
    }

    update("filterChildrenByTerm" to "banana")
    assertEquals(listOf("banana"), shown(), "after the server changes the term")
    update("filterChildrenByTerm" to "")
    assertEquals(all, shown(), "after the server clears it")
}
