package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.foundation.background
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.checkListeners
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.isDisabledForReal
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.valuesReadBy
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TriStateCheckboxTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TriStateCheckboxTileTest : PlatformUiTest() {

    private fun checkbox(
        state: ToggleableStateSchema = ToggleableStateSchema.OFF,
        enabled: Boolean? = null,
        colors: CheckboxColorsSchema? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = checkListeners
    ) = TriStateCheckboxTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        state = state,
        enabled = enabled,
        colors = colors
    )

    @Test
    fun eachStateHasItsOwnMark() = tileScreenTest(ZOOM) {
        val on = looks(checkbox(ToggleableStateSchema.ON))
        node().assert(hasState(ToggleableState.On))
        val indeterminate = looks(checkbox(ToggleableStateSchema.INDETERMINATE))
        node().assert(hasState(ToggleableState.Indeterminate))
        val off = looks(checkbox(ToggleableStateSchema.OFF))
        node().assert(hasState(ToggleableState.Off))

        val filled = themeColor { primary }
        val mark = themeColor { onPrimary }
        assertEquals(listOf(filled, filled), listOf(on.fromCenter(-5f, -5f), indeterminate.fromCenter(-5f, -5f)))
        assertEquals(listOf(mark, mark, mark), listOf(-3f, 0f, 3f).map { indeterminate.fromCenter(it, 0f) }, "a dash")
        assertEquals(listOf(filled, mark), listOf(on.fromCenter(-4f, -2f), on.fromCenter(2f, 0f)), "a check")
        assertEquals(themeColor { background }, off.fromCenter(0f, 0f))
    }

    private fun hasState(state: ToggleableState) = SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, state)

    @Test
    fun eachColorPaintsOnlyItsPartInItsState() = tileScreenTest(ZOOM) {
        eachColorPaintsOnlyItsPart(CheckboxState.entries, checkboxReds, { checkboxColors() }, borderOverBox) { state, colors ->
            checkbox(state.toggle, state.enabled, colors)
        }
    }

    @Test
    fun aTapTurnsAnOffOrIndeterminateOneOnAndAnOnOneOff() = tileScreenTest {
        mapOf(
            ToggleableStateSchema.OFF to "on", ToggleableStateSchema.INDETERMINATE to "on", ToggleableStateSchema.ON to "off"
        ).forEach { (state, after) ->
            show(checkbox(state))
            val read = valuesReadBy("changed")
            node().performTouchInput { click() }
            waitForIdle()

            val direction = if (after == "on") "check" else "uncheck"
            assertEquals<List<Pair<String, Any?>>>(listOf(direction to null, "changed" to after), harness.received, "$state")
            assertEquals<List<Any?>>(listOf(after), read, "$state")
            node().assert(hasState(if (after == "on") ToggleableState.On else ToggleableState.Off))
        }
    }

    @Test
    fun theServerCanSetAnyStateAndItIsReadByName() = tileScreenTest {
        show(checkbox())
        val read = valuesReadBy("ask")

        listOf("indeterminate" to ToggleableState.Indeterminate, "on" to ToggleableState.On, "off" to ToggleableState.Off).forEach { (name, state) ->
            update("state" to name)
            node().assert(hasState(state))
            run(listener("ask", EventTriggers.onClick()))
        }

        assertEquals<List<Any?>>(listOf("indeterminate", "on", "off"), read)
        assertEquals(listOf("ask", "ask", "ask"), harness.ran.filter { it != "update" }, "a change from the server fires nothing")
    }

    @Test
    fun aDisabledCheckboxIgnoresTaps() = tileScreenTest {
        isDisabledForReal(checkbox(ToggleableStateSchema.INDETERMINATE, enabled = false))
        node().assert(hasState(ToggleableState.Indeterminate))
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsEnabledWithTheDefaultColors() = tileScreenTest {
        val decoded = looks(plainPayload("TriStateCheckbox", """"state":"indeterminate""""))

        node().assertIsEnabled()
        assertTrue(looks(checkbox(ToggleableStateSchema.INDETERMINATE)).sameAs(decoded))
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { checkbox(visibility = it) } }
}
