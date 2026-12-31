package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.test.click
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.Interaction
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.eachInteractionHasItsOwnElevation
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.isDisabledForReal
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.shadowOf
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CardTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CardTileSchema.Kind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlinx.collections.immutable.toPersistentList

class CardTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val onClick = listener("click", EventTriggers.onClick())
    private val onLongPress = listener("long", EventTriggers.onLongPress())

    private fun card(base: Base = Base(emptyList()), kind: Kind = Kind.DEFAULT) = CardTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, visibility = base.visibility, kind = kind
    )

    /** Runs [block] with a card that is not clickable, one with a tap and one with a long press, which are composed differently. */
    private fun redSquare(base: Base, kind: Kind) = card(base, kind).copy(shape = ShapeSchema.Rectangle, colors = CardColorsSchema(containerColor = red))

    /** The colors of the container and of the content of a card with an event. */
    private suspend fun TileScreen.colorsOf(kind: Kind, enabled: Boolean, colors: CardColorsSchema?) =
        looks(card(Base(listOf(text("text", "x")), listOf(onClick)), kind).copy(enabled = enabled, colors = colors)).at(50, 50) to contentColor()

    /** The color of the text a card gives its content. */
    private fun TileScreen.contentColor() = textLayout("text").layoutInput.style.color

    private val clickabilities = listOf(Base(emptyList()), Base(emptyList(), listOf(onClick)), Base(emptyList(), listOf(onLongPress)))

    @Test
    fun itIsAContainer() = tileScreenTest { forEachCase(Kind.entries) { kind -> isAContainer { card(it, kind) } } }

    @Test
    fun itStacksItsChildrenInAColumn() = tileScreenTest {
        val weighted = given { block("i1", 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Fixed(10), SizeSchema.Behavior.Vertical.Weight(1f))) }

        val atTheEnd = given { block("i2", 20, 20, style = fixedStyle(20, 20).copy(align = AlignmentSchema.Horizontal.End)) }

        forEachCase(Kind.entries) { kind ->
            whenever { show(card(Base(listOf(square("i0", 20), weighted, atTheEnd)), kind)) }

            then { assertEquals(listOf("0,0 20x20", "0,20 10x60", "80,80 20x20"), List(3) { place("i$it") }) }
        }
    }

    @Test
    fun eachKindHasItsOwnColors() = tileScreenTest {
        val containers = given {
            mapOf(
                Kind.DEFAULT to themeColor { surfaceContainerHighest },
                Kind.ELEVATED to themeColor { surfaceContainerLow },
                Kind.OUTLINED to themeColor { surface }
            )
        }

        forEachCase(containers) { (kind, container) ->
            val drawn = whenever { looks(card(Base(listOf(text("text", "x"))), kind)) }

            then {
                assertEquals(container, drawn.at(50, 50))
                assertEquals(themeColor { onSurface }, contentColor())
            }
        }
    }

    @Test
    fun anEnabledCardTakesOnlyTheEnabledColors() = tileScreenTest {
        forEachCase(Kind.entries) { kind ->
            val (container, content) = given { colorsOf(kind, enabled = true, colors = null) }

            val shown = whenever {
                listOf(
                    CardColorsSchema(containerColor = red),
                    CardColorsSchema(contentColor = blue),
                    CardColorsSchema(disabledContainerColor = red, disabledContentColor = blue)
                ).map { colorsOf(kind, enabled = true, colors = it) }
            }

            then { assertEquals(listOf(redColor to content, container to blueColor, container to content), shown) }
        }
    }

    @Test
    fun aDisabledCardTakesOnlyTheDisabledColors() = tileScreenTest {
        forEachCase(Kind.entries) { kind ->
            val (container, content) = given { colorsOf(kind, enabled = false, colors = null) }

            val shown = whenever {
                listOf(
                    CardColorsSchema(disabledContainerColor = red),
                    CardColorsSchema(disabledContentColor = blue),
                    CardColorsSchema(containerColor = red, contentColor = blue)
                ).map { colorsOf(kind, enabled = false, colors = it) }
            }

            then { assertEquals(listOf(redColor to content, container to blueColor, container to content), shown) }
        }
    }

    @Test
    fun aCardWithoutEventsIsNeverDisabled() = tileScreenTest {
        forEachCase(Kind.entries) { kind ->
            val drawn = whenever { looks(card(kind = kind).copy(enabled = false, colors = CardColorsSchema(disabledContainerColor = red))) }

            then { assertNotEquals(redColor, drawn.at(50, 50)) }
        }
    }

    @Test
    fun theShapeCutsTheCard() = tileScreenTest {
        forEachCase(Kind.entries) { kind ->
            val (default, rectangle, circle) = whenever {
                listOf(null, ShapeSchema.Rectangle, ShapeSchema.Circle).map {
                    looks(card(kind = kind).copy(shape = it, colors = CardColorsSchema(containerColor = red), border = BorderStrokeSchema(red, 1)))
                }
            }

            then {
                assertNotEquals(redColor, default.at(0, 0), "rounded by default")
                assertEquals(redColor, rectangle.at(0, 0))
                assertNotEquals(redColor, circle.at(12, 12))
            }
        }
    }

    @Test
    fun onlyTheOutlinedCardHasAnOutlineOfItsOwn() = tileScreenTest {
        forEachCase(clickabilities) { base ->
            val outlined = whenever { Kind.entries.filter { looks(redSquare(base, it)).at(50, 0) != redColor } }

            then { assertEquals(listOf(Kind.OUTLINED), outlined) }
        }
    }

    @Test
    fun theBorderIsDrawnOnEveryCardButTheElevatedOne() = tileScreenTest {
        val sides = given { mapOf(Kind.DEFAULT to blueColor, Kind.OUTLINED to blueColor, Kind.ELEVATED to redColor) }

        forEachCase(clickabilities) { base ->
            forEachCase(sides) { (kind, side) ->
                val bordered = whenever { looks(redSquare(base, kind).copy(border = BorderStrokeSchema(blue, 3))) }

                then { assertEquals(listOf(side, side, redColor), listOf(0, 2, 3).map { bordered.at(50, it) }) }
            }
        }
    }

    @Test
    fun theOutlineFadesOnlyInACardThatCanBeClicked() = tileScreenTest {
        val (enabled, disabled) = whenever {
            listOf(null, false).map { looks(card(Base(emptyList(), listOf(onClick)), Kind.OUTLINED).copy(shape = ShapeSchema.Rectangle, enabled = it)).at(50, 0) }
        }

        then {
            assertEquals(themeColor { outlineVariant }, enabled)
            assertNotEquals(themeColor { outlineVariant }, disabled)
        }
    }

    @Test
    fun theElevationOfEachInteractionIsUsedDuringIt() = tileScreenTest {
        forEachCase(Kind.entries) { kind ->
            eachInteractionHasItsOwnElevation { elevations ->
                card(Base(emptyList(), listOf(onClick)), kind).copy(
                    elevation = CardElevationSchema(
                        defaultElevation = elevations[Interaction.NONE], pressedElevation = elevations[Interaction.PRESSED],
                        focusedElevation = elevations[Interaction.FOCUSED], hoveredElevation = elevations[Interaction.HOVERED]
                    )
                )
            }
        }
    }

    @Test
    fun theDisabledElevationIsUsedWhileDisabledAndTheDefaultByAPlainCard() = tileScreenTest {
        forEachCase(Kind.entries) { kind ->
            suspend fun TileScreen.shadow(default: Int, disabled: Int, enabled: Boolean, events: List<EventSchema> = listOf(onClick)) = shadowOf(
                card(Base(emptyList(), events), kind)
                    .copy(enabled = enabled, elevation = CardElevationSchema(defaultElevation = ElevationSchema.Dp(default), disabledElevation = ElevationSchema.Dp(disabled)))
            )

            val raised = whenever {
                mapOf(
                    "disabled, by the disabled one" to (shadow(0, 12, enabled = false) > 0),
                    "disabled, by the default one" to (shadow(12, 0, enabled = false) > 0),
                    "enabled, by the disabled one" to (shadow(0, 12, enabled = true) > 0),
                    "without events, by the default one" to (shadow(12, 0, enabled = false, events = emptyList()) > 0)
                )
            }

            then { assertEquals(setOf("disabled, by the disabled one", "without events, by the default one"), raised.filterValues { it }.keys) }
        }
    }

    @Test
    fun onlyTheElevatedCardIsRaisedByDefault() = tileScreenTest {
        val raised = whenever { Kind.entries.filter { shadowOf(card(kind = it)) > 0 } }

        then { assertEquals(listOf(Kind.ELEVATED), raised) }
    }

    @Test
    fun aDisabledCardIsAnnouncedAsSuchAndFiresNothing() = tileScreenTest {
        forEachCase(Kind.entries) { kind ->
            forEachCase(listOf(listOf(onClick), listOf(onLongPress), listOf(onClick, onLongPress))) { events ->
                case("a tap") { isDisabledForReal(card(Base(emptyList(), events), kind).copy(enabled = false)) }

                case("a long press") {
                    whenever {
                        node().performTouchInput { longClick() }
                        waitForIdle()
                    }

                    then { assertEquals(emptyList(), harness.ran) }
                }
            }
        }
    }
}
