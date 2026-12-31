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
import dev.catbit.mosaic.client.test.support.colorsAmong
import dev.catbit.mosaic.client.test.support.container
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
    fun theButtonOpensTheMenu() = tileScreenTest {
        given {
            show(menu())
            button().assertIsOff()
            assertEquals(0, itemsShown())
        }

        whenever { tap(button()) }

        then {
            button().assertIsOn()
            assertEquals(2, itemsShown())
            assertEquals<Boolean?>(true, (harness.screen.find(TILE) as FloatingActionButtonMenuTileSchema).expanded)
        }
    }

    @Test
    fun theButtonClosesTheOpenMenu() = tileScreenTest {
        given {
            show(menu())
            button().assertIsOff()
            tap(button())
        }

        whenever { tap(button()) }

        then {
            assertEquals(0, itemsShown())
            assertEquals<List<Pair<String, Any?>>>(listOf("open" to null, "close" to null), harness.received)
        }
    }

    @Test
    fun anItemFiresItsOwnClickAndClosesTheMenu() = tileScreenTest {
        given {
            show(menu(expanded = true))
            assertEquals(emptyList(), harness.ran, "starting open fires nothing")
        }

        whenever { tap(item("video")) }

        then {
            assertEquals<List<Pair<String, Any?>>>(listOf("video" to null, "close" to null), harness.received)
            assertEquals(0, itemsShown())
        }
    }

    @Test
    fun updateTilesOpensAndClosesItAndFiresTheTriggersToo() = tileScreenTest {
        given {
            show(menu())
            update("expanded" to true)
            assertEquals(2, itemsShown())
        }

        whenever { update("expanded" to false) }

        then {
            assertEquals(0, itemsShown())
            assertEquals(listOf("open", "close"), harness.ran.filter { it != "update" })
        }
    }

    @Test
    fun theClosedButtonIsAPrimaryContainerByDefault() = tileScreenTest {
        whenever { show(menu()) }

        then { assertEquals(themeColor { primaryContainer }, drawnButton().container()) }
    }

    @Test
    fun theOpenButtonIsPrimaryByDefault() = tileScreenTest {
        whenever { show(menu(expanded = true)) }

        then { assertEquals(themeColor { primary }, drawnButton().let { it.at(it.width / 2, 4) }) }
    }

    @Test
    fun theClosedButtonTakesItsOwnColor() = tileScreenTest {
        whenever { show(menu(closedColor = red, openColor = blue)) }

        then { assertEquals(redColor, drawnButton().container()) }
    }

    @Test
    fun theOpenButtonTakesItsOwnColor() = tileScreenTest {
        whenever { show(menu(expanded = true, closedColor = red, openColor = blue)) }

        then { assertEquals(blueColor, drawnButton().let { it.at(it.width / 2, 4) }) }
    }

    @Test
    fun theButtonHasAnIconForEachState() = tileScreenTest {
        val icons = given { menu(icon = IconSchema("star", red), checkedIcon = IconSchema("home", blue)) }

        given {
            show(icons.copy(expanded = false))
            assertEquals(setOf(redColor), drawnButton().colorsAmong(setOf(redColor, blueColor)), "closed")
        }

        whenever { show(icons.copy(expanded = true)) }

        then { assertEquals(setOf(blueColor), drawnButton().colorsAmong(setOf(redColor, blueColor)), "open") }
    }

    @Test
    fun withoutACheckedIconTheOpenButtonHasACloseIcon() = tileScreenTest {
        given { show(menu(expanded = true, icon = IconSchema("star", red))) }

        val default = given { drawnButton() }

        whenever { show(menu(expanded = true, checkedIcon = IconSchema("close"))) }

        then { assertTrue(default.sameAs(drawnButton())) }
    }

    @Test
    fun eachSizeIsTheButtonsWhileClosed() = tileScreenTest {
        forEachCase(mapOf(null to 56, Size.DEFAULT to 56, Size.MEDIUM to 80, Size.LARGE to 96)) { (size, side) ->
            given {
                show(menu(size = size))
                assertEquals(IntSize(side, side), button().fetchSemanticsNode().size, "$size")
            }

            whenever { show(menu(size = size, expanded = true)) }

            then {
                assertEquals(56f, drawnButton().let { map -> assertNotNull(map.boundsOf(themeColor { primary })).let { it[2] - it[0] + 1f } }, 2f, "$size open")
            }
        }
    }

    @Test
    fun theAlignmentPlacesTheButtonAndTheItems() = tileScreenTest {
        suspend fun TileScreen.edges(alignment: AlignmentSchema.Horizontal?): Pair<Float, Float> {
            show(menu(expanded = true, alignment = alignment))
            val tile = node().fetchSemanticsNode().boundsInRoot
            return (minOf(place("photo").left, place("video").left) - tile.left) to (tile.right - maxOf(place("photo").right, place("video").right))
        }

        val (start, center, end, default) = whenever {
            listOf(AlignmentSchema.Horizontal.Start, AlignmentSchema.Horizontal.Center, AlignmentSchema.Horizontal.End, null).map { edges(it) }
        }

        then {
            assertEquals(300f, node().fetchSemanticsNode().boundsInRoot.width)
            assertTrue(start.first < 30 && start.second > 120, "$start")
            assertEquals(center.first, center.second, 2f)
            assertTrue(end.first > 120 && end.second < 30, "$end")
            assertEquals(end, default)
        }
    }

    @Test
    fun anItemHasItsOwnColorsAndContrastsWithTheContainerWithoutThem() = tileScreenTest {
        given {
            show(menu(expanded = true, items = listOf(photo.copy(containerColor = red, contentColor = blue), video)))
            assertNotNull(pixels(itemTestTag(TILE, "photo")).boundsOf(redColor))
            assertEquals(blueColor, label("Photo").layoutInput.style.color)
            assertNotNull(pixels(itemTestTag(TILE, "video")).boundsOf(themeColor { primaryContainer }))
            assertEquals(themeColor { onPrimaryContainer }, label("Video").layoutInput.style.color)
        }

        whenever { show(menu(expanded = true, items = listOf(photo.copy(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY))))) }

        then { assertEquals(themeColor { onPrimary }, label("Photo").layoutInput.style.color) }
    }

    @Test
    fun theItemsWrapTheirContentWithTheIconFirst() = tileScreenTest {
        whenever { show(menu(expanded = true, items = listOf(photo.copy(icon = IconSchema("star", red)), video))) }

        then {
            assertTrue(place("photo").width < 200, "${place("photo")}")
            assertTrue(place("video").top - place("photo").top in 40f..90f, "${place("photo")} ${place("video")}")
            val label = onNodeWithText("Photo", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left - place("photo").left
            assertTrue(assertNotNull(pixels(itemTestTag(TILE, "photo")).boundsOf(redColor))[2] < label)
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        case("collapsed") { followsTheBaseContract { menu(visibility = it) } }
        case("expanded") { followsTheBaseContract { menu(visibility = it, expanded = true) } }
    }
}
