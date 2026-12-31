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
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
        val expected = given {
            mapOf(
                Type.DEFAULT to (themeColor { background } to themeColor { onBackground }),
                Type.FILLED to (themeColor { primary } to themeColor { onPrimary }),
                Type.FILLED_TONAL to (themeColor { secondaryContainer } to themeColor { onSecondaryContainer }),
                Type.OUTLINED to (themeColor { background } to themeColor { onBackground })
            )
        }

        forEachCase(Type.entries) { type ->
            val (container, content) = given { expected.getValue(type) }

            val drawn = whenever { looks(iconButton(type)) }

            then {
                assertEquals(container, drawn.container(), "$type container")
                assertNotNull(drawn.boundsOf(content), "$type content")
            }
        }
    }

    @Test
    fun aColorThatIsSetReplacesOnlyItselfInEveryVariant() = tileScreenTest {
        forEachCase(Type.entries) { type ->
            val default = given { looks(iconButton(type)).container() }
            val container = given { looks(iconButton(type, colors = IconButtonColorsSchema(containerColor = red))) }

            given {
                assertEquals(redColor, container.container(), "$type")
                assertNull(container.boundsOf(blueColor), "$type")
            }

            val content = whenever { looks(iconButton(type, colors = IconButtonColorsSchema(contentColor = blue))) }

            then {
                assertEquals(default, content.container(), "$type")
                assertNotNull(content.boundsOf(blueColor), "$type")
            }
        }
    }

    @Test
    fun theDisabledColorsApplyOnlyWhileDisabledInEveryVariant() = tileScreenTest {
        val colors = given { IconButtonColorsSchema(disabledContainerColor = red, disabledContentColor = blue) }

        forEachCase(Type.entries) { type ->
            val disabled = given { looks(iconButton(type, colors = colors, enabled = false)) }

            given {
                assertEquals(redColor, disabled.container(), "$type")
                assertNotNull(disabled.boundsOf(blueColor), "$type")
            }

            val enabled = whenever { looks(iconButton(type, colors = colors)) }

            then {
                assertNotEquals(redColor, enabled.container(), "$type")
                assertNull(enabled.boundsOf(blueColor), "$type")
            }
        }
    }

    @Test
    fun theIconKeepsItsOwnColorAndSize() = tileScreenTest {
        val (small, large) = whenever { listOf(16, 32).map { looks(iconButton(icon = IconSchema("star", red, it))).boundsOf(redColor) } }

        then {
            fun width(bounds: List<Int>?) = assertNotNull(bounds).let { it[2] - it[0] }
            assertTrue(width(large) > width(small) * 3 / 2, "$small, $large")
        }
    }

    @Test
    fun everyVariantTakesAShapeAndIsRoundWithoutOne() = tileScreenTest {
        val colors = given { IconButtonColorsSchema(containerColor = red) }

        forEachCase(Type.entries) { type ->
            val (default, rectangle) = whenever { listOf(null, ShapeSchema.Rectangle).map { looks(iconButton(type, colors = colors, shape = it)).corner() } }

            then {
                assertTrue(default > 8, "$default")
                assertEquals(0, rectangle)
            }
        }
    }

    @Test
    fun theBorderReplacesTheOutlineOfTheOutlinedVariant() = tileScreenTest {
        val outlined = given { iconButton(Type.OUTLINED, colors = IconButtonColorsSchema(containerColor = red), shape = ShapeSchema.Rectangle) }

        given { assertNotEquals(redColor, looks(outlined).at(20, 0), "it has an outline of its own") }

        val bordered = whenever { looks(outlined.copy(border = BorderStrokeSchema(blue, 3))) }

        then { assertEquals(listOf(blueColor, redColor), listOf(bordered.at(20, 2), bordered.at(20, 4))) }
    }

    @Test
    fun theOtherVariantsHaveNoOutlineAndTakeNoBorder() = tileScreenTest {
        forEachCase((Type.entries - Type.OUTLINED)) { type ->
            forEachCase(listOf(null, BorderStrokeSchema(blue, 3))) { border ->
                val shown = whenever {
                    looks(iconButton(type, colors = IconButtonColorsSchema(containerColor = red), shape = ShapeSchema.Rectangle, border = border))
                }

                then { assertEquals(redColor, shown.at(20, 0), "$type with $border") }
            }
        }
    }

    @Test
    fun whileLoadingItShowsOnlyTheSpinnerAndIsDisabled() = tileScreenTest {
        val spinner = given { SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo) }

        given { mainClock.autoAdvance = false }

        forEachCase(Type.entries) { type ->
            case("a tap") {
                isDisabledForReal(
                    iconButton(type, icon = IconSchema("star", red, 24), loading = true, badge = badge("9"), colors = IconButtonColorsSchema(disabledContentColor = blue))
                )
            }

            case("what it shows") {
                val drawn = whenever {
                    mainClock.advanceTimeBy(400)
                    pixels()
                }

                then {
                    node("badge").assertDoesNotExist()
                    assertEquals(IntSize(24, 24), onNode(spinner, useUnmergedTree = true).fetchSemanticsNode().size)
                    assertNotNull(drawn.boundsOf(blueColor), "the spinner takes the content color")
                    assertNull(drawn.boundsOf(redColor), "the icon is gone")
                }
            }
        }
    }

    @Test
    fun aDisabledButtonIgnoresTaps() = tileScreenTest {
        isDisabledForReal(iconButton(enabled = false))
    }

    @Test
    fun aBadgeSitsAtTheTopEndOfTheIconWithoutEnlargingTheButton() = tileScreenTest {
        forEachCase(Type.entries) { type ->
            given { show(iconButton(type)) }

            val alone = given { node().fetchSemanticsNode().boundsInRoot }

            given { show(iconButton(type, badge = badge("9"))) }

            val bounds = whenever { node().fetchSemanticsNode().boundsInRoot }

            then {
                val badge = node("badge").fetchSemanticsNode().boundsInRoot
                assertEquals(alone, bounds, "$type")
                assertTrue(badge.center.x > bounds.center.x && badge.center.y < bounds.center.y, "$type: $badge over $bounds")
            }
        }
    }

    @Test
    fun theBadgeIsAChildTileUpdateTilesReachesAndDoesNotTakeTheTap() = tileScreenTest {
        given {
            show(iconButton(badge = badge("9")))
            update("content" to "10", id = "badge")
            onNodeWithText("10", useUnmergedTree = true).assertExists()
            assertEquals("10", ((harness.screen.find(TILE) as IconButtonTileSchema).badge as BadgeTileSchema).content)
        }

        whenever {
            node("badge").performTouchInput { click() }
            waitForIdle()
        }

        then { assertEquals(listOf("click"), harness.ran) }
    }

    @Test
    fun aTapFiresOnClick() = tileScreenTest {
        aTapFiresOnClickOnce { iconButton(events = it) }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        case("without a badge") { followsTheBaseContract { iconButton(visibility = it) } }
        case("with a badge") { followsTheBaseContract { iconButton(visibility = it, badge = badge("9")) } }
    }
}
