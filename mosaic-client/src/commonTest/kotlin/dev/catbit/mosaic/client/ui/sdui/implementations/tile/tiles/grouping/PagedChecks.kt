package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.pager.ScrollPagerTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.pager.ScrollPagerTileEventSchema.Where
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPageChangedEventTrigger.Direction
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import kotlin.test.assertEquals

/** A command to the page [where] of the tile [tile]. */
internal fun toPage(where: Where, smoothly: Boolean = false, tile: String = TILE) =
    ScrollPagerTileEventSchema("scroll", EventTriggers.onClick(), null, tile, where, smoothly)

/**
 * Checks what a pager or a carousel does with its pages, for the tile [make] builds and [swipeToNext] moves forward:
 * each change tells the directions it matches, with the index, whoever makes it, and going past an end does nothing.
 */
@OptIn(ExperimentalTestApi::class)
internal suspend fun TileScreen.tellsEachPageItIsOn(swipeToNext: TileScreen.() -> Unit, lock: (TileSchema) -> TileSchema, make: (Base) -> TileSchema) {
    val events = listOf(
        listener("any", EventTriggers.onPageChanged(Direction.Any)), listener("start", EventTriggers.onPageChanged(Direction.Start)),
        listener("end", EventTriggers.onPageChanged(Direction.End)), listener("second", EventTriggers.onPageChanged(Direction.Index(1)))
    )
    fun told(vararg commands: EventSchema): List<Pair<String, Any?>> {
        val before = harness.received.size
        commands.forEach { run(it) }
        return harness.received.drop(before)
    }

    listOf(false, true).forEach { smoothly ->
        show(make(Base(squares(3), events)))
        assertEquals(emptyList(), harness.ran, "the first page is not a change")
        assertEquals<List<Pair<String, Any?>>>(emptyList(), told(toPage(Where.PreviousPage, smoothly), toPage(Where.Begin, smoothly)), "before the first page")
        assertEquals<List<Pair<String, Any?>>>(listOf("any" to 1, "second" to 1), told(toPage(Where.NextPage, smoothly)))
        assertEquals<List<Pair<String, Any?>>>(listOf("any" to 2, "end" to 2), told(toPage(Where.NextPage, smoothly)))
        assertEquals<List<Pair<String, Any?>>>(emptyList(), told(toPage(Where.NextPage, smoothly), toPage(Where.End, smoothly)), "past the last page")
        assertEquals<List<Pair<String, Any?>>>(listOf("any" to 1, "second" to 1), told(toPage(Where.PreviousPage, smoothly)))
        assertEquals<List<Pair<String, Any?>>>(listOf("any" to 0, "start" to 0), told(toPage(Where.Begin, smoothly)))
        assertEquals<List<Pair<String, Any?>>>(emptyList(), told(toPage(Where.End, smoothly, tile = "another")), "a command to another tile")
    }

    show(make(Base(squares(1), events)))
    assertEquals<List<Pair<String, Any?>>>(emptyList(), told(toPage(Where.End), toPage(Where.NextPage)), "a single page")
    show(make(Base(emptyList(), events)))
    assertEquals<List<Pair<String, Any?>>>(emptyList(), told(toPage(Where.End), toPage(Where.NextPage), toPage(Where.Begin)), "no page")

    show(make(Base(squares(3), events)))
    swipeToNext()
    waitForIdle()
    assertEquals<List<Pair<String, Any?>>>(listOf("any" to 1, "second" to 1), harness.received, "a swipe")

    show(lock(make(Base(squares(3), events))))
    swipeToNext()
    waitForIdle()
    assertEquals(emptyList(), harness.ran, "a swipe on one the user cannot scroll")
    assertEquals<List<Pair<String, Any?>>>(listOf("any" to 1, "second" to 1), told(toPage(Where.NextPage)), "which still obeys commands")
}

private val itemColors = listOf("#FF0000" to Color.Red, "#00FF00" to Color.Green, "#0000FF" to Color.Blue, "#FFFF00" to Color.Yellow, "#FF00FF" to Color.Magenta)

/** Five items that fill theirs, each of its own color, in a tile [width] wide. */
internal fun colored(width: Int) = Base(
    itemColors.mapIndexed { index, (hex, _) -> block("i$index", 0, 0, hex, style = sized(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fill())) },
    style = fixedStyle(width, 60)
)

/** From where to where each of the [colored] items is drawn, halfway down the tile, or `null` for one that is not. */
internal fun TileScreen.shares(): List<IntRange?> = pixels().let { pixels ->
    itemColors.map { (_, color) -> (0 until pixels.width).filter { pixels.at(it, pixels.height / 2) == color }.takeIf { it.isNotEmpty() }?.let { it.first()..it.last() } }
}

internal suspend fun TileScreen.shares(tile: TileSchema): List<IntRange?> {
    show(tile)
    return shares()
}
