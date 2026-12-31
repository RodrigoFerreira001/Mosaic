package dev.catbit.mosaic.client.test.support

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.test.TestCase
import kotlin.math.abs
import kotlin.test.assertTrue

/** A color set to red: the [parts] of a tile it is meant to paint, and the [states] it is meant to paint them in. */
class RedColor<C, P, S>(val name: String, val colors: C, val parts: Set<P>, val states: Set<S>)

/**
 * Checks that each of [reds] paints its parts, in its states, and changes nothing else in any of [states], for the
 * tile [make] builds and whose parts [partsShown] reads off the screen. [shownThrough] tells, for a part, the
 * translucent ones over it, whose color on screen changes with it. [assertPainted] is how a painted part is checked.
 */
suspend fun <C, P, S> TestCase<TileScreen>.eachColorPaintsOnlyItsPart(
    states: Iterable<S>,
    reds: List<RedColor<C, P, S>>,
    partsShown: TileScreen.() -> Map<P, Color>,
    shownThrough: Map<P, Set<P>> = emptyMap(),
    assertPainted: (Color, String) -> Unit = { color, message -> assertSameColor(redColor, color, message) },
    make: (S, C?) -> TileSchema
) {
    forEachCase(states) { state ->
        given { show(make(state, null)) }

        val default = given { partsShown() }

        forEachCase(reds) { red ->
            whenever { show(make(state, red.colors)) }

            then {
                val shown = partsShown()
                val painted = if (state in red.states) red.parts else emptySet()
                painted.forEach { assertPainted(shown.getValue(it), "${red.name} while $state: $it") }
                (default.keys - painted - painted.flatMap { shownThrough[it].orEmpty() }.toSet()).forEach {
                    assertSameColor(default.getValue(it), shown.getValue(it), "${red.name} while $state leaves $it")
                }
            }
        }
    }
}

/** Checks two colors are the same but for the rounding of blending them. */
fun assertSameColor(expected: Color, actual: Color, message: String) =
    assertTrue(distance(expected, actual) < 0.03f, "$message: expected $expected, was $actual")

/** Checks [actual] is red, or the blend of it that a glyph too small to have a pixel of a single color is left with. */
fun assertReddish(actual: Color, message: String) =
    assertTrue(actual.red > actual.green + 0.3f && actual.red > actual.blue + 0.3f, "$message: expected a red, was $actual")

/** The color farthest from [color] among the pixels of [xs] and [ys]: that of a glyph or a dot drawn over it. */
fun PixelMap.drawnOver(color: Color, xs: IntRange, ys: IntRange): Color =
    xs.flatMap { x -> ys.map { y -> at(x, y) } }.maxBy { distance(it, color) }

private fun distance(a: Color, b: Color) = abs(a.red - b.red) + abs(a.green - b.green) + abs(a.blue - b.blue)
