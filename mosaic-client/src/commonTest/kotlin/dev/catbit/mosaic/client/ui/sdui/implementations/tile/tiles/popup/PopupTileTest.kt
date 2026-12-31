package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.popup

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tapOutsidePopup
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.events.popup.TogglePopupEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.popup.PopupTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class PopupTileTest : PlatformUiTest() {

    private val toggle = TogglePopupEventSchema("toggle", EventTriggers.onClick(), null, TILE)

    private fun box(id: String, width: Int, height: Int, vararg tiles: TileSchema) = BoxTileSchema(
        id = id, events = null, tiles = tiles.toList().toPersistentList(), style = fixedStyle(width, height),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun popup(
        expanded: Boolean = true,
        alignment: AlignmentSchema.TwoDimensional = AlignmentSchema.TwoDimensional.BottomStart,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        anchor: TileSchema = checkbox("anchor", events = listOf(TogglePopupEventSchema("open", EventTriggers.onCheckChanged(), null, TILE)))
    ) = PopupTileSchema(
        id = TILE,
        events = persistentListOf(listener("never", EventTriggers.onClick())),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        tiles = persistentListOf(anchor),
        popupTiles = persistentListOf(checkbox("content", events = listOf(listener("picked", EventTriggers.onCheckChanged())))),
        expanded = expanded,
        alignment = alignment,
        offsetX = 0,
        offsetY = 0,
        focusable = true,
        dismissOnBackPress = true,
        dismissOnClickOutside = true
    )

    private fun TileScreen.isOpen() = onAllNodes(isPopup()).fetchSemanticsNodes().isNotEmpty()

    private fun TileScreen.isExpanded() = (harness.screen.find(TILE) as PopupTileSchema).expanded

    private fun TileScreen.tapOutside() {
        tapOutsidePopup(Offset(700f, 600f))
        waitForIdle()
    }

    /** Where the popup's content is, in pixels from the top start of its anchor. */
    private suspend fun TileScreen.place(alignment: AlignmentSchema.TwoDimensional, x: Int = 0, y: Int = 0): Offset {
        val tile = popup(alignment = alignment, anchor = box("anchor", 100, 40)).copy(
            popupTiles = persistentListOf(box("content", 60, 20)), offsetX = x, offsetY = y
        )
        show(box("room", 400, 300, tile))
        return node("content").fetchSemanticsNode().positionOnScreen - node("anchor").fetchSemanticsNode().positionOnScreen
    }

    @Test
    fun theAnchorOpensIt() = tileScreenTest {
        given {
            show(popup(expanded = false))
            assertFalse(isOpen())
            node("content").assertDoesNotExist()
        }

        whenever {
            node("anchor").performTouchInput { click() }
            waitForIdle()
        }

        then {
            assertTrue(isOpen())
            assertTrue(isExpanded())
        }
    }

    @Test
    fun itsContentIsLiveAndDoesNotCloseIt() = tileScreenTest {
        given {
            show(popup(expanded = false))
            node("content").assertDoesNotExist()
            node("anchor").performTouchInput { click() }
            waitForIdle()
        }

        whenever {
            node("content").performTouchInput { click() }
            waitForIdle()
        }

        then {
            node("content").assertIsOn()
            assertEquals<List<Pair<String, Any?>>>(listOf("picked" to null), harness.received)
            assertTrue(isOpen())
        }
    }

    @Test
    fun aTapOutsideClosesItSilently() = tileScreenTest {
        given { show(popup()) }

        whenever { tapOutside() }

        then {
            assertFalse(isOpen())
            assertFalse(isExpanded())
            assertEquals(emptyList(), harness.ran)
        }
    }

    @Test
    fun itOpensAgainAfterATapOutside() = tileScreenTest {
        given {
            show(popup())
            tapOutside()
        }

        whenever { run(toggle) }

        then { assertTrue(isOpen()) }
    }

    @Test
    fun aTapOutsideClosesItAgain() = tileScreenTest {
        given {
            show(popup())
            tapOutside()
            run(toggle)
        }

        whenever { tapOutside() }

        then { assertFalse(isOpen()) }
    }

    @Test
    fun goingBackClosesIt() = tileScreenTest {
        given { show(popup()) }

        whenever { goBack() }

        then {
            assertFalse(isOpen())
            assertFalse(isExpanded())
        }
    }

    @Test
    fun withTheTapOutsideTurnedOffOnlyGoingBackClosesIt() = tileScreenTest {
        given {
            show(popup().copy(dismissOnClickOutside = false))
            tapOutside()
            assertTrue(isOpen(), "after a tap outside")
        }

        whenever { goBack() }

        then { assertFalse(isOpen(), "after going back") }
    }

    @Test
    fun withGoingBackTurnedOffOnlyATapOutsideClosesIt() = tileScreenTest {
        given {
            show(popup().copy(dismissOnBackPress = false))
            goBack()
            assertTrue(isOpen(), "after going back")
        }

        whenever { tapOutside() }

        then { assertFalse(isOpen(), "after a tap outside") }
    }

    @Test
    fun aTapOutsideAlsoClosesOneThatIsNotFocusable() = tileScreenTest {
        given { show(popup().copy(focusable = false)) }

        whenever { tapOutside() }

        then {
            assertFalse(isOpen())
            assertFalse(isExpanded())
        }
    }

    @Test
    fun theServerOpensAndClosesItByItsExpandedField() = tileScreenTest {
        given {
            show(popup(expanded = false))
            update("expanded" to true)
            assertTrue(isOpen())
        }

        whenever { update("expanded" to false) }

        then {
            assertFalse(isOpen())
            assertEquals(emptyList(), harness.ran)
        }
    }

    @Test
    fun updateTilesReachesTheAnchorAndTheContent() = tileScreenTest {
        given {
            show(popup())
            update("checked" to true, id = "anchor")
            node("anchor").assertIsOn()
            node("content").assertIsOff()
        }

        whenever { update("checked" to true, id = "content") }

        then { node("content").assertIsOn() }
    }

    @Test
    fun eachAlignmentPlacesItAroundTheAnchorAndTheOffsetMovesIt() = tileScreenTest {
        forEachCase(mapOf(
            AlignmentSchema.TwoDimensional.TopStart to Offset(5f, -27f),
            AlignmentSchema.TwoDimensional.TopCenter to Offset(25f, -27f),
            AlignmentSchema.TwoDimensional.TopEnd to Offset(45f, -27f),
            AlignmentSchema.TwoDimensional.CenterStart to Offset(-65f, 17f),
            AlignmentSchema.TwoDimensional.Center to Offset(25f, 17f),
            AlignmentSchema.TwoDimensional.CenterEnd to Offset(105f, 17f),
            AlignmentSchema.TwoDimensional.BottomStart to Offset(5f, 47f),
            AlignmentSchema.TwoDimensional.BottomCenter to Offset(25f, 47f),
            AlignmentSchema.TwoDimensional.BottomEnd to Offset(45f, 47f)
        )) { (alignment, expected) ->
            val result = whenever { place(alignment, x = 5, y = 7) }

            then { assertEquals(expected, result, "$alignment") }
        }
    }

    @Test
    fun theOffsetsAreInDp() = tileScreenTest(density = 2f) {
        val result = whenever { place(AlignmentSchema.TwoDimensional.BottomStart, x = 5, y = 7) }

        then { assertEquals(Offset(10f, 94f), result) }
    }

    @Test
    fun fromRightToLeftTheSidesAreMirrored() = testCase {
        fun x(alignment: AlignmentSchema.TwoDimensional) = PopupTileRenderer.SafePopupPositionProvider(alignment, IntOffset(5, 7)).calculatePosition(
            anchorBounds = IntRect(100, 100, 200, 140),
            windowSize = IntSize(400, 300),
            layoutDirection = LayoutDirection.Rtl,
            popupContentSize = IntSize(60, 20)
        ).x

        val results = whenever {
            listOf(
                listOf(x(AlignmentSchema.TwoDimensional.TopStart), x(AlignmentSchema.TwoDimensional.BottomStart)),
                listOf(x(AlignmentSchema.TwoDimensional.TopEnd), x(AlignmentSchema.TwoDimensional.BottomEnd)),
                x(AlignmentSchema.TwoDimensional.CenterStart),
                x(AlignmentSchema.TwoDimensional.CenterEnd),
                x(AlignmentSchema.TwoDimensional.Center)
            )
        }

        then { assertEquals(listOf(listOf(135, 135), listOf(95, 95), 205, 35, 125), results) }
    }

    @Test
    fun itNeverLeavesTheWindow() = testCase {
        val table = given {
            listOf(
                Triple(IntOffset(5000, 5000), IntSize(60, 20), IntOffset(340, 280)),
                Triple(IntOffset(-5000, -5000), IntSize(60, 20), IntOffset.Zero),
                Triple(IntOffset(5000, 5000), IntSize(500, 400), IntOffset.Zero)
            )
        }

        forEachCase(table) { (offset, content, expected) ->
            val position = whenever {
                PopupTileRenderer.SafePopupPositionProvider(AlignmentSchema.TwoDimensional.Center, offset)
                    .calculatePosition(IntRect(100, 100, 200, 140), IntSize(400, 300), LayoutDirection.Ltr, content)
            }

            then { assertEquals(expected, position) }
        }
    }

    @Test
    fun hidingTheAnchorDoesNotHideAnOpenPopupButRemovingItDoes() = tileScreenTest {
        given {
            show(popup(visibility = TileSchema.Visibility.INVISIBLE))
            assertTrue(isOpen())
        }

        whenever { show(popup(visibility = TileSchema.Visibility.GONE)) }

        then { assertFalse(isOpen()) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsOpensWhereItSays() = tileScreenTest {
        val decoded = given {
            MosaicSerializer().decodeFromString(
                PolymorphicSerializer(TileSchema::class),
                """{"type":"Popup","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","tiles":[],
                   "popupTiles":[],"expanded":true,"alignment":{"type":"top_start"},"offsetX":0,"offsetY":0,"focusable":false,
                   "dismissOnBackPress":true,"dismissOnClickOutside":true}"""
            )
        }

        whenever { show(decoded) }

        then { assertTrue(isOpen()) }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { popup(expanded = false, visibility = it) }
    }
}
