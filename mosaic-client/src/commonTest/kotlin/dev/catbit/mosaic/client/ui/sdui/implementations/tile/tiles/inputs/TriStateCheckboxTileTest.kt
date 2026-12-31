package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.PixelMap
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
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
        val states = given {
            mapOf(
                ToggleableStateSchema.ON to ToggleableState.On, ToggleableStateSchema.INDETERMINATE to ToggleableState.Indeterminate,
                ToggleableStateSchema.OFF to ToggleableState.Off
            )
        }

        val drawn = given { mutableMapOf<ToggleableStateSchema, PixelMap>() }

        forEachCase(states) { (state, announced) ->
            whenever { drawn[state] = looks(checkbox(state)) }

            then { node().assert(hasState(announced)) }
        }

        then {
            val on = drawn.getValue(ToggleableStateSchema.ON)
            val indeterminate = drawn.getValue(ToggleableStateSchema.INDETERMINATE)
            val filled = themeColor { primary }
            val mark = themeColor { onPrimary }
            assertEquals(listOf(filled, filled), listOf(on.fromCenter(-5f, -5f), indeterminate.fromCenter(-5f, -5f)))
            assertEquals(listOf(mark, mark, mark), listOf(-3f, 0f, 3f).map { indeterminate.fromCenter(it, 0f) }, "a dash")
            assertEquals(listOf(filled, mark), listOf(on.fromCenter(-4f, -2f), on.fromCenter(2f, 0f)), "a check")
            assertEquals(themeColor { background }, drawn.getValue(ToggleableStateSchema.OFF).fromCenter(0f, 0f))
        }
    }

    private fun hasState(state: ToggleableState) = SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, state)

    @Test
    fun eachColorPaintsOnlyItsPartInItsState() = tileScreenTest(ZOOM) {
        eachColorPaintsOnlyItsPart(CheckboxState.entries, checkboxReds, { checkboxColors() }, borderOverBox) { state, colors ->
            checkbox(state.toggle, state.enabled, colors)
        }
    }

    @Test
    fun aTapTurnsAnOffOrIndeterminateOneOn() = tileScreenTest {
        forEachCase(listOf(ToggleableStateSchema.OFF, ToggleableStateSchema.INDETERMINATE)) { state ->
            given { show(checkbox(state)) }

            val read = given { valuesReadBy("changed") }

            whenever {
                node().performTouchInput { click() }
                waitForIdle()
            }

            then {
                assertEquals<List<Pair<String, Any?>>>(listOf("check" to null, "changed" to "on"), harness.received, "$state")
                assertEquals<List<Any?>>(listOf("on"), read, "$state")
                node().assert(hasState(ToggleableState.On))
            }
        }
    }

    @Test
    fun aTapTurnsAnOnOneOff() = tileScreenTest {
        given { show(checkbox(ToggleableStateSchema.ON)) }

        val read = given { valuesReadBy("changed") }

        whenever {
            node().performTouchInput { click() }
            waitForIdle()
        }

        then {
            assertEquals<List<Pair<String, Any?>>>(listOf("uncheck" to null, "changed" to "off"), harness.received)
            assertEquals<List<Any?>>(listOf("off"), read)
            node().assert(hasState(ToggleableState.Off))
        }
    }

    @Test
    fun theServerCanSetAnyStateAndItIsReadByName() = tileScreenTest {
        given { show(checkbox()) }

        val read = given { valuesReadBy("ask") }

        forEachCase(mapOf("indeterminate" to ToggleableState.Indeterminate, "on" to ToggleableState.On, "off" to ToggleableState.Off)) { (name, state) ->
            whenever {
                update("state" to name)
                run(listener("ask", EventTriggers.onClick()))
            }

            then {
                node().assert(hasState(state))
                assertEquals<Any?>(name, read.last())
            }
        }

        then { assertEquals(listOf("ask", "ask", "ask"), harness.ran.filter { it != "update" }, "a change from the server fires nothing") }
    }

    @Test
    fun aDisabledCheckboxIgnoresTaps() = tileScreenTest {
        case("a tap") { isDisabledForReal(checkbox(ToggleableStateSchema.INDETERMINATE, enabled = false)) }

        then { node().assert(hasState(ToggleableState.Indeterminate)) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsEnabledWithTheDefaultColors() = tileScreenTest {
        val expected = given { looks(checkbox(ToggleableStateSchema.INDETERMINATE)) }

        val decoded = whenever { looks(plainPayload("TriStateCheckbox", """"state":"indeterminate"""")) }

        then {
            node().assertIsEnabled()
            assertTrue(expected.sameAs(decoded))
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { checkbox(visibility = it) }
    }
}
