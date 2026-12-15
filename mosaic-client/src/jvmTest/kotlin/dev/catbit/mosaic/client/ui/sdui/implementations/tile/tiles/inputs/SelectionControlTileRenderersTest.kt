package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.blueColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.clickablePixels
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.checkbox.CheckboxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.radio_button.RadioButtonTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.switch.SwitchTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.redColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.themeColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadioButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SwitchColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RadioButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.SwitchTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SelectionControlTileRenderersTest {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    private fun checkbox(
        checked: Boolean = true,
        enabled: Boolean = true,
        colors: CheckboxColorsSchema? = null,
        events: List<EventSchema>? = null
    ) = CheckboxTileSchema(
        id = "checkbox",
        events = events?.let { persistentListOf(*it.toTypedArray()) },
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        checked = checked,
        enabled = enabled,
        colors = colors
    )

    private fun switch(
        checked: Boolean = true,
        enabled: Boolean = true,
        colors: SwitchColorsSchema? = null,
        thumbIcon: IconSchema? = null,
        events: List<EventSchema>? = null
    ) = SwitchTileSchema(
        id = "switch",
        events = events?.let { persistentListOf(*it.toTypedArray()) },
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        checked = checked,
        enabled = enabled,
        colors = colors,
        thumbIcon = thumbIcon
    )

    private fun radio(
        selected: Boolean = true,
        enabled: Boolean = true,
        colors: RadioButtonColorsSchema? = null,
        events: List<EventSchema>? = null
    ) = RadioButtonTileSchema(
        id = "radio",
        events = events?.let { persistentListOf(*it.toTypedArray()) },
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        selected = selected,
        enabled = enabled,
        groupId = "group",
        colors = colors
    )

    private fun pixelsOf(tile: CheckboxTileSchema): PixelMap {
        lateinit var pixels: PixelMap
        runComposeUiTest {
            renderTile(CheckboxTileRenderer, tile)
            pixels = clickablePixels()
        }
        return pixels
    }

    private fun pixelsOf(tile: SwitchTileSchema): PixelMap {
        lateinit var pixels: PixelMap
        runComposeUiTest {
            renderTile(SwitchTileRenderer, tile)
            pixels = clickablePixels()
        }
        return pixels
    }

    private fun pixelsOf(tile: RadioButtonTileSchema): PixelMap {
        lateinit var pixels: PixelMap
        runComposeUiTest {
            renderTile(RadioButtonTileRenderer, tile)
            pixels = clickablePixels()
        }
        return pixels
    }

    private fun PixelMap.boxCorner() = at(width / 2 - 6, height / 2 - 6)

    @Test
    fun aCheckedBoxColorFromColorsPaintsTheBox() {
        val pixels = pixelsOf(checkbox(colors = CheckboxColorsSchema(checkedBoxColor = red)))

        assertEquals(redColor, pixels.boxCorner())
    }

    @Test
    fun aCheckboxColorLeftOutKeepsTheDefault() {
        val primary = themeColor { primary }
        val pixels = pixelsOf(checkbox(colors = CheckboxColorsSchema(uncheckedBoxColor = red)))

        assertEquals(primary, pixels.boxCorner())
    }

    @Test
    fun theDisabledCheckedBoxColorAppliesWhenDisabled() {
        val pixels = pixelsOf(checkbox(enabled = false, colors = CheckboxColorsSchema(disabledCheckedBoxColor = red)))

        assertEquals(redColor, pixels.boxCorner())
    }

    @Test
    fun aCheckboxWithoutColorsUsesThePrimaryColor() {
        assertEquals(themeColor { primary }, pixelsOf(checkbox()).boxCorner())
    }

    @Test
    fun aTapOnAStyledCheckboxStillFiresItsTriggers() {
        val received = mutableListOf<UIEvent>()
        val onCheckChanged = TriggerEventEventSchema("e", EventTriggers.onCheckChanged(), null, "target")

        runComposeUiTest {
            renderTile(
                CheckboxTileRenderer,
                checkbox(checked = false, colors = CheckboxColorsSchema(checkedBoxColor = red), events = listOf(onCheckChanged)),
                onEvent = { received += it }
            )
            onNode(hasClickAction()).performClick()
        }

        val fired = received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().single { it.events.toList().isNotEmpty() }
        assertEquals(listOf<EventSchema>(onCheckChanged), fired.events.toList())
    }

    @Test
    fun aCheckboxUpdatesItsOwnStateBeforeItsEventsAreSent() {
        val received = mutableListOf<UIEvent>()
        val onCheckChanged = TriggerEventEventSchema("e", EventTriggers.onCheckChanged(), null, "target")

        runComposeUiTest {
            renderTile(CheckboxTileRenderer, checkbox(checked = false, events = listOf(onCheckChanged)), onEvent = { received += it })
            onNode(hasClickAction()).performClick()
        }

        assertStateUpdateComesBeforeEvents(received)
    }

    @Test
    fun aSwitchUpdatesItsOwnStateBeforeItsEventsAreSent() {
        val received = mutableListOf<UIEvent>()
        val onCheckChanged = TriggerEventEventSchema("e", EventTriggers.onCheckChanged(), null, "target")

        runComposeUiTest {
            renderTile(SwitchTileRenderer, switch(checked = false, events = listOf(onCheckChanged)), onEvent = { received += it })
            onNode(hasClickAction()).performClick()
        }

        assertStateUpdateComesBeforeEvents(received)
    }

    @Test
    fun aRadioButtonUpdatesItsGroupBeforeItsEventsAreSent() {
        val received = mutableListOf<UIEvent>()
        val onSelect = TriggerEventEventSchema("e", EventTriggers.onSelect(), null, "target")

        runComposeUiTest {
            renderTile(RadioButtonTileRenderer, radio(selected = false, events = listOf(onSelect)), onEvent = { received += it })
            onNode(hasClickAction()).performClick()
        }

        val groupUpdate = received.indexOfFirst { it is UIEvent.TileGroupEventHolderUIEvent }
        val events = received.indexOfFirst { it is UIEvent.EventSchemaHolderUIEvent }
        assertTrue(groupUpdate >= 0 && events >= 0, "both the group update and the events must be emitted: $received")
        assertTrue(groupUpdate < events, "the group must be updated before the events run: $received")
    }

    private fun assertStateUpdateComesBeforeEvents(received: List<UIEvent>) {
        val stateUpdate = received.indexOfFirst { it is UIEvent.TileEventHolderUIEvent }
        val events = received.indexOfFirst { it is UIEvent.EventSchemaHolderUIEvent }
        assertTrue(stateUpdate >= 0 && events >= 0, "both the state update and the events must be emitted: $received")
        assertTrue(stateUpdate < events, "the holder must be updated before the events run: $received")
    }

    @Test
    fun aCheckedTrackColorFromColorsPaintsTheTrack() {
        val pixels = pixelsOf(switch(colors = SwitchColorsSchema(checkedTrackColor = red)))

        assertEquals(redColor, pixels.at(width = 6, pixels = pixels))
    }

    @Test
    fun aSwitchTrackColorLeftOutKeepsTheDefault() {
        val pixels = pixelsOf(switch(colors = SwitchColorsSchema(uncheckedTrackColor = red)))

        assertEquals(themeColor { primary }, pixels.at(width = 6, pixels = pixels))
    }

    @Test
    fun aThumbIconIsDrawnInsideTheThumb() {
        val colors = SwitchColorsSchema(checkedThumbColor = red, checkedIconColor = blue)
        val plain = pixelsOf(switch(colors = colors))
        val withIcon = pixelsOf(switch(colors = colors, thumbIcon = IconSchema(name = "check")))

        assertTrue(plain.thumbCenter().all { it == redColor })
        assertTrue(withIcon.thumbCenter().any { it != redColor })
    }

    @Test
    fun aSwitchWithoutAThumbIconHasAPlainThumb() {
        val pixels = pixelsOf(switch(colors = SwitchColorsSchema(checkedThumbColor = red)))

        assertTrue(pixels.thumbCenter().all { it == redColor })
    }

    @Test
    fun aTapOnAStyledSwitchStillFiresItsTriggers() {
        val received = mutableListOf<UIEvent>()
        val onCheck = TriggerEventEventSchema("e", EventTriggers.onCheck(), null, "target")

        runComposeUiTest {
            renderTile(
                SwitchTileRenderer,
                switch(checked = false, colors = SwitchColorsSchema(checkedTrackColor = red), events = listOf(onCheck)),
                onEvent = { received += it }
            )
            onNode(hasClickAction()).performClick()
        }

        val fired = received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().single { it.events.toList().isNotEmpty() }
        assertEquals(listOf<EventSchema>(onCheck), fired.events.toList())
    }

    @Test
    fun aSelectedColorFromColorsPaintsTheRadioDot() {
        val pixels = pixelsOf(radio(colors = RadioButtonColorsSchema(selectedColor = red)))

        assertEquals(redColor, pixels.at(pixels.width / 2, pixels.height / 2))
    }

    @Test
    fun aRadioColorLeftOutKeepsTheDefault() {
        val pixels = pixelsOf(radio(colors = RadioButtonColorsSchema(unselectedColor = red)))

        assertEquals(themeColor { primary }, pixels.at(pixels.width / 2, pixels.height / 2))
    }

    @Test
    fun theDisabledSelectedColorAppliesWhenDisabled() {
        val pixels = pixelsOf(radio(enabled = false, colors = RadioButtonColorsSchema(disabledSelectedColor = red)))

        assertEquals(redColor, pixels.at(pixels.width / 2, pixels.height / 2))
    }

    @Test
    fun anUnselectedRadioHasNoDot() {
        val pixels = pixelsOf(radio(selected = false, colors = RadioButtonColorsSchema(selectedColor = red)))

        assertNotEquals(redColor, pixels.at(pixels.width / 2, pixels.height / 2))
        assertEquals(Color.White, pixels.at(pixels.width / 2, pixels.height / 2))
    }

    private fun PixelMap.at(width: Int, pixels: PixelMap): Color = pixels.at(width, pixels.height / 2)

    private fun PixelMap.thumbCenter(): List<Color> {
        val centerX = width - 16
        val centerY = height / 2
        return (-5..5).flatMap { dx -> (-5..5).map { dy -> at(centerX + dx, centerY + dy) } }
    }
}
