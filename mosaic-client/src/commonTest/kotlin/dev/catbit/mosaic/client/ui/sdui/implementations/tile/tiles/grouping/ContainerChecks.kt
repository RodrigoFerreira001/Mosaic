package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.firesOnlyTheGesturesItDeclares
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
import dev.catbit.mosaic.test.TestCase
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
internal suspend fun TestCase<TileScreen>.isAContainer(gestures: Gestures = Gestures.CLICK_AND_LONG_PRESS, displays: Boolean = true, make: (Base) -> TileSchema) {
    val child = given { block("i0", 40, 40, "#00FF00") }
    val onClick = given { listener("click", EventTriggers.onClick()) }
    val onLongPress = given { listener("long", EventTriggers.onLongPress()) }

    case("the base contract") { followsTheBaseContract { make(Base(listOf(child), visibility = it)) } }

    case("shown, hidden and shown again") {
        given { show(make(Base(listOf(child), listOf(listener("display", EventTriggers.onDisplay()))))) }

        whenever {
            update("visibility" to "INVISIBLE")
            update("visibility" to "VISIBLE")
        }

        then { assertEquals(if (displays) listOf("display") else emptyList(), harness.ran, "it tells once that it is on the screen") }
    }

    when (gestures) {
        Gestures.CLICK_AND_LONG_PRESS -> {
            firesOnlyTheGesturesItDeclares { make(Base(listOf(child), it)) }

            case("a tap on one with only OnClick") {
                given { show(make(Base(listOf(child), listOf(onClick)))) }

                whenever {
                    node().performTouchInput { click() }
                    waitForIdle()
                }

                then { assertEquals(listOf("click"), harness.ran) }
            }
        }
        Gestures.ONLY_LONG_PRESS -> {
            case("a tap") {
                given { show(make(Base(listOf(child), listOf(onClick, onLongPress)))) }

                whenever {
                    node().performTouchInput { click() }
                    waitForIdle()
                }

                then { assertEquals(emptyList(), harness.ran) }
            }

            case("a long press") {
                whenever {
                    node().performTouchInput { longClick() }
                    waitForIdle()
                }

                then { assertEquals<List<Pair<String, Any?>>>(listOf("long" to null), harness.received) }
            }

            case("without events") {
                whenever { show(make(Base(listOf(child)))) }

                then { node().assert(isNotInteractive) }
            }
        }
        Gestures.NONE -> case("a tap and a long press") {
            given { show(make(Base(listOf(child), listOf(onClick, onLongPress)))) }

            whenever {
                node().performTouchInput { click() }
                waitForIdle()
                node().performTouchInput { longClick() }
                waitForIdle()
            }

            then {
                assertEquals(emptyList(), harness.ran)
                node().assert(isNotInteractive)
            }
        }
    }

    case("a tap on a child that has its own OnClick") {
        given {
            val clickable = block("i0", 40, 40, "#00FF00", events = listOf(listener("child", EventTriggers.onClick())))
            show(make(Base(listOf(clickable), listOf(onClick, onLongPress))))
        }

        whenever {
            node("i0").performTouchInput { click() }
            waitForIdle()
        }

        then { assertEquals(listOf("child"), harness.ran) }
    }
}

/** Checks which children a filter leaves on the screen, for the container [make] builds with a term and those children. */
internal suspend fun TestCase<TileScreen>.filtersItsChildren(make: (String?, List<TileSchema>) -> TileSchema) {
    val children = given {
        listOf(
            block("green apple", 10, 10, terms = listOf("Green", "Apple")),
            block("grape", 10, 10, terms = listOf("grape")),
            block("banana", 10, 10, terms = listOf("banana")),
            block("no term", 10, 10),
            block("empty", 10, 10, terms = emptyList())
        )
    }

    fun TileScreen.shown() = children.map { it.id }.filter { isShown(it) }

    val all = given { children.map { it.id } }

    forEachCase(mapOf(
        null to all,
        "" to all,
        "apple" to listOf("green apple"),
        "AP" to listOf("green apple", "grape"),
        "an" to listOf("banana"),
        "kiwi" to emptyList()
    )) { (term, expected) ->
        whenever { show(make(term, children)) }

        then { assertEquals(expected, shown(), "filtered by $term") }
    }

    case("after the server changes the term") {
        whenever { update("filterChildrenByTerm" to "banana") }

        then { assertEquals(listOf("banana"), shown(), "after the server changes the term") }
    }

    case("after the server clears it") {
        whenever { update("filterChildrenByTerm" to "") }

        then { assertEquals(all, shown(), "after the server clears it") }
    }
}
