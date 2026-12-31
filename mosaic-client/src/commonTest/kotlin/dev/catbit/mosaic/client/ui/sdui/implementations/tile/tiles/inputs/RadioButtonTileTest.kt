package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadioButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RadioButtonTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class RadioButtonTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")

    private enum class Part { RING, DOT }

    private enum class State(val enabled: Boolean, val selected: Boolean) {
        ON(true, true), OFF(true, false), DISABLED_ON(false, true), DISABLED_OFF(false, false)
    }

    private fun radio(
        id: String = TILE,
        selected: Boolean = false,
        groupId: String = "plan",
        enabled: Boolean = true,
        colors: RadioButtonColorsSchema? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = RadioButtonTileSchema(
        id = id,
        events = persistentListOf(listener("select $id", EventTriggers.onSelect()), listener("click $id", EventTriggers.onClick())),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        selected = selected,
        enabled = enabled,
        groupId = groupId,
        colors = colors
    )

    private fun TileScreen.colorsShown(): Map<Part, Color> = pixels().let { mapOf(Part.RING to it.fromCenter(-9f, 0f), Part.DOT to it.fromCenter(0f, 0f)) }

    @Test
    fun itHasADotOnlyWhileSelected() = tileScreenTest(ZOOM) {
        given {
            show(radio(selected = true))
            assertEquals(mapOf(Part.RING to themeColor { primary }, Part.DOT to themeColor { primary }), colorsShown())
        }

        whenever { show(radio()) }

        then { assertEquals(mapOf(Part.RING to themeColor { onSurfaceVariant }, Part.DOT to themeColor { background }), colorsShown()) }
    }

    @Test
    fun eachColorPaintsOnlyItsState() = tileScreenTest(ZOOM) {
        val both = given { setOf(Part.RING, Part.DOT) }

        val ring = given { setOf(Part.RING) }

        val reds = given {
            listOf(
                RedColor("selectedColor", RadioButtonColorsSchema(selectedColor = red), both, setOf(State.ON)),
                RedColor("unselectedColor", RadioButtonColorsSchema(unselectedColor = red), ring, setOf(State.OFF)),
                RedColor("disabledSelectedColor", RadioButtonColorsSchema(disabledSelectedColor = red), both, setOf(State.DISABLED_ON)),
                RedColor("disabledUnselectedColor", RadioButtonColorsSchema(disabledUnselectedColor = red), ring, setOf(State.DISABLED_OFF))
            )
        }

        eachColorPaintsOnlyItsPart(State.entries, reds, { colorsShown() }) { state, colors ->
            radio(selected = state.selected, enabled = state.enabled, colors = colors)
        }
    }

    @Test
    fun selectingOneClearsTheOthersOfItsGroupWhereverTheyAre() = tileScreenTest {
        given {
            show(column("all", radio("a", selected = true), column("nested", radio("b"), radio("other", selected = true, groupId = "color")), radio("c")))
        }

        val read = given { mutableListOf<Any?>() }

        given {
            harness.scripts["select b"] = { listOf("a", "b", "c", "other").forEach { read += tilesValueProducer.getValueWithKey(it, "value")?.get("value") } }
            node("b").performTouchInput { click() }
            waitForIdle()
            node("a").assertIsNotSelected()
            node("b").assertIsSelected()
            node("c").assertIsNotSelected()
            node("other").assertIsSelected()
            assertEquals<List<Pair<String, Any?>>>(listOf("select b" to null), harness.received, "only the one that becomes selected tells it")
            assertEquals<List<Any?>>(listOf(false, true, false, true), read, "its event already reads the new selection")
        }

        whenever {
            node("c").performTouchInput { click() }
            waitForIdle()
        }

        then {
            node("b").assertIsNotSelected()
            assertEquals(listOf("select b", "select c"), harness.ran)
        }
    }

    @Test
    fun aTapOnTheSelectedOneKeepsItAndFiresNothing() = tileScreenTest {
        given { show(radio(selected = true)) }

        whenever {
            node().performTouchInput { click() }
            waitForIdle()
        }

        then {
            node().assertIsSelected()
            assertEquals(emptyList(), harness.ran)
        }
    }

    @Test
    fun aDisabledRadioIgnoresTaps() = tileScreenTest {
        given { show(column("all", radio("a", selected = true), radio(enabled = false))) }

        whenever {
            node().assertIsNotEnabled().performTouchInput { click() }
            waitForIdle()
        }

        then {
            node().assertIsNotSelected()
            node("a").assertIsSelected()
            assertEquals(emptyList(), harness.ran)
        }
    }

    @Test
    fun aChangeFromTheServerTouchesOnlyItsOwnTile() = tileScreenTest {
        given { show(column("all", radio("a", selected = true), radio("b"))) }

        whenever { update("selected" to true, id = "b") }

        then {
            node("b").assertIsSelected()
            node("a").assertIsSelected()
            assertEquals(emptyList(), harness.ran - "update")
        }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsHasTheDefaultColors() = tileScreenTest {
        val result = whenever {
            looks(radio(selected = true)).sameAs(looks(plainPayload("RadioButton", """"selected":true,"enabled":true,"groupId":"plan"""")))
        }

        then { assertTrue(result) }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { radio(visibility = it) }
    }
}
