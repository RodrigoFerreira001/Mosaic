package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.checkListeners
import dev.catbit.mosaic.client.test.support.drawnOver
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.flipsAndTellsOnEachTap
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.isDisabledForReal
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SwitchColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.SwitchTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SwitchTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")

    private enum class Part { THUMB, TRACK, BORDER, ICON }

    private enum class State(val enabled: Boolean, val checked: Boolean) {
        ON(true, true), OFF(true, false), DISABLED_ON(false, true), DISABLED_OFF(false, false)
    }

    private fun switch(
        checked: Boolean = false,
        enabled: Boolean = true,
        colors: SwitchColorsSchema? = null,
        thumbIcon: IconSchema? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = checkListeners
    ) = SwitchTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        checked = checked,
        enabled = enabled,
        colors = colors,
        thumbIcon = thumbIcon
    )

    /** The color of each part of the switch shown now, at [ZOOM]. */
    private fun TileScreen.colorsOf(checked: Boolean): Map<Part, Color> = pixels().let { pixels ->
        val thumb = if (checked) 10f else -10f
        val thumbColor = pixels.fromCenter(thumb, -10f)
        val around = ((pixels.width / 2 + (thumb - 6) * ZOOM).toInt()..(pixels.width / 2 + (thumb + 6) * ZOOM).toInt())
        val lines = ((pixels.height / 2 - 6 * ZOOM).toInt()..(pixels.height / 2 + 6 * ZOOM).toInt())
        mapOf(
            Part.THUMB to thumbColor,
            Part.TRACK to pixels.fromCenter(-thumb, 0f),
            Part.BORDER to pixels.fromCenter(0f, -15f),
            Part.ICON to pixels.drawnOver(thumbColor, around, lines)
        )
    }

    @Test
    fun eachStateHasItsOwnColors() = tileScreenTest(ZOOM) {
        given {
            show(switch(checked = true, thumbIcon = IconSchema("check", size = 16)))
            assertEquals(
                mapOf(
                    Part.THUMB to themeColor { onPrimary }, Part.TRACK to themeColor { primary },
                    Part.BORDER to themeColor { primary }, Part.ICON to themeColor { onPrimaryContainer }
                ),
                colorsOf(true)
            )
        }

        whenever { show(switch(thumbIcon = IconSchema("check", size = 16))) }

        then {
            assertEquals(
                mapOf(
                    Part.THUMB to themeColor { outline }, Part.TRACK to themeColor { surfaceContainerHighest },
                    Part.BORDER to themeColor { outline }, Part.ICON to themeColor { surfaceContainerHighest }
                ),
                colorsOf(false)
            )
        }
    }

    @Test
    fun eachColorPaintsOnlyItsPartInItsState() = tileScreenTest(ZOOM) {
        val reds = given {
            listOf(
                RedColor("checkedThumbColor", SwitchColorsSchema(checkedThumbColor = red), setOf(Part.THUMB), setOf(State.ON)),
                RedColor("checkedTrackColor", SwitchColorsSchema(checkedTrackColor = red), setOf(Part.TRACK), setOf(State.ON)),
                RedColor("checkedBorderColor", SwitchColorsSchema(checkedBorderColor = red), setOf(Part.BORDER), setOf(State.ON)),
                RedColor("checkedIconColor", SwitchColorsSchema(checkedIconColor = red), setOf(Part.ICON), setOf(State.ON)),
                RedColor("uncheckedThumbColor", SwitchColorsSchema(uncheckedThumbColor = red), setOf(Part.THUMB), setOf(State.OFF)),
                RedColor("uncheckedTrackColor", SwitchColorsSchema(uncheckedTrackColor = red), setOf(Part.TRACK), setOf(State.OFF)),
                RedColor("uncheckedBorderColor", SwitchColorsSchema(uncheckedBorderColor = red), setOf(Part.BORDER), setOf(State.OFF)),
                RedColor("uncheckedIconColor", SwitchColorsSchema(uncheckedIconColor = red), setOf(Part.ICON), setOf(State.OFF)),
                RedColor("disabledCheckedThumbColor", SwitchColorsSchema(disabledCheckedThumbColor = red), setOf(Part.THUMB), setOf(State.DISABLED_ON)),
                RedColor("disabledCheckedTrackColor", SwitchColorsSchema(disabledCheckedTrackColor = red), setOf(Part.TRACK), setOf(State.DISABLED_ON)),
                RedColor("disabledCheckedBorderColor", SwitchColorsSchema(disabledCheckedBorderColor = red), setOf(Part.BORDER), setOf(State.DISABLED_ON)),
                RedColor("disabledCheckedIconColor", SwitchColorsSchema(disabledCheckedIconColor = red), setOf(Part.ICON), setOf(State.DISABLED_ON)),
                RedColor("disabledUncheckedThumbColor", SwitchColorsSchema(disabledUncheckedThumbColor = red), setOf(Part.THUMB), setOf(State.DISABLED_OFF)),
                RedColor("disabledUncheckedTrackColor", SwitchColorsSchema(disabledUncheckedTrackColor = red), setOf(Part.TRACK), setOf(State.DISABLED_OFF)),
                RedColor("disabledUncheckedBorderColor", SwitchColorsSchema(disabledUncheckedBorderColor = red), setOf(Part.BORDER), setOf(State.DISABLED_OFF)),
                RedColor("disabledUncheckedIconColor", SwitchColorsSchema(disabledUncheckedIconColor = red), setOf(Part.ICON), setOf(State.DISABLED_OFF))
            )
        }

        forEachCase(State.entries) { state ->
            eachColorPaintsOnlyItsPart(listOf(state), reds, { colorsOf(state.checked) }, mapOf(Part.TRACK to setOf(Part.BORDER))) { _, colors ->
                switch(state.checked, state.enabled, colors, IconSchema("check", size = 16))
            }
        }
    }

    @Test
    fun theIconIsDrawnInTheMiddleOfTheThumbInBothStates() = tileScreenTest(ZOOM) {
        forEachCase(listOf(true to 10f, false to -10f)) { (checked, thumb) ->
            given { assertNull(looks(switch(checked)).boundsOf(redColor), "$checked") }

            val drawn = whenever { looks(switch(checked, thumbIcon = IconSchema("star", red, size = 16))) }

            then {
                val (left, top, right, bottom) = assertNotNull(drawn.boundsOf(redColor), "checked $checked")
                assertEquals(drawn.width / 2 + thumb * ZOOM, (left + right + 1) / 2f, ZOOM, "checked $checked")
                assertEquals(drawn.height / 2f, (top + bottom + 1) / 2f, ZOOM, "checked $checked")
            }
        }
    }

    @Test
    fun theUncheckedThumbGrowsToHoldAnIcon() = tileScreenTest(ZOOM) {
        val colors = given { SwitchColorsSchema(uncheckedThumbColor = red, uncheckedIconColor = red) }

        forEachCase(mapOf(null to 16f, IconSchema("check", size = 16) to 24f)) { (icon, expected) ->
            val drawn = whenever { looks(switch(colors = colors, thumbIcon = icon)) }

            then { assertEquals(expected, drawn.boundsOf(redColor)!!.let { it[2] - it[0] + 1 } / ZOOM, 0.5f) }
        }
    }

    @Test
    fun eachTapFlipsItAndFiresTheTriggers() = tileScreenTest {
        flipsAndTellsOnEachTap({ (it as SwitchTileSchema).checked }) { switch(events = it) }
    }

    @Test
    fun aDisabledSwitchIgnoresTaps() = tileScreenTest {
        case("a tap") { isDisabledForReal(switch(enabled = false)) }

        then { node().assertIsOff() }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsHasAPlainThumbAndTheDefaultColors() = tileScreenTest {
        val result = whenever { looks(switch(checked = true)).sameAs(looks(plainPayload("Switch", """"checked":true,"enabled":true"""))) }

        then { assertTrue(result) }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { switch(visibility = it) }
    }
}
