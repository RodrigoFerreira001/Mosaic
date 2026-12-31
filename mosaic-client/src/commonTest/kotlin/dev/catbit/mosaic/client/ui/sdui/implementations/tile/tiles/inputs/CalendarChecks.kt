package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertReddish
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.drawnOver
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DatePickerColorsSchema
import dev.catbit.mosaic.test.TestCase

/** The day [day] of March 2026 on the calendar shown now, whichever of the two the device's region puts first. */
fun TileScreen.march(day: Int): SemanticsNodeInteraction =
    onNode((hasText(" March $day, 2026", substring = true) or hasText(" $day March 2026", substring = true)) and hasClickAction())

/** Taps the day [day] of March 2026. */
fun TileScreen.tapMarch(day: Int) {
    march(day).performClick()
    waitForIdle()
}

private fun TileScreen.ink(node: SemanticsNodeInteraction): Color =
    node.captureToImage().toPixelMap().let { it.drawnOver(it.at(0, 0), 0 until it.width, 0 until it.height) }

/**
 * Checks that the colors given to a calendar titled `HTH` and headed `HDH`, with March 5, 2026 chosen, paint their
 * own part of it. Letters too small to have a pixel of a single color, as at a low density, are only checked to have
 * changed: those are not [exact].
 */
suspend fun TestCase<TileScreen>.theColorsReachTheCalendar(exact: Boolean = true, show: suspend TileScreen.(DatePickerColorsSchema?) -> Unit) {
    val red = given { ColorSchema.Hex("#FF0000") }

    val parts = given {
        mapOf<String, TileScreen.() -> Color>(
            "title" to { ink(onNodeWithText("HTH", useUnmergedTree = true)) },
            "headline" to { ink(onNodeWithText("HDH", useUnmergedTree = true)) },
            "day" to { ink(march(11)) },
            "chosen day" to { march(5).captureToImage().toPixelMap().let { it.at(it.width / 2, it.height / 6) } }
        )
    }

    given { show(null) }

    val default = given { parts.mapValues { (_, read) -> read() } }

    forEachCase(mapOf(
        "title" to DatePickerColorsSchema(titleContentColor = red), "headline" to DatePickerColorsSchema(headlineContentColor = red),
        "day" to DatePickerColorsSchema(dayContentColor = red), "chosen day" to DatePickerColorsSchema(selectedDayContainerColor = red)
    )) { (painted, colors) ->
        given { show(colors) }

        forEachCase(parts) { (part, read) ->
            val shown = whenever { read() }

            then {
                if (part != painted || exact) assertSameColor(if (part == painted) redColor else default.getValue(part), shown, "$painted: $part")
                else assertReddish(shown, painted)
            }
        }
    }
}

/** Whether the year list of the calendar shown now, once opened, offers [year]. */
fun TileScreen.offersYear(year: Int): Boolean = onAllNodes(hasText("Navigate to year $year")).fetchSemanticsNodes().isNotEmpty()

/** Opens the year list of the calendar shown now. */
fun TileScreen.openYears() {
    onNode(hasContentDescription("Switch to selecting a year", substring = true)).performClick()
    waitForIdle()
}

/** Whether the button that switches between the calendar and the text input is there. */
fun TileScreen.hasModeToggle(): Boolean =
    onAllNodes(hasContentDescription("input mode", substring = true)).fetchSemanticsNodes().isNotEmpty()
