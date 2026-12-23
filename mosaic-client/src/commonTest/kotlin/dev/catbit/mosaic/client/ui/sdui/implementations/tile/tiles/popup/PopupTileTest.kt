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
    fun theAnchorOpensItAndItsContentIsLiveAndDoesNotCloseIt() = tileScreenTest {
        show(popup(expanded = false))
        assertFalse(isOpen())
        node("content").assertDoesNotExist()

        node("anchor").performTouchInput { click() }
        waitForIdle()
        assertTrue(isOpen())
        assertTrue(isExpanded())

        node("content").performTouchInput { click() }
        waitForIdle()
        node("content").assertIsOn()
        assertEquals<List<Pair<String, Any?>>>(listOf("picked" to null), harness.received)
        assertTrue(isOpen())
    }

    @Test
    fun aTapOutsideClosesItSilentlyAndItOpensAgain() = tileScreenTest {
        show(popup())

        tapOutside()
        assertFalse(isOpen())
        assertFalse(isExpanded())
        assertEquals(emptyList(), harness.ran)

        run(toggle)
        assertTrue(isOpen())
        tapOutside()
        assertFalse(isOpen())
    }

    @Test
    fun goingBackClosesIt() = tileScreenTest {
        show(popup())

        goBack()

        assertFalse(isOpen())
        assertFalse(isExpanded())
    }

    @Test
    fun eachWayOutCanBeTurnedOff() = tileScreenTest {
        show(popup().copy(dismissOnClickOutside = false))
        tapOutside()
        assertTrue(isOpen(), "a tap outside")
        goBack()
        assertFalse(isOpen(), "back still closes it")

        show(popup().copy(dismissOnBackPress = false))
        goBack()
        assertTrue(isOpen(), "back")
        tapOutside()
        assertFalse(isOpen(), "a tap outside still closes it")
    }

    @Test
    fun aTapOutsideAlsoClosesOneThatIsNotFocusable() = tileScreenTest {
        show(popup().copy(focusable = false))

        tapOutside()

        assertFalse(isOpen())
        assertFalse(isExpanded())
    }

    @Test
    fun theServerOpensAndClosesItByItsExpandedField() = tileScreenTest {
        show(popup(expanded = false))

        update("expanded" to true)
        assertTrue(isOpen())
        update("expanded" to false)
        assertFalse(isOpen())
        assertEquals(emptyList(), harness.ran)
    }

    @Test
    fun updateTilesReachesTheAnchorAndTheContent() = tileScreenTest {
        show(popup())

        update("checked" to true, id = "anchor")
        node("anchor").assertIsOn()
        node("content").assertIsOff()
        update("checked" to true, id = "content")
        node("content").assertIsOn()
    }

    @Test
    fun eachAlignmentPlacesItAroundTheAnchorAndTheOffsetMovesIt() = tileScreenTest {
        mapOf(
            AlignmentSchema.TwoDimensional.TopStart to Offset(5f, -27f),
            AlignmentSchema.TwoDimensional.TopCenter to Offset(25f, -27f),
            AlignmentSchema.TwoDimensional.TopEnd to Offset(45f, -27f),
            AlignmentSchema.TwoDimensional.CenterStart to Offset(-65f, 17f),
            AlignmentSchema.TwoDimensional.Center to Offset(25f, 17f),
            AlignmentSchema.TwoDimensional.CenterEnd to Offset(105f, 17f),
            AlignmentSchema.TwoDimensional.BottomStart to Offset(5f, 47f),
            AlignmentSchema.TwoDimensional.BottomCenter to Offset(25f, 47f),
            AlignmentSchema.TwoDimensional.BottomEnd to Offset(45f, 47f)
        ).forEach { (alignment, expected) -> assertEquals(expected, place(alignment, x = 5, y = 7), "$alignment") }
    }

    @Test
    fun theOffsetsAreInDp() = tileScreenTest(density = 2f) {
        assertEquals(Offset(10f, 94f), place(AlignmentSchema.TwoDimensional.BottomStart, x = 5, y = 7))
    }

    @Test
    fun fromRightToLeftTheSidesAreMirrored() {
        fun x(alignment: AlignmentSchema.TwoDimensional) = PopupTileRenderer.SafePopupPositionProvider(alignment, IntOffset(5, 7)).calculatePosition(
            anchorBounds = IntRect(100, 100, 200, 140),
            windowSize = IntSize(400, 300),
            layoutDirection = LayoutDirection.Rtl,
            popupContentSize = IntSize(60, 20)
        ).x

        assertEquals(listOf(135, 135), listOf(x(AlignmentSchema.TwoDimensional.TopStart), x(AlignmentSchema.TwoDimensional.BottomStart)))
        assertEquals(listOf(95, 95), listOf(x(AlignmentSchema.TwoDimensional.TopEnd), x(AlignmentSchema.TwoDimensional.BottomEnd)))
        assertEquals(205, x(AlignmentSchema.TwoDimensional.CenterStart))
        assertEquals(35, x(AlignmentSchema.TwoDimensional.CenterEnd))
        assertEquals(125, x(AlignmentSchema.TwoDimensional.Center))
    }

    @Test
    fun itNeverLeavesTheWindow() {
        fun position(offset: IntOffset, content: IntSize) = PopupTileRenderer.SafePopupPositionProvider(AlignmentSchema.TwoDimensional.Center, offset)
            .calculatePosition(IntRect(100, 100, 200, 140), IntSize(400, 300), LayoutDirection.Ltr, content)

        assertEquals(IntOffset(340, 280), position(IntOffset(5000, 5000), IntSize(60, 20)))
        assertEquals(IntOffset.Zero, position(IntOffset(-5000, -5000), IntSize(60, 20)))
        assertEquals(IntOffset.Zero, position(IntOffset(5000, 5000), IntSize(500, 400)), "larger than the window")
    }

    @Test
    fun hidingTheAnchorDoesNotHideAnOpenPopupButRemovingItDoes() = tileScreenTest {
        show(popup(visibility = TileSchema.Visibility.INVISIBLE))
        assertTrue(isOpen())

        show(popup(visibility = TileSchema.Visibility.GONE))
        assertFalse(isOpen())
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsOpensWhereItSays() = tileScreenTest {
        val decoded = MosaicSerializer().decodeFromString(
            PolymorphicSerializer(TileSchema::class),
            """{"type":"Popup","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","tiles":[],
               "popupTiles":[],"expanded":true,"alignment":{"type":"top_start"},"offsetX":0,"offsetY":0,"focusable":false,
               "dismissOnBackPress":true,"dismissOnClickOutside":true}"""
        )

        show(decoded)

        assertTrue(isOpen())
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { popup(expanded = false, visibility = it) } }
}
