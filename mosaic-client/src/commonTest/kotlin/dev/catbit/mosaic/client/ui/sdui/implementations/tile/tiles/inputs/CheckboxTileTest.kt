package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.foundation.background
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.checkListeners
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.flipsAndTellsOnEachTap
import dev.catbit.mosaic.client.test.support.isDisabledForReal
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class CheckboxTileTest : PlatformUiTest() {

    private fun checkbox(
        checked: Boolean = false,
        enabled: Boolean = true,
        colors: CheckboxColorsSchema? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = checkListeners
    ) = CheckboxTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        checked = checked,
        enabled = enabled,
        colors = colors
    )

    @Test
    fun itIsFilledAndMarkedOnlyWhileChecked() = tileScreenTest(ZOOM) {
        show(checkbox(checked = true))
        assertEquals(
            mapOf(CheckboxPart.BOX to themeColor { primary }, CheckboxPart.BORDER to themeColor { primary }, CheckboxPart.MARK to themeColor { onPrimary }),
            checkboxColors()
        )

        show(checkbox())
        assertEquals(
            mapOf(CheckboxPart.BOX to themeColor { background }, CheckboxPart.BORDER to themeColor { onSurfaceVariant }, CheckboxPart.MARK to themeColor { background }),
            checkboxColors()
        )
    }

    @Test
    fun eachColorPaintsOnlyItsPartInItsState() = tileScreenTest(ZOOM) {
        val states = CheckboxState.entries.filter { it.toggle != ToggleableStateSchema.INDETERMINATE }
        eachColorPaintsOnlyItsPart(states, checkboxReds, { checkboxColors() }, borderOverBox) { state, colors ->
            checkbox(state.toggle == ToggleableStateSchema.ON, state.enabled, colors)
        }
    }

    @Test
    fun eachTapFlipsItAndFiresTheTriggers() = tileScreenTest {
        flipsAndTellsOnEachTap({ (it as CheckboxTileSchema).checked }) { checkbox(events = it) }
    }

    @Test
    fun aDisabledCheckboxIgnoresTaps() = tileScreenTest {
        isDisabledForReal(checkbox(enabled = false))
        node().assertIsOff()
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsHasTheDefaultColors() = tileScreenTest {
        assertTrue(looks(checkbox(checked = true)).sameAs(looks(plainPayload("Checkbox", """"checked":true,"enabled":true"""))))
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { checkbox(visibility = it) } }
}
