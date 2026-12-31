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
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
        val expected = given {
            mapOf(
                Type.FILLED to (themeColor { primary } to themeColor { onPrimary }),
                Type.TONAL to (themeColor { secondaryContainer } to themeColor { onSecondaryContainer }),
                Type.ELEVATED to (themeColor { surfaceContainerLow } to themeColor { primary }),
                Type.OUTLINED to (themeColor { background } to themeColor { onSurfaceVariant })
            )
        }

        forEachCase(Type.entries) { type ->
            val (container, content) = given { expected.getValue(type) }

            given { show(split(type)) }

            val leading = whenever { leading().captureToImage().toPixelMap() }

            then {
                val trailing = trailing().captureToImage().toPixelMap()
                assertEquals(container, leading.at(8, leading.height / 2), "$type leading")
                assertEquals(container, trailing.at(6, trailing.height / 2), "$type trailing")
                assertEquals(content, label(LABEL).layoutInput.style.color, "$type label")
                assertNotNull(trailing.boundsOf(content), "$type arrow")
            }
        }
    }

    @Test
    fun eachSizeHasItsOwnHeightAndLabel() = tileScreenTest {
        val heights = given { mapOf(Size.EXTRA_SMALL to 32, Size.SMALL to 40, Size.MEDIUM to 56, Size.LARGE to 96, Size.EXTRA_LARGE to 136) }

        val sizes = whenever {
            Size.entries.map { size ->
                show(split(size = size))
                listOf(leading(), trailing()).map { it.fetchSemanticsNode().size.height } to label(LABEL).layoutInput.style.fontSize.value
            }
        }

        then {
            assertEquals(Size.entries.map { listOf(heights.getValue(it), heights.getValue(it)) }, sizes.map { it.first })
            val labels = sizes.map { it.second }
            assertEquals(labels.sorted(), labels)
            assertTrue(labels.last() > labels.first())
        }
    }

    @Test
    fun theIconComesBeforeTheLabel() = tileScreenTest {
        forEachCase(Size.entries) { size ->
            given { show(split(size = size)) }

            val without = given { labelStart(LABEL) }

            val drawn = whenever { looks(split(size = size, icon = IconSchema("star", red))) }

            then {
                assertTrue(labelStart(LABEL) > without + 20, "$size")
                assertTrue(assertNotNull(drawn.boundsOf(redColor))[2] < labelStart(LABEL), "$size")
            }
        }
    }

    @Test
    fun anIconWithASizeKeepsItAndPushesTheLabel() = tileScreenTest {
        forEachCase(Size.entries) { size ->
            val drawn = whenever { looks(split(size = size, icon = IconSchema("star", red, 60))) }

            then {
                val icon = assertNotNull(drawn.boundsOf(redColor))
                assertTrue(icon[2] - icon[0] > 40 && icon[2] < labelStart(LABEL), "$size: icon at $icon, label at ${labelStart(LABEL)}")
            }
        }
    }

    @Test
    fun theLeadingButtonFiresOnClickAndDoesNotOpenTheMenu() = tileScreenTest {
        forEachCase(Type.entries) { type ->
            given { show(split(type)) }

            whenever { tap(leading()) }

            then {
                assertEquals<List<Pair<String, Any?>>>(listOf("click" to null), harness.received, "$type")
                item("copy").assertDoesNotExist()
            }
        }
    }

    @Test
    fun theTrailingButtonOpensTheMenuAndFlipsItsArrow() = tileScreenTest {
        forEachCase(Type.entries) { type ->
            given { show(split(type)) }

            val down = given { trailing().assertIsOff().captureToImage().toPixelMap() }

            whenever { tap(trailing()) }

            then {
                trailing().assertIsOn()
                item("copy").assertIsDisplayed()
                item("export").assertIsDisplayed()
                assertFalse(down.sameAs(trailing().captureToImage().toPixelMap()), "$type")
                assertEquals(emptyList(), harness.ran, "$type")
            }
        }
    }

    @Test
    fun anItemFiresItsOwnClickAndClosesTheMenu() = tileScreenTest {
        given { show(split()) }

        whenever {
            tap(trailing())
            tap(item("export"))
        }

        then {
            assertEquals<List<Pair<String, Any?>>>(listOf("export" to null), harness.received)
            item("export").assertDoesNotExist()
            trailing().assertIsOff()
        }
    }

    @Test
    fun aTapOutsideClosesTheMenuAndFiresNothing() = tileScreenTest {
        given { show(split()) }

        whenever {
            tap(trailing())
            tapOutsidePopup(Offset(400f, 500f))
            waitForIdle()
        }

        then {
            item("copy").assertDoesNotExist()
            assertEquals(emptyList(), harness.ran)
        }
    }

    @Test
    fun aDisabledItemStaysAndFiresNothing() = tileScreenTest {
        given {
            show(split(items = listOf(SplitButtonItem("copy", "Save a copy", enabled = false))))
            tap(trailing())
            item("copy").assertIsNotEnabled()
        }

        whenever { tap(item("copy")) }

        then {
            assertEquals(emptyList(), harness.ran)
            item("copy").assertExists()
        }
    }

    @Test
    fun anItemShowsItsIconBeforeItsLabel() = tileScreenTest {
        given {
            show(split(items = listOf(SplitButtonItem("copy", "Save a copy", icon = IconSchema("star", red)))))
            tap(trailing())
        }

        val drawn = whenever { item("copy").captureToImage().toPixelMap() }

        then {
            val label = onNodeWithText("Save a copy", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left - item("copy").fetchSemanticsNode().boundsInRoot.left
            assertTrue(assertNotNull(drawn.boundsOf(redColor))[2] < label)
        }
    }

    @Test
    fun disabledItTurnsBothButtonsOff() = tileScreenTest {
        forEachCase(Type.entries) { type ->
            given {
                show(split(type, enabled = false))
                listOf(leading(), trailing()).forEach { it.assertIsNotEnabled() }
            }

            whenever { listOf(leading(), trailing()).forEach { tap(it) } }

            then {
                assertEquals(emptyList(), harness.ran)
                item("copy").assertDoesNotExist()
            }
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { split(visibility = it) }
    }
}
