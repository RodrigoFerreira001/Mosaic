package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation

import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.block
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.inBox
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.EasingType
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PauseAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PlayAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.ResumeAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.SeekAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.StopAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import kotlin.math.abs
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf

/** A red tile of [width] by [height]. */
internal fun red(id: String = "red", width: Int = 40, height: Int = 20) = block(id, width, height, "#FF0000")

/** A second of an even pace, so that a time in milliseconds is a progress in thousandths. */
internal val evenSecond = AnimationSpecSchema.Tween(durationMillis = 1000, delayMillis = 0, easing = EasingType.LINEAR)

/** A listener for each trigger an animation can fire, named after it. */
internal val animationListeners = listOf(
    listener("start", EventTriggers.onAnimationStart()), listener("repeat", EventTriggers.onAnimationRepeat()),
    listener("end", EventTriggers.onAnimationEnd()), listener("cancel", EventTriggers.onAnimationCancel())
)

/** A box of [width] by [height] named `room` with [tiles] in it. */
internal fun room(vararg tiles: TileSchema, width: Int = 200, height: Int = 100) =
    inBox(*tiles, id = "room", style = fixedStyle(width, height))

/** The room with [tile] in its middle. */
internal fun middle(tile: TileSchema): TileSchema = BoxTileSchema(
    id = "room", tiles = persistentListOf(tile), events = null, style = fixedStyle(200, 100), searchableTerms = null,
    visibility = TileSchema.Visibility.VISIBLE, alignment = AlignmentSchema.TwoDimensional.Center
)

/** Shows [tiles] with a clock that only moves with [after]. */
internal suspend fun TileScreen.showStill(vararg tiles: TileSchema) {
    mainClock.autoAdvance = false
    show(*tiles)
}

/** Lets [millis] of the animations go by. */
internal fun TileScreen.after(millis: Long) {
    mainClock.advanceTimeBy(millis)
    waitForIdle()
}

/** Runs [events] and lets the tiles hear what they broadcast, which takes them a frame. */
internal fun TileScreen.command(vararg events: EventSchema) {
    run(*events)
    after(16)
}

internal fun play(tile: String = TILE, fromStart: Boolean = true, reverse: Boolean = false, speed: Float = 1f) =
    PlayAnimationEventSchema("play", EventTriggers.onClick(), null, tile, fromStart, reverse, speed)

internal fun pause(tile: String = TILE) = PauseAnimationEventSchema("pause", EventTriggers.onClick(), null, tile)

internal fun resume(tile: String = TILE) = ResumeAnimationEventSchema("resume", EventTriggers.onClick(), null, tile)

internal fun stop(reset: Boolean = true, tile: String = TILE) = StopAnimationEventSchema("stop", EventTriggers.onClick(), null, tile, reset)

internal fun seek(fraction: Float, tile: String = TILE) = SeekAnimationEventSchema("seek", EventTriggers.onClick(), null, tile, fraction)

/** Where red is drawn in the room, as left, top, width and height, or `null` when there is none. */
internal fun TileScreen.redInTheRoom(): List<Int>? {
    val room = pixels("room")
    val spots = (0 until room.height).flatMap { y -> (0 until room.width).filter { room.at(it, y).run { green < 0.5f && blue < 0.5f } }.map { it to y } }
    if (spots.isEmpty()) return null
    val left = spots.minOf { it.first }
    val top = spots.minOf { it.second }
    return listOf(left, top, spots.maxOf { it.first } - left + 1, spots.maxOf { it.second } - top + 1)
}

/** How opaque red is at [x], [y] of the room, from 0 to 1. */
internal fun TileScreen.opacityAt(x: Int, y: Int): Float {
    val room = pixels("room")
    val background = room.at(room.width - 1, room.height - 1).green
    return (background - room.at(x, y).green) / background
}

/** Checks two rectangles are the same but for [tolerance] pixels on each number. */
internal fun assertNear(expected: List<Int>?, actual: List<Int>?, tolerance: Int = 1, message: String = "") = assertTrue(
    expected == actual || expected != null && actual != null && expected.zip(actual).all { (a, b) -> abs(a - b) <= tolerance },
    "$message: expected $expected, was $actual"
)

internal fun assertNear(expected: Float, actual: Float, tolerance: Float = 0.04f, message: String = "") =
    assertTrue(abs(expected - actual) <= tolerance, "$message: expected $expected, was $actual")
