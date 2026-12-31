package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.corner
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.flipsAndTellsOnEachTap
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.isDisabledForReal
import dev.catbit.mosaic.client.test.support.isNotInteractive
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.shadowOf
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.valuesReadBy
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update.UpdateData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.SurfaceTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

class SurfaceTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val everyEvent = listOf(
        listener("click", EventTriggers.onClick()), listener("long", EventTriggers.onLongPress()), listener("display", EventTriggers.onDisplay()),
        listener("check", EventTriggers.onCheck()), listener("uncheck", EventTriggers.onUncheck()), listener("changed", EventTriggers.onCheckChanged())
    )

    private fun surface(base: Base = Base(emptyList())) = SurfaceTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, visibility = base.visibility
    )

    /** The surface in each of its four modes. */
    private fun modes(events: List<EventSchema> = emptyList()) = surface(Base(emptyList(), events + listener("click", EventTriggers.onClick()))).let { clickable ->
        mapOf("plain" to surface(Base(emptyList(), events)), "clickable" to clickable, "selectable" to clickable.copy(selected = true), "toggleable" to clickable.copy(checked = false))
    }

    private suspend fun TileScreen.tapped(tile: TileSchema): List<Pair<String, Any?>> {
        show(tile)
        node().performTouchInput { click() }
        waitForIdle()
        return harness.received
    }

    @Test
    fun itFollowsTheBaseContractInEveryMode() = tileScreenTest {
        forEachCase(modes().values) { mode ->
            followsTheBaseContract { mode.copy(visibility = it, color = red) }
        }
    }

    @Test
    fun itStacksItsChildrenLikeABox() = tileScreenTest {
        val corner = given { block("i1", 20, 20, style = fixedStyle(20, 20).copy(align = AlignmentSchema.TwoDimensional.BottomEnd)) }
        val match = given { block("i2", 0, 0, style = sized().copy(matchParentSize = true)) }

        whenever { show(surface(Base(listOf(square("i0", 20), corner, match)))) }

        then {
            assertEquals("0,0", starts(1).single())
            assertEquals("0,0 100x100", place("i2"))
            assertEquals("80,80", starts(2).last())
        }
    }

    @Test
    fun everyModeIsDrawnTheSame() = tileScreenTest {
        forEachCase(modes()) { (name, mode) ->
            suspend fun TileScreen.drawn(tile: SurfaceTileSchema) = looks(tile)

            given {
                with(drawn(mode.copy(tiles = persistentListOf(text("text", "x"))))) {
                    assertEquals(themeColor { surface }, at(50, 50), "$name: the default color")
                    assertEquals(themeColor { surface }, at(0, 0), "$name: a rectangle by default")
                }
                assertEquals(themeColor { onSurface }, textLayout("text").layoutInput.style.color, "$name: the default content color")
                with(drawn(mode.copy(color = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY), shape = ShapeSchema.Circle, border = BorderStrokeSchema(red, 3), tiles = persistentListOf(text("text", "x"))))) {
                    assertEquals(themeColor { primary }, at(50, 50), name)
                    assertEquals(themeColor { background }, at(5, 5), "$name: outside of the circle")
                    assertEquals(listOf(redColor, themeColor { primary }), listOf(1, 5).map { at(50, it) }, "$name: the border")
                }
                assertEquals(themeColor { onPrimary }, textLayout("text").layoutInput.style.color, "$name: the color that contrasts")
            }

            whenever { drawn(mode.copy(contentColor = blue, tiles = persistentListOf(text("text", "x")))) }

            then {
                assertEquals(blueColor, textLayout("text").layoutInput.style.color, name)
                assertNotEquals(themeColor { surface }, drawn(mode.copy(tonalElevation = ElevationSchema.Dp(12))).at(50, 50), "$name: tinted")
                assertEquals(0, shadowOf(mode), "$name: flat by default")
                assertTrue(shadowOf(mode.copy(shadowElevation = ElevationSchema.Dp(12))) > 0, "$name: raised")
            }
        }
    }

    @Test
    fun aPlainSurfaceFiresNothing() = tileScreenTest {
        val events = given { everyEvent.filter { it.id != "click" } }

        given { assertEquals(emptyList(), tapped(surface(Base(emptyList(), events)))) }

        whenever {
            node().performTouchInput { longClick() }
            waitForIdle()
        }

        then {
            assertEquals(emptyList(), harness.ran)
            node().assert(isNotInteractive)
        }
    }

    @Test
    fun aClickableOrSelectableSurfaceFiresOnlyOnClick() = tileScreenTest {
        val clickable = given { surface(Base(emptyList(), everyEvent)) }

        forEachCase(mapOf("clickable" to clickable, "selectable" to clickable.copy(selected = false))) { (_, tile) ->
            val fired = whenever { tapped(tile) }

            then { assertEquals<List<Pair<String, Any?>>>(listOf("click" to null), fired) }
        }

        case("the server selects it") {
            given { node().assertIsNotSelected() }

            whenever { update("selected" to true) }

            then { node().assertIsSelected() }
        }

        case("without events") {
            val fired = whenever { tapped(surface().copy(selected = true)) }

            then { assertEquals(emptyList(), fired) }
        }
    }

    @Test
    fun aToggleableSurfaceFlipsItselfEvenIfItIsAlsoSelectable() = tileScreenTest {
        forEachCase(listOf(null, true)) { selected ->
            flipsAndTellsOnEachTap({ (it as SurfaceTileSchema).checked == true }) { surface(Base(emptyList(), it)).copy(checked = false, selected = selected) }
        }
    }

    @Test
    fun oneThatIsNotToggleableExposesNoValue() = tileScreenTest {
        given { show(surface(Base(emptyList())).copy(selected = true)) }

        val read = given { valuesReadBy("read") }

        whenever { run(listener("read", EventTriggers.onClick())) }

        then { assertEquals(listOf<Any?>(null), read) }
    }

    @Test
    fun anEventOfTheTapDecidesWhetherItIsChecked() = tileScreenTest {
        forEachCase(mapOf(false to EventTriggers.onCheck(), true to EventTriggers.onUncheck())) { (checked, trigger) ->
            val back = given { UpdateTilesEventSchema("back", trigger, null, persistentListOf(Update(TILE, UpdateData.Inline(mapOf("checked" to checked))))) }

            val told = whenever { tapped(surface(Base(emptyList(), listOf(back, listener("changed", EventTriggers.onCheckChanged())))).copy(checked = checked)) }

            then {
                assertEquals(listOf("changed"), told.map { it.first })
                assertEquals(checked, (harness.screen.find(TILE) as SurfaceTileSchema).checked)
            }
        }
    }

    @Test
    fun aDisabledSurfaceIsAnnouncedAsSuchAndFiresNothing() = tileScreenTest {
        forEachCase((modes(everyEvent) - "plain").values) { listeners ->
            isDisabledForReal(listeners.copy(enabled = false))
        }

        then { node().assertIsOff() }
    }
}
