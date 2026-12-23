package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.IntSize
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.container
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonMenuTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonMenuTileSchema.FabMenuItem
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonMenuTileSchema.Size
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class FloatingActionButtonMenuTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val photo = FabMenuItem("photo", "Photo", IconSchema("photo_camera"))
    private val video = FabMenuItem("video", "Video", IconSchema("videocam"))

    private fun menu(
        expanded: Boolean? = null,
        items: List<FabMenuItem> = listOf(photo, video),
        icon: IconSchema = IconSchema("add"),
        checkedIcon: IconSchema? = null,
        alignment: AlignmentSchema.Horizontal? = null,
        closedColor: ColorSchema? = null,
        openColor: ColorSchema? = null,
        size: Size? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = FloatingActionButtonMenuTileSchema(
        id = TILE,
        events = persistentListOf(
            listener("open", EventTriggers.onCheck()),
            listener("close", EventTriggers.onUncheck()),
            listener("photo", EventTriggers.onFabMenuItemClick("photo")),
            listener("video", EventTriggers.onFabMenuItemClick("video"))
        ),
        style = fixedStyle(300, 340),
        searchableTerms = null,
        visibility = visibility,
        icon = icon,
        items = items.toPersistentList(),
        checkedIcon = checkedIcon,
        expanded = expanded,
        itemsAlignment = alignment,
        buttonContainerColor = closedColor,
        buttonCheckedContainerColor = openColor,
        size = size
    )

    private fun TileScreen.button() = onNode(isToggleable())

    private fun TileScreen.drawnButton() = button().captureToImage().toPixelMap()

    private fun TileScreen.item(id: String) = node(itemTestTag(TILE, id))

    private fun TileScreen.itemsShown() = listOf("photo", "video").count { id ->
        onAllNodesWithTag(itemTestTag(TILE, id), useUnmergedTree = true).fetchSemanticsNodes().any { it.boundsInRoot.height > 0 && it.boundsInRoot.width > 0 }
    }

    private fun TileScreen.place(id: String): Rect = item(id).fetchSemanticsNode().boundsInRoot

    private fun TileScreen.tap(target: SemanticsNodeInteraction) {
        target.performTouchInput { click() }
        waitForIdle()
    }

    @Test
    fun theButtonOpensAndClosesTheMenu() = tileScreenTest {
        show(menu())
        button().assertIsOff()
        assertEquals(0, itemsShown())

        tap(button())
        button().assertIsOn()
        assertEquals(2, itemsShown())
        assertEquals<Boolean?>(true, (harness.screen.find(TILE) as FloatingActionButtonMenuTileSchema).expanded)

        tap(button())
        assertEquals(0, itemsShown())
        assertEquals<List<Pair<String, Any?>>>(listOf("open" to null, "close" to null), harness.received)
    }

    @Test
    fun anItemFiresItsOwnClickAndClosesTheMenu() = tileScreenTest {
        show(menu(expanded = true))
        assertEquals(emptyList(), harness.ran, "starting open fires nothing")

        tap(item("video"))

        assertEquals<List<Pair<String, Any?>>>(listOf("video" to null, "close" to null), harness.received)
        assertEquals(0, itemsShown())
    }

    @Test
    fun updateTilesOpensAndClosesItAndFiresTheTriggersToo() = tileScreenTest {
        show(menu())
        update("expanded" to true)
        assertEquals(2, itemsShown())
        update("expanded" to false)
        assertEquals(0, itemsShown())

        assertEquals(listOf("open", "close"), harness.ran.filter { it != "update" })
    }

    @Test
    fun theButtonHasAColorForEachState() = tileScreenTest {
        show(menu())
        assertEquals(themeColor { primaryContainer }, drawnButton().container())
        show(menu(expanded = true))
        assertEquals(themeColor { primary }, drawnButton().let { it.at(it.width / 2, 4) })

        show(menu(closedColor = red, openColor = blue))
        assertEquals(redColor, drawnButton().container())
        show(menu(expanded = true, closedColor = red, openColor = blue))
        assertEquals(blueColor, drawnButton().let { it.at(it.width / 2, 4) })
    }

    @Test
    fun theButtonHasAnIconForEachState() = tileScreenTest {
        show(menu(icon = IconSchema("star", red), checkedIcon = IconSchema("home", blue)))
        assertTrue(drawnButton().boundsOf(redColor) != null && drawnButton().boundsOf(blueColor) == null)
        show(menu(expanded = true, icon = IconSchema("star", red), checkedIcon = IconSchema("home", blue)))
        assertTrue(drawnButton().boundsOf(redColor) == null && drawnButton().boundsOf(blueColor) != null)

        show(menu(expanded = true, icon = IconSchema("star", red)))
        val default = drawnButton()
        assertNull(default.boundsOf(redColor))
        show(menu(expanded = true, checkedIcon = IconSchema("close")))
        assertTrue(default.sameAs(drawnButton()), "a close icon without one")
    }

    @Test
    fun eachSizeIsTheButtonsWhileClosed() = tileScreenTest {
        mapOf(null to 56, Size.DEFAULT to 56, Size.MEDIUM to 80, Size.LARGE to 96).forEach { (size, side) ->
            show(menu(size = size))
            assertEquals(IntSize(side, side), button().fetchSemanticsNode().size, "$size")
            show(menu(size = size, expanded = true))
            assertEquals(56f, drawnButton().let { map -> assertNotNull(map.boundsOf(themeColor { primary })).let { it[2] - it[0] + 1f } }, 2f, "$size open")
        }
    }

    @Test
    fun theAlignmentPlacesTheButtonAndTheItems() = tileScreenTest {
        suspend fun edges(alignment: AlignmentSchema.Horizontal?): Pair<Float, Float> {
            show(menu(expanded = true, alignment = alignment))
            val tile = node().fetchSemanticsNode().boundsInRoot
            assertEquals(tile.width, 300f)
            return (minOf(place("photo").left, place("video").left) - tile.left) to (tile.right - maxOf(place("photo").right, place("video").right))
        }

        val start = edges(AlignmentSchema.Horizontal.Start)
        val center = edges(AlignmentSchema.Horizontal.Center)
        val end = edges(AlignmentSchema.Horizontal.End)
        assertTrue(start.first < 30 && start.second > 120, "$start")
        assertEquals(center.first, center.second, 2f)
        assertTrue(end.first > 120 && end.second < 30, "$end")
        assertEquals(end, edges(null))
    }

    @Test
    fun anItemHasItsOwnColorsAndContrastsWithTheContainerWithoutThem() = tileScreenTest {
        show(menu(expanded = true, items = listOf(photo.copy(containerColor = red, contentColor = blue), video)))
        assertNotNull(pixels(itemTestTag(TILE, "photo")).boundsOf(redColor))
        assertEquals(blueColor, label("Photo").layoutInput.style.color)
        assertNotNull(pixels(itemTestTag(TILE, "video")).boundsOf(themeColor { primaryContainer }))
        assertEquals(themeColor { onPrimaryContainer }, label("Video").layoutInput.style.color)

        show(menu(expanded = true, items = listOf(photo.copy(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY)))))
        assertEquals(themeColor { onPrimary }, label("Photo").layoutInput.style.color)
    }

    @Test
    fun theItemsWrapTheirContentWithTheIconFirst() = tileScreenTest {
        show(menu(expanded = true, items = listOf(photo.copy(icon = IconSchema("star", red)), video)))

        assertTrue(place("photo").width < 200, "${place("photo")}")
        assertTrue(place("video").top - place("photo").top in 40f..90f, "${place("photo")} ${place("video")}")
        val label = onNodeWithText("Photo", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left - place("photo").left
        assertTrue(assertNotNull(pixels(itemTestTag(TILE, "photo")).boundsOf(redColor))[2] < label)
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { menu(visibility = it) }
        followsTheBaseContract { menu(visibility = it, expanded = true) }
    }
}
