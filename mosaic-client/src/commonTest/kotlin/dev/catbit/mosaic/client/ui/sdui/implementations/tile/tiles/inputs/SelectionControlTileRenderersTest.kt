package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import kotlinx.coroutines.test.TestResult
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.clickablePixels
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.checkbox.CheckboxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.radio_button.RadioButtonTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.switch.SwitchTileRenderer
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.wrapStyle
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
class SelectionControlTileRenderersTest : PlatformUiTest() {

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

    private fun <T : TileSchema> pixelsOf(renderer: TileRenderer<T>, tiles: Array<out T>, verify: (List<PixelMap>) -> Unit) =
        runComposeUiTest {
            val show = renderTile(renderer, tiles.first())
            verify(tiles.map { show(it); clickablePixels() })
        }

    private fun pixelsOfEach(vararg tiles: CheckboxTileSchema, verify: (List<PixelMap>) -> Unit) = pixelsOf(CheckboxTileRenderer, tiles, verify)

    private fun pixelsOfEach(vararg tiles: SwitchTileSchema, verify: (List<PixelMap>) -> Unit) = pixelsOf(SwitchTileRenderer, tiles, verify)

    private fun pixelsOfEach(vararg tiles: RadioButtonTileSchema, verify: (List<PixelMap>) -> Unit) = pixelsOf(RadioButtonTileRenderer, tiles, verify)

    private fun PixelMap.boxCorner() = at(width / 2 - 6, height / 2 - 6)

    @Test
    fun aCheckedBoxColorFromColorsPaintsTheBox() = pixelsOfEach(
        checkbox(colors = CheckboxColorsSchema(checkedBoxColor = red))
    ) { captures ->
        val pixels = captures[0]
        assertEquals(redColor, pixels.boxCorner())
    }

    @Test
    fun aCheckboxColorLeftOutKeepsTheDefault() = pixelsOfEach(
        checkbox(colors = CheckboxColorsSchema(uncheckedBoxColor = red))
    ) { captures ->
        val pixels = captures[0]
        val primary = themeColor { primary }

        assertEquals(primary, pixels.boxCorner())
    }

    @Test
    fun theDisabledCheckedBoxColorAppliesWhenDisabled() = pixelsOfEach(
        checkbox(enabled = false, colors = CheckboxColorsSchema(disabledCheckedBoxColor = red))
    ) { captures ->
        val pixels = captures[0]
        assertEquals(redColor, pixels.boxCorner())
    }

    @Test
    fun aCheckboxWithoutColorsUsesThePrimaryColor() = pixelsOfEach(
        checkbox()
    ) { captures ->
        val capture0 = captures[0]
        assertEquals(themeColor { primary }, capture0.boxCorner())
    }

    @Test
    fun aTapOnAStyledCheckboxStillFiresItsTriggers() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val onCheckChanged = TriggerEventEventSchema("e", EventTriggers.onCheckChanged(), null, "target")

        renderTile(
            CheckboxTileRenderer,
            checkbox(checked = false, colors = CheckboxColorsSchema(checkedBoxColor = red), events = listOf(onCheckChanged)),
            onEvent = { received += it }
        )
        onNode(hasClickAction()).performClick()
        waitForIdle()

