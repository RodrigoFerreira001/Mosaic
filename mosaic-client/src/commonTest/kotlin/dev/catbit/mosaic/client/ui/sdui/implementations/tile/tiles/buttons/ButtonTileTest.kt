package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons

import androidx.compose.foundation.background
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.IntSize
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.Interaction
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.aTapFiresOnClickOnce
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.container
import dev.catbit.mosaic.client.test.support.corner
import dev.catbit.mosaic.client.test.support.eachInteractionHasItsOwnElevation
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.isDisabledForReal
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.labelStart
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.shadowOf
import dev.catbit.mosaic.client.test.support.spaceAfterLabel
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema.IconPosition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema.Type
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.toPersistentList
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ButtonTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    private fun button(
        type: Type = Type.FILLED,
        icon: IconSchema? = null,
        iconPosition: IconPosition = IconPosition.START,
        shape: ShapeSchema? = null,
        colors: ButtonColorsSchema? = null,
        elevation: ButtonElevationSchema? = null,
        border: BorderStrokeSchema? = null,
        contentPadding: PaddingSchema? = null,
        loading: Boolean = false,
        enabled: Boolean = true,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = listOf(listener("click", EventTriggers.onClick()))
    ) = ButtonTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        text = "Save changes",
        icon = icon,
        buttonType = type,
        shape = shape,
        loading = loading,
        enabled = enabled,
        iconPosition = iconPosition,
        colors = colors,
        elevation = elevation,
        border = border,
        contentPadding = contentPadding
    )

    @Test
    fun eachVariantHasItsOwnContainerAndContentColors() = tileScreenTest {
        val expected = given {
            mapOf(
                Type.FILLED to (themeColor { primary } to themeColor { onPrimary }),
                Type.ELEVATED to (themeColor { surfaceContainerLow } to themeColor { primary }),
                Type.FILLED_TONAL to (themeColor { secondaryContainer } to themeColor { onSecondaryContainer }),
                Type.OUTLINED to (themeColor { background } to themeColor { onSurfaceVariant }),
                Type.TEXT to (themeColor { background } to themeColor { primary })
            )
        }

        forEachCase(expected) { (type, colors) ->
            val drawn = whenever { looks(button(type)) }

            then { assertEquals(colors, drawn.container() to label("Save changes").layoutInput.style.color) }
        }
    }

    @Test
    fun aColorThatIsSetReplacesOnlyItselfInEveryVariant() = tileScreenTest {
        suspend fun TileScreen.colors(type: Type, colors: ButtonColorsSchema?) = looks(button(type, colors = colors)).container() to label("Save changes").layoutInput.style.color

        forEachCase(Type.entries) { type ->
            val (container, content) = given { colors(type, null) }

            val (withContainer, withContent) = whenever {
                listOf(ButtonColorsSchema(containerColor = red), ButtonColorsSchema(contentColor = blue)).map { colors(type, it) }
            }

            then {
                assertEquals(redColor to content, withContainer)
                assertEquals(container to blueColor, withContent)
            }
        }
    }

    @Test
    fun theDisabledColorsApplyOnlyWhileDisabledInEveryVariant() = tileScreenTest {
        val colors = given { ButtonColorsSchema(disabledContainerColor = red, disabledContentColor = blue) }

        forEachCase(Type.entries.flatMap { type -> listOf(type to false, type to true) }) { (type, enabled) ->
            val shown = whenever { looks(button(type, colors = colors, enabled = enabled)) }

            then { assertEquals(!enabled to !enabled, (shown.container() == redColor) to (label("Save changes").layoutInput.style.color == blueColor)) }
        }
    }

    @Test
    fun withoutAnIconTheLabelHasTheSameSpaceOnBothSides() = tileScreenTest {
        whenever { show(button()) }

        then { assertEquals(labelStart("Save changes"), spaceAfterLabel("Save changes"), 1f) }
    }

    @Test
    fun anIconAtTheStartSitsEightDpBeforeTheLabel() = tileScreenTest {
        val icon = given { IconSchema(name = "star", color = red, size = 24) }
        val padding = given { show(button()).let { labelStart("Save changes") } }

        val start = whenever { looks(button(icon = icon)) }

        then {
            assertEquals(padding + 24 + 8, labelStart("Save changes"), 1f)
            assertEquals(padding, spaceAfterLabel("Save changes"), 1f)
            assertTrue(assertNotNull(start.boundsOf(redColor))[2] < labelStart("Save changes"))
        }
    }

    @Test
    fun anIconAtTheEndSitsEightDpAfterTheLabel() = tileScreenTest {
        val icon = given { IconSchema(name = "star", color = red, size = 24) }
        val padding = given { show(button()).let { labelStart("Save changes") } }

        val end = whenever { looks(button(icon = icon, iconPosition = IconPosition.END)) }

        then {
            assertEquals(padding, labelStart("Save changes"), 1f)
            assertEquals(padding + 24 + 8, spaceAfterLabel("Save changes"), 1f)
            assertTrue(assertNotNull(end.boundsOf(redColor))[0] > end.width - spaceAfterLabel("Save changes"))
        }
    }

    @Test
    fun everyVariantTakesAShapeAndIsFullyRoundedWithoutOne() = tileScreenTest {
        val colors = given { ButtonColorsSchema(containerColor = red) }

        forEachCase(Type.entries) { type ->
            val default = given { looks(button(type, colors = colors)) }

            given {
                assertTrue(default.corner() > 8, "$type is fully rounded")
                assertEquals(0, looks(button(type, colors = colors, shape = ShapeSchema.Rectangle)).corner(), "$type")
            }

            val medium = whenever { looks(button(type, colors = colors, shape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM))).corner() }

            then { assertTrue(medium in 1 until default.corner(), "$type: medium starts at $medium") }
        }
    }

    @Test
    fun theBorderFollowsTheShapeInEveryVariantAndReplacesTheOutline() = tileScreenTest {
        val cut = given { ShapeSchema.CutCornerRectangle(RadiusSchema(12, 12, 12, 12)) }

        forEachCase(Type.entries) { type ->
            val drawn = whenever { looks(button(type, shape = cut, colors = ButtonColorsSchema(containerColor = red), border = BorderStrokeSchema(blue, 2))) }

            then {
                assertEquals(blueColor, drawn.at(drawn.width / 2, 0), "$type")
                assertEquals(blueColor, drawn.at(drawn.width / 2, 1), "$type")
                assertEquals(redColor, drawn.at(drawn.width / 2, 3), "$type")
                assertEquals(themeColor { background }, drawn.at(0, 0), "$type: the corner is cut off")
            }
        }

        forEachCase(Type.entries) { type ->
            val drawn = whenever { looks(button(type, shape = ShapeSchema.Rectangle, colors = ButtonColorsSchema(containerColor = red))) }

            then { assertEquals(type == Type.OUTLINED, drawn.at(drawn.width / 2, 0) != redColor, "$type: only the outlined one has an outline") }
        }
    }

    @Test
    fun eachVariantHasItsOwnContentPadding() = tileScreenTest {
        forEachCase(mapOf(Type.FILLED to 24f, Type.ELEVATED to 24f, Type.FILLED_TONAL to 24f, Type.OUTLINED to 24f, Type.TEXT to 12f)) { (type, start) ->
            whenever { show(button(type)) }

            then { assertEquals(start, labelStart("Save changes"), 1f, "$type") }
        }
    }

    @Test
    fun theContentPaddingReplacesTheDefaultOfEveryVariant() = tileScreenTest {
        forEachCase(Type.entries) { type ->
            given { show(button(type, contentPadding = PaddingSchema(top = 30, end = 50, bottom = 40, start = 5))) }

            val label = whenever { onNodeWithText("Save changes", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot }

            then {
                val tile = node().fetchSemanticsNode().boundsInRoot
                assertEquals(5f, labelStart("Save changes"), 1f, "$type start")
                assertEquals(50f, spaceAfterLabel("Save changes"), 1f, "$type end")
                assertEquals(30f, label.top - tile.top, 1f, "$type top")
                assertEquals(40f, tile.bottom - label.bottom, 1f, "$type bottom")
            }
        }
    }

    @Test
    fun eachStateHasItsOwnElevationInEveryVariant() = tileScreenTest {
        val raised = given { ButtonElevationSchema(disabledElevation = ElevationSchema.Dp(12)) }

        forEachCase(Type.entries) { type ->
            eachInteractionHasItsOwnElevation {
                button(type, elevation = ButtonElevationSchema(it[Interaction.NONE], it[Interaction.PRESSED], it[Interaction.FOCUSED], it[Interaction.HOVERED]))
            }

            case("disabled") {
                val shadow = whenever { shadowOf(button(type, elevation = raised, enabled = false)) }

                then { assertTrue(shadow > shadowOf(button(type, elevation = raised))) }
            }
        }
    }

    @Test
    fun anElevationLeftOutKeepsTheDefaultOfItsVariant() = tileScreenTest {
        val onlyDisabled = given { ButtonElevationSchema(disabledElevation = ElevationSchema.Dp(0)) }

        forEachCase(Type.entries) { type ->
            forEachCase(Interaction.entries) { interaction ->
                val result = whenever { shadowOf(button(type, elevation = onlyDisabled), interaction) }

                then { assertEquals(shadowOf(button(type), interaction), result, "$type, $interaction") }
            }
        }

        then {
            assertTrue(shadowOf(button(Type.ELEVATED)) > 0)
            assertEquals(0, shadowOf(button(Type.FILLED)))
        }
    }

    @Test
    fun whileLoadingItShowsOnlyTheSpinnerAndIsDisabled() = tileScreenTest {
        val spinner = given { SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo) }

        given { mainClock.autoAdvance = false }

        forEachCase(Type.entries) { type ->
            case("a tap") {
                isDisabledForReal(
                    button(type, loading = true, icon = IconSchema("star", red, 24), colors = ButtonColorsSchema(disabledContentColor = blue))
                )
            }

            case("what it shows") {
                val drawn = whenever {
                    mainClock.advanceTimeBy(400)
                    pixels()
                }

                then {
                    onAllNodesWithText("Save changes", useUnmergedTree = true).assertCountEquals(0)
                    assertEquals(IntSize(24, 24), onNode(spinner, useUnmergedTree = true).fetchSemanticsNode().size)
                    assertNotNull(drawn.boundsOf(blueColor), "the spinner takes the content color")
                    assertNull(drawn.boundsOf(redColor), "the icon is gone")
                }
            }
        }
    }

    @Test
    fun aDisabledButtonIgnoresTaps() = tileScreenTest {
        isDisabledForReal(button(enabled = false))
    }

    @Test
    fun updateTilesTakesItInAndOutOfLoading() = tileScreenTest {
        given {
            mainClock.autoAdvance = false
            show(button())
            update("loading" to true)
            mainClock.advanceTimeBy(100)
            node().assertIsNotEnabled()
        }

        whenever {
            update("loading" to false, "text" to "Saved")
            mainClock.advanceTimeBy(100)
        }

        then {
            node().assertIsEnabled()
            onNodeWithText("Saved", useUnmergedTree = true).assertExists()
        }
    }

    @Test
    fun aTapFiresOnClick() = tileScreenTest {
        aTapFiresOnClickOnce { button(events = it) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAFilledButton() = tileScreenTest {
        val json = given {
            """{"type":"Button","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","text":"Save changes"}"""
        }

        val decoded = whenever { MosaicSerializer().decodeFromString(PolymorphicSerializer(TileSchema::class), json) }

        then { assertEquals(themeColor { primary }, looks(decoded).container()) }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { button(visibility = it) }
    }
}
