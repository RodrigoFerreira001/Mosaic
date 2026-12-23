package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.foundation.background
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.IntSize
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.aTapFiresOnClickOnce
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.container
import dev.catbit.mosaic.client.test.support.corner
import dev.catbit.mosaic.client.test.support.isDisabledForReal
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.IconButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.badges.BadgeTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconButtonTileSchema.Type
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class IconButtonTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    private fun iconButton(
        type: Type = Type.FILLED,
        icon: IconSchema = IconSchema(name = "star", size = 24),
        colors: IconButtonColorsSchema? = null,
        shape: ShapeSchema? = null,
        border: BorderStrokeSchema? = null,
        badge: TileSchema? = null,
        loading: Boolean = false,
        enabled: Boolean = true,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = listOf(listener("click", EventTriggers.onClick()))
    ) = IconButtonTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        icon = icon,
        buttonType = type,
        loading = loading,
        enabled = enabled,
        colors = colors,
        shape = shape,
        border = border,
        badge = badge
    )

    private fun badge(content: String) = BadgeTileSchema(
        id = "badge", events = persistentListOf(), style = wrapStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, content = content
    )

    @Test
    fun eachVariantHasItsOwnContainerAndContentColors() = tileScreenTest {
        val expected = mapOf(
            Type.DEFAULT to (themeColor { background } to themeColor { onBackground }),
            Type.FILLED to (themeColor { primary } to themeColor { onPrimary }),
            Type.FILLED_TONAL to (themeColor { secondaryContainer } to themeColor { onSecondaryContainer }),
            Type.OUTLINED to (themeColor { background } to themeColor { onBackground })
        )

        Type.entries.forEach { type ->
            val (container, content) = expected.getValue(type)
            val drawn = looks(iconButton(type))
            assertEquals(container, drawn.container(), "$type container")
            assertNotNull(drawn.boundsOf(content), "$type content")
        }
    }

    @Test
    fun aColorThatIsSetReplacesOnlyItselfInEveryVariant() = tileScreenTest {
        Type.entries.forEach { type ->
            val default = looks(iconButton(type)).container()

            val container = looks(iconButton(type, colors = IconButtonColorsSchema(containerColor = red)))
            assertEquals(redColor, container.container(), "$type")
            assertNull(container.boundsOf(blueColor), "$type")

            val content = looks(iconButton(type, colors = IconButtonColorsSchema(contentColor = blue)))
            assertEquals(default, content.container(), "$type")
            assertNotNull(content.boundsOf(blueColor), "$type")
        }
    }

    @Test
    fun theDisabledColorsApplyOnlyWhileDisabledInEveryVariant() = tileScreenTest {
        val colors = IconButtonColorsSchema(disabledContainerColor = red, disabledContentColor = blue)

        Type.entries.forEach { type ->
            val disabled = looks(iconButton(type, colors = colors, enabled = false))
            assertEquals(redColor, disabled.container(), "$type")
            assertNotNull(disabled.boundsOf(blueColor), "$type")

            val enabled = looks(iconButton(type, colors = colors))
            assertNotEquals(redColor, enabled.container(), "$type")
            assertNull(enabled.boundsOf(blueColor), "$type")
        }
    }

    @Test
    fun theIconKeepsItsOwnColorAndSize() = tileScreenTest {
        val small = assertNotNull(looks(iconButton(icon = IconSchema("star", red, 16))).boundsOf(redColor))
        val large = assertNotNull(looks(iconButton(icon = IconSchema("star", red, 32))).boundsOf(redColor))

        assertTrue(large[2] - large[0] > (small[2] - small[0]) * 3 / 2, "$small, $large")
    }

    @Test
    fun everyVariantTakesAShapeAndIsRoundWithoutOne() = tileScreenTest {
        val colors = IconButtonColorsSchema(containerColor = red)

        Type.entries.forEach { type ->
            assertTrue(looks(iconButton(type, colors = colors)).corner() > 8, "$type is round")
            assertEquals(0, looks(iconButton(type, colors = colors, shape = ShapeSchema.Rectangle)).corner(), "$type")
        }
    }

    @Test
    fun onlyTheOutlinedVariantTakesABorder() = tileScreenTest {
        val colors = IconButtonColorsSchema(containerColor = red)

        Type.entries.forEach { type ->
            val custom = looks(iconButton(type, colors = colors, shape = ShapeSchema.Rectangle, border = BorderStrokeSchema(blue, 3)))
            val default = looks(iconButton(type, colors = colors, shape = ShapeSchema.Rectangle))
            if (type == Type.OUTLINED) {
                assertEquals(listOf(blueColor, redColor), listOf(custom.at(20, 2), custom.at(20, 4)))
                assertNotEquals(redColor, default.at(20, 0), "it has an outline of its own")
            } else {
                assertEquals(redColor, custom.at(20, 0), "$type")
                assertEquals(redColor, default.at(20, 0), "$type")
            }
        }
    }

    @Test
    fun whileLoadingItShowsOnlyTheSpinnerAndIsDisabled() = tileScreenTest {
        mainClock.autoAdvance = false
        Type.entries.forEach { type ->
            isDisabledForReal(
                iconButton(type, icon = IconSchema("star", red, 24), loading = true, badge = badge("9"), colors = IconButtonColorsSchema(disabledContentColor = blue))
            )

            val spinner = onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo), useUnmergedTree = true)
            assertEquals(IntSize(24, 24), spinner.fetchSemanticsNode().size, "$type")
            node("badge").assertDoesNotExist()
            mainClock.advanceTimeBy(400)
            val drawn = pixels()
            assertNotNull(drawn.boundsOf(blueColor), "$type: the spinner takes the content color")
            assertNull(drawn.boundsOf(redColor), "$type: the icon is gone")
        }
    }

    @Test
    fun aDisabledButtonIgnoresTaps() = tileScreenTest {
        isDisabledForReal(iconButton(enabled = false))
    }

    @Test
    fun aBadgeSitsAtTheTopEndOfTheIconWithoutEnlargingTheButton() = tileScreenTest {
        Type.entries.forEach { type ->
            show(iconButton(type))
            val alone = node().fetchSemanticsNode().boundsInRoot

            show(iconButton(type, badge = badge("9")))
            val bounds = node().fetchSemanticsNode().boundsInRoot
            val badge = node("badge").fetchSemanticsNode().boundsInRoot

            assertEquals(alone, bounds, "$type")
            assertTrue(badge.center.x > bounds.center.x && badge.center.y < bounds.center.y, "$type: $badge over $bounds")
        }
    }

    @Test
    fun theBadgeIsAChildTileUpdateTilesReachesAndDoesNotTakeTheTap() = tileScreenTest {
        show(iconButton(badge = badge("9")))

        update("content" to "10", id = "badge")
        onNodeWithText("10", useUnmergedTree = true).assertExists()
        assertEquals("10", ((harness.screen.find(TILE) as IconButtonTileSchema).badge as BadgeTileSchema).content)

        node("badge").performTouchInput { click() }
        waitForIdle()
        assertEquals(listOf("click"), harness.ran)
    }

    @Test
    fun aTapFiresOnClick() = tileScreenTest { aTapFiresOnClickOnce { iconButton(events = it) } }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { iconButton(visibility = it) }
        followsTheBaseContract { iconButton(visibility = it, badge = badge("9")) }
    }
}