        val fired = received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().single { it.events.toList().isNotEmpty() }
        assertEquals(listOf<EventSchema>(onCheckChanged), fired.events.toList())
    }

    @Test
    fun aCheckboxUpdatesItsOwnStateBeforeItsEventsAreSent() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val onCheckChanged = TriggerEventEventSchema("e", EventTriggers.onCheckChanged(), null, "target")

        renderTile(CheckboxTileRenderer, checkbox(checked = false, events = listOf(onCheckChanged)), onEvent = { received += it })
        onNode(hasClickAction()).performClick()
        waitForIdle()

        assertStateUpdateComesBeforeEvents(received)
    }

    @Test
    fun aSwitchUpdatesItsOwnStateBeforeItsEventsAreSent() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val onCheckChanged = TriggerEventEventSchema("e", EventTriggers.onCheckChanged(), null, "target")

        renderTile(SwitchTileRenderer, switch(checked = false, events = listOf(onCheckChanged)), onEvent = { received += it })
        onNode(hasClickAction()).performClick()
        waitForIdle()

        assertStateUpdateComesBeforeEvents(received)
    }

    @Test
    fun aRadioButtonUpdatesItsGroupBeforeItsEventsAreSent() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val onSelect = TriggerEventEventSchema("e", EventTriggers.onSelect(), null, "target")

        renderTile(RadioButtonTileRenderer, radio(selected = false, events = listOf(onSelect)), onEvent = { received += it })
        onNode(hasClickAction()).performClick()
        waitForIdle()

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
    fun aCheckedTrackColorFromColorsPaintsTheTrack() = pixelsOfEach(
        switch(colors = SwitchColorsSchema(checkedTrackColor = red))
    ) { captures ->
        val pixels = captures[0]
        assertEquals(redColor, pixels.at(width = 6, pixels = pixels))
    }

    @Test
    fun aSwitchTrackColorLeftOutKeepsTheDefault() = pixelsOfEach(
        switch(colors = SwitchColorsSchema(uncheckedTrackColor = red))
    ) { captures ->
        val pixels = captures[0]
        assertEquals(themeColor { primary }, pixels.at(width = 6, pixels = pixels))
    }

    @Test
    fun aThumbIconIsDrawnInsideTheThumb(): TestResult {
        val colors = SwitchColorsSchema(checkedThumbColor = red, checkedIconColor = blue)

        return pixelsOfEach(
            switch(colors = colors),
            switch(colors = colors, thumbIcon = IconSchema(name = "check"))
        ) { captures ->
            val plain = captures[0]
            val withIcon = captures[1]
            assertTrue(plain.thumbCenter().all { it == redColor })
            assertTrue(withIcon.thumbCenter().any { it != redColor })
        }
    }

    @Test
    fun aSwitchWithoutAThumbIconHasAPlainThumb() = pixelsOfEach(
        switch(colors = SwitchColorsSchema(checkedThumbColor = red))
    ) { captures ->
        val pixels = captures[0]
        assertTrue(pixels.thumbCenter().all { it == redColor })
    }

    @Test
    fun aTapOnAStyledSwitchStillFiresItsTriggers() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val onCheck = TriggerEventEventSchema("e", EventTriggers.onCheck(), null, "target")

        renderTile(
            SwitchTileRenderer,
            switch(checked = false, colors = SwitchColorsSchema(checkedTrackColor = red), events = listOf(onCheck)),
            onEvent = { received += it }
        )
        onNode(hasClickAction()).performClick()
        waitForIdle()

        val fired = received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().single { it.events.toList().isNotEmpty() }
        assertEquals(listOf<EventSchema>(onCheck), fired.events.toList())
    }

    @Test
    fun aSelectedColorFromColorsPaintsTheRadioDot() = pixelsOfEach(
        radio(colors = RadioButtonColorsSchema(selectedColor = red))
    ) { captures ->
        val pixels = captures[0]
        assertEquals(redColor, pixels.at(pixels.width / 2, pixels.height / 2))
    }

    @Test
    fun aRadioColorLeftOutKeepsTheDefault() = pixelsOfEach(
        radio(colors = RadioButtonColorsSchema(unselectedColor = red))
    ) { captures ->
        val pixels = captures[0]
        assertEquals(themeColor { primary }, pixels.at(pixels.width / 2, pixels.height / 2))
    }

    @Test
    fun theDisabledSelectedColorAppliesWhenDisabled() = pixelsOfEach(
        radio(enabled = false, colors = RadioButtonColorsSchema(disabledSelectedColor = red))
    ) { captures ->
        val pixels = captures[0]
        assertEquals(redColor, pixels.at(pixels.width / 2, pixels.height / 2))
    }

    @Test
    fun anUnselectedRadioHasNoDot() = pixelsOfEach(
        radio(selected = false, colors = RadioButtonColorsSchema(selectedColor = red))
    ) { captures ->
        val pixels = captures[0]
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
