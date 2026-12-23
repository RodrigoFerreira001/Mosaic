package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.foundation.background
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.container
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.labelStart
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tapOutsidePopup
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SplitButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SplitButtonTileSchema.Size
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SplitButtonTileSchema.SplitButtonItem
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SplitButtonTileSchema.Type
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private const val LABEL = "Save changes"

@OptIn(ExperimentalTestApi::class)
class SplitButtonTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")

    private fun split(
        type: Type = Type.FILLED,
        size: Size = Size.SMALL,
        icon: IconSchema? = null,
        enabled: Boolean? = null,
        items: List<SplitButtonItem> = listOf(SplitButtonItem("copy", "Save a copy"), SplitButtonItem("export", "Export")),
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = SplitButtonTileSchema(
        id = TILE,
        events = persistentListOf(
            listener("click", EventTriggers.onClick()),
            listener("copy", EventTriggers.onSplitButtonItemClick("copy")),
            listener("export", EventTriggers.onSplitButtonItemClick("export"))
        ),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        text = LABEL,
        items = items.toPersistentList(),
        icon = icon,
        buttonType = type,
        size = size,
        enabled = enabled
    )

    private fun TileScreen.leading() = onNode(hasText(LABEL) and hasClickAction())

    private fun TileScreen.trailing() = onNode(isToggleable())

    private fun TileScreen.item(id: String) = node(itemTestTag(TILE, id))

    private fun TileScreen.tap(target: SemanticsNodeInteraction) {
        target.performTouchInput { click() }
        waitForIdle()
    }

    @Test
    fun eachVariantDrawsBothButtonsInItsColors() = tileScreenTest {
        val expected = mapOf(
            Type.FILLED to (themeColor { primary } to themeColor { onPrimary }),
            Type.TONAL to (themeColor { secondaryContainer } to themeColor { onSecondaryContainer }),
            Type.ELEVATED to (themeColor { surfaceContainerLow } to themeColor { primary }),
            Type.OUTLINED to (themeColor { background } to themeColor { onSurfaceVariant })
        )

        Type.entries.forEach { type ->
            val (container, content) = expected.getValue(type)
            show(split(type))
            val leading = leading().captureToImage().toPixelMap()
            val trailing = trailing().captureToImage().toPixelMap()
            assertEquals(container, leading.at(8, leading.height / 2), "$type leading")
            assertEquals(container, trailing.at(6, trailing.height / 2), "$type trailing")
            assertEquals(content, label(LABEL).layoutInput.style.color, "$type label")
            assertNotNull(trailing.boundsOf(content), "$type arrow")
        }
    }

    @Test
    fun eachSizeHasItsOwnHeightAndLabel() = tileScreenTest {
        val expected = mapOf(Size.EXTRA_SMALL to 32, Size.SMALL to 40, Size.MEDIUM to 56, Size.LARGE to 96, Size.EXTRA_LARGE to 136)

        val labels = Size.entries.map { size ->
            show(split(size = size))
            listOf(leading(), trailing()).forEach { assertEquals(expected.getValue(size), it.fetchSemanticsNode().size.height, "$size") }
            label(LABEL).layoutInput.style.fontSize.value
        }
        assertEquals(labels.sorted(), labels)
        assertTrue(labels.last() > labels.first())
    }

    @Test
    fun theIconComesBeforeTheLabel() = tileScreenTest {
        Size.entries.forEach { size ->
            show(split(size = size))
            val without = labelStart(LABEL)
            val drawn = looks(split(size = size, icon = IconSchema("star", red)))

            assertTrue(labelStart(LABEL) > without + 20, "$size")
            assertTrue(assertNotNull(drawn.boundsOf(redColor))[2] < labelStart(LABEL), "$size")
        }
    }

    @Test
    fun anIconWithASizeKeepsItAndPushesTheLabel() = tileScreenTest {
        Size.entries.forEach { size ->
            val drawn = looks(split(size = size, icon = IconSchema("star", red, 60)))
            val icon = assertNotNull(drawn.boundsOf(redColor))
            assertTrue(icon[2] - icon[0] > 40 && icon[2] < labelStart(LABEL), "$size: icon at $icon, label at ${labelStart(LABEL)}")
        }
    }

    @Test
    fun theLeadingButtonFiresOnClickAndDoesNotOpenTheMenu() = tileScreenTest {
        Type.entries.forEach { type ->
            show(split(type))
            tap(leading())

            assertEquals<List<Pair<String, Any?>>>(listOf("click" to null), harness.received, "$type")
            item("copy").assertDoesNotExist()
        }
    }

    @Test
    fun theTrailingButtonOpensTheMenuAndFlipsItsArrow() = tileScreenTest {
        Type.entries.forEach { type ->
            show(split(type))
            val down = trailing().assertIsOff().captureToImage().toPixelMap()
            tap(trailing())

            trailing().assertIsOn()
            item("copy").assertIsDisplayed()
            item("export").assertIsDisplayed()
            assertFalse(down.sameAs(trailing().captureToImage().toPixelMap()), "$type")
            assertEquals(emptyList(), harness.ran, "$type")
        }
    }

    @Test
    fun anItemFiresItsOwnClickAndClosesTheMenu() = tileScreenTest {
        show(split())
        tap(trailing())
        tap(item("export"))

        assertEquals<List<Pair<String, Any?>>>(listOf("export" to null), harness.received)
        item("export").assertDoesNotExist()
        trailing().assertIsOff()
    }

    @Test
    fun aTapOutsideClosesTheMenuAndFiresNothing() = tileScreenTest {
        show(split())
        tap(trailing())
        tapOutsidePopup(Offset(400f, 500f))
        waitForIdle()

        item("copy").assertDoesNotExist()
        assertEquals(emptyList(), harness.ran)
    }

    @Test
    fun aDisabledItemStaysAndFiresNothing() = tileScreenTest {
        show(split(items = listOf(SplitButtonItem("copy", "Save a copy", enabled = false))))
        tap(trailing())
        item("copy").assertIsNotEnabled()
        tap(item("copy"))

        assertEquals(emptyList(), harness.ran)
        item("copy").assertExists()
    }

    @Test
    fun anItemShowsItsIconBeforeItsLabel() = tileScreenTest {
        show(split(items = listOf(SplitButtonItem("copy", "Save a copy", icon = IconSchema("star", red)))))
        tap(trailing())
        val drawn = item("copy").captureToImage().toPixelMap()
        val label = onNodeWithText("Save a copy", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left - item("copy").fetchSemanticsNode().boundsInRoot.left

        assertTrue(assertNotNull(drawn.boundsOf(redColor))[2] < label)
    }

    @Test
    fun disabledItTurnsBothButtonsOff() = tileScreenTest {
        Type.entries.forEach { type ->
            show(split(type, enabled = false))
            listOf(leading(), trailing()).forEach {
                it.assertIsNotEnabled()
                tap(it)
            }
            assertEquals(emptyList(), harness.ran, "$type")
            item("copy").assertDoesNotExist()
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { split(visibility = it) } }
}
