package dev.catbit.mosaic.client.test.support

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap

/** The smallest rectangle holding every pixel of [color], as left, top, right, bottom (inclusive), or `null` when there is none. */
fun PixelMap.boundsOf(color: Color): List<Int>? {
    var left = Int.MAX_VALUE
    var top = Int.MAX_VALUE
    var right = -1
    var bottom = -1
    for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) {
        left = minOf(left, x)
        top = minOf(top, y)
        right = maxOf(right, x)
        bottom = maxOf(bottom, y)
    }
    return if (right < 0) null else listOf(left, top, right, bottom)
}

/** Which of [colors] have at least one pixel. */
fun PixelMap.colorsAmong(colors: Set<Color>): Set<Color> = colors.filterTo(mutableSetOf()) { boundsOf(it) != null }

/** Whether both captures have the same size and the same pixels. */
fun PixelMap.sameAs(other: PixelMap): Boolean =
    width == other.width && height == other.height &&
        (0 until height).all { y -> (0 until width).all { x -> this[x, y] == other[x, y] } }

/** How many separate runs of [color] the row [y] has. */
fun PixelMap.runsInRow(y: Int, color: Color): Int =
    (0 until width).count { x -> at(x, y) == color && (x == 0 || at(x - 1, y) != color) }

/** How many pixels of [color] the column [x] has. */
fun PixelMap.countInColumn(x: Int, color: Color): Int = (0 until height).count { y -> at(x, y) == color }
