package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.checkListeners
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonGroupTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonGroupTileSchema.ButtonGroupItem
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ButtonGroupTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val cut = ButtonGroupItem(id = "cut", label = "Cut out")
    private val copy = ButtonGroupItem(id = "copy", label = "Copy all")

    private val listeners = checkListeners + listOf(
        listener("cut", EventTriggers.onButtonGroupItemClick("cut")), listener("copy", EventTriggers.onButtonGroupItemClick("copy"))
    )

    private fun group(
        vararg items: ButtonGroupItem = arrayOf(cut, copy),
        expandedRatio: Float? = null,
        arrangement: ArrangementSchema.Horizontal? = null,
        verticalAlignment: AlignmentSchema.Vertical? = null,
        style: StyleSchema = fixedStyle(300, 100),
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = listeners
    ) = ButtonGroupTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = style,
        searchableTerms = null,
        visibility = visibility,
        items = items.toList().toPersistentList(),
        expandedRatio = expandedRatio,
        arrangement = arrangement,
        verticalAlignment = verticalAlignment
    )

    private fun TileScreen.item(label: String) = onNode(hasText(label) and hasClickAction())

    private fun TileScreen.place(label: String): Rect = item(label).fetchSemanticsNode().boundsInRoot

    private fun TileScreen.tap(label: String) {
        item(label).performTouchInput { click() }
        waitForIdle()
    }

    @Test
    fun aClickableItemFiresOnlyItsOwnClick() = tileScreenTest {
        given { show(group()) }

        whenever { tap("Copy all") }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("copy" to null), harness.received) }
    }

    @Test
    fun aToggleableItemFlipsAloneAndTellsItsId() = tileScreenTest {
        given {
            show(group(cut.copy(checked = false), copy.copy(checked = false)))
            tap("Cut out")
            item("Cut out").assertIsOn()
            item("Copy all").assertIsOff()
            assertEquals<List<Pair<String, Any?>>>(listOf("cut" to null, "check" to "cut", "changed" to "cut"), harness.received)
            assertEquals(listOf<Boolean?>(true, false), (harness.screen.find(TILE) as ButtonGroupTileSchema).items.map { it.checked })
        }

        whenever { tap("Cut out") }

        then {
            item("Cut out").assertIsOff()
            assertEquals<List<Pair<String, Any?>>>(listOf("cut" to null, "uncheck" to "cut", "changed" to "cut"), harness.received.drop(3))
        }
    }

    @Test
    fun itsStateIsAlreadyTheNewOneWhenItsEventsRun() = tileScreenTest {
        given { show(group(cut.copy(checked = false))) }

        val seen = given { mutableListOf<Boolean?>() }

        given {
            listOf("cut", "check", "changed").forEach { id ->
                harness.scripts[id] = { seen += (harness.screen.find(TILE) as ButtonGroupTileSchema).items.single().checked }
            }
        }

        whenever { tap("Cut out") }

        then { assertEquals(listOf<Boolean?>(true, true, true), seen) }
    }

    @Test
    fun aDisabledItemFiresNothing() = tileScreenTest {
        given { show(group(cut.copy(enabled = false), copy.copy(enabled = false, checked = false))) }

        forEachCase(listOf("Cut out", "Copy all")) { label ->
            given { item(label).assertIsNotEnabled() }

            whenever { tap(label) }

            then { assertEquals(emptyList(), harness.ran) }
        }
    }

    @Test
    fun theIconComesBeforeTheLabel() = tileScreenTest {
        forEachCase(listOf(null, false)) { checked ->
            given { show(group(cut.copy(checked = checked, icon = IconSchema("star", red, 20)))) }

            val atTwenty = given { place("Cut out").width }

            forEachCase(listOf(null to 20, 32 to 32)) { (size, drawnAt) ->
                val drawn = whenever { looks(group(cut.copy(checked = checked, icon = IconSchema("star", red, size)))) }

                then {
                    assertEquals(atTwenty + drawnAt - 20, place("Cut out").width, 1f)
                    val label = onNodeWithText("Cut out", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
                    assertTrue(assertNotNull(drawn.boundsOf(redColor))[2] < label.left - node().fetchSemanticsNode().boundsInRoot.left)
                }
            }
        }
    }

    @Test
    fun weightsShareTheWidth() = tileScreenTest {
        val spacing = whenever {
            show(group(cut.copy(weight = 1f), copy.copy(weight = 3f)))
            place("Copy all").left - place("Cut out").right
        }

        then {
            assertEquals(300f, place("Cut out").width + spacing + place("Copy all").width, 1f)
            assertEquals(place("Cut out").width * 3, place("Copy all").width, 3f)
        }
    }

    @Test
    fun withoutWeightsTheItemsFitTheirContent() = tileScreenTest {
        whenever { show(group()) }

        then { assertTrue(place("Copy all").right < 250f, "${place("Copy all")}") }
    }

    @Test
    fun thePressedItemGrowsByTheExpandedRatio() = tileScreenTest {
        suspend fun TileScreen.growth(ratio: Float?): Float {
            show(group(expandedRatio = ratio))
            val before = place("Cut out").width
            item("Cut out").performTouchInput { down(center) }
            mainClock.advanceTimeBy(1000)
            waitForIdle()
            return (place("Cut out").width / before - 1).also { item("Cut out").performTouchInput { up() } }
        }

        val (none, default, more) = whenever { listOf(0f, null, 0.4f).map { growth(it) } }

        then {
            assertEquals(0f, none, 0.01f)
            assertEquals(0.15f, default, 0.03f)
            assertTrue(more > 0.2f, "it grows by more, up to what its neighbour can give: $more")
        }
    }

    @Test
    fun theItemsAreTogetherAtTheStartByDefault() = tileScreenTest {
        whenever { show(group()) }

        then {
            assertEquals(0f, place("Cut out").left, 1f)
            assertTrue(place("Copy all").left - place("Cut out").right < 20)
        }
    }

    @Test
    fun aSpaceBetweenTheItemsIsRespected() = tileScreenTest {
        whenever { show(group(arrangement = ArrangementSchema.Horizontal.SpacedBy(space = 40, alignment = AlignmentSchema.Horizontal.Start))) }

        then {
            assertEquals(0f, place("Cut out").left, 1f)
            assertEquals(40f, place("Copy all").left - place("Cut out").right, 1f)
        }
    }

    @Test
    fun theItemsCanTakeTheWholeWidth() = tileScreenTest {
        whenever { show(group(arrangement = ArrangementSchema.HorizontalOrVertical.SpaceBetween)) }

        then { assertEquals(300f, place("Copy all").right, 1f) }
    }

    @Test
    fun theAlignmentPlacesAnItemShorterThanTheOthers() = tileScreenTest {
        val tall = given { copy.copy(icon = IconSchema("star", size = 70)) }

        suspend fun TileScreen.top(alignment: AlignmentSchema.Vertical?): Float {
            show(group(cut, tall, verticalAlignment = alignment, style = wrapStyle))
            return place("Cut out").top - place("Copy all").top
        }

        val room = whenever { top(AlignmentSchema.Vertical.Bottom) }

        then {
            assertTrue(room > 10, "$room")
            assertEquals(room / 2, top(AlignmentSchema.Vertical.Center), 3f)
            assertEquals(top(AlignmentSchema.Vertical.Top), top(null))
            assertTrue(top(null) < 5)
        }
    }

    @Test
    fun theItemsThatDoNotFitWorkFromTheOverflowMenu() = tileScreenTest {
        given {
            show(group(cut, copy.copy(checked = false), style = fixedStyle(170, 60)))
            assertEquals(0f, place("Copy all").width)
        }

        whenever {
            onNode(hasClickAction() and !hasText("Cut out") and !hasText("Copy all")).performTouchInput { click() }
            waitForIdle()
            onAllNodes(hasText("Copy all") and hasClickAction()).filterToOne(SemanticsMatcher("is in the menu") { it.boundsInRoot.width > 0 }).performTouchInput { click() }
            waitForIdle()
        }

        then {
            assertEquals(listOf("copy", "check", "changed"), harness.ran)
            assertEquals(true, (harness.screen.find(TILE) as ButtonGroupTileSchema).items[1].checked)
        }
    }

    @Test
    fun updateTilesReplacesTheState() = tileScreenTest {
        given { show(group(cut.copy(checked = false))) }

        whenever { update("items" to listOf(mapOf("id" to "cut", "label" to "Cut now", "checked" to true))) }

        then {
            item("Cut now").assertIsOn()
            assertEquals(emptyList(), harness.ran - "update")
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { group(visibility = it) }
    }
}
