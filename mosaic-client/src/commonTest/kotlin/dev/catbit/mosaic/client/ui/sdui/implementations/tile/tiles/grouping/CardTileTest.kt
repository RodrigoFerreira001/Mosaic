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
import kotlin.test.assertTrue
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

    private suspend fun eachKind(block: suspend (Kind) -> Unit) = Kind.entries.forEach { block(it) }

    /** The color of the text a card gives its content. */
    private fun TileScreen.contentColor() = textLayout("text").layoutInput.style.color

    @Test
    fun itIsAContainer() = tileScreenTest { eachKind { kind -> isAContainer { card(it, kind) } } }

    @Test
    fun itStacksItsChildrenInAColumn() = tileScreenTest {
        eachKind { kind ->
            val weighted = block("i1", 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Fixed(10), SizeSchema.Behavior.Vertical.Weight(1f)))
            val atTheEnd = block("i2", 20, 20, style = fixedStyle(20, 20).copy(align = AlignmentSchema.Horizontal.End))
            show(card(Base(listOf(square("i0", 20), weighted, atTheEnd)), kind))
            assertEquals(listOf("0,0 20x20", "0,20 10x60", "80,80 20x20"), List(3) { place("i$it") }, "$kind")
        }
    }

    @Test
    fun eachKindHasItsOwnColors() = tileScreenTest {
        val containers = mapOf(
            Kind.DEFAULT to themeColor { surfaceContainerHighest },
            Kind.ELEVATED to themeColor { surfaceContainerLow },
            Kind.OUTLINED to themeColor { surface }
        )
        eachKind { kind ->
            assertEquals(containers[kind], looks(card(Base(listOf(text("text", "x"))), kind)).at(50, 50), "$kind")
            assertEquals(themeColor { onSurface }, contentColor(), "$kind")
        }
    }

    @Test
    fun aColorThatIsSetReplacesOnlyItselfWhileItsStateLasts() = tileScreenTest {
        eachKind { kind ->
            listOf(true, false).forEach { enabled ->
                suspend fun colors(colors: CardColorsSchema?) =
                    looks(card(Base(listOf(text("text", "x")), listOf(onClick)), kind).copy(enabled = enabled, colors = colors)).at(50, 50) to contentColor()

                val (container, content) = colors(null)
                val name = "$kind, enabled: $enabled"
                assertEquals((if (enabled) redColor else container) to content, colors(CardColorsSchema(containerColor = red)), "$name: container")
                assertEquals(container to (if (enabled) blueColor else content), colors(CardColorsSchema(contentColor = blue)), "$name: content")
                assertEquals((if (enabled) container else redColor) to content, colors(CardColorsSchema(disabledContainerColor = red)), "$name: disabled container")
                assertEquals(container to (if (enabled) content else blueColor), colors(CardColorsSchema(disabledContentColor = blue)), "$name: disabled content")
            }
        }
    }

    @Test
    fun aCardWithoutEventsIsNeverDisabled() = tileScreenTest {
        eachKind { kind ->
            assertNotEquals(redColor, looks(card(kind = kind).copy(enabled = false, colors = CardColorsSchema(disabledContainerColor = red))).at(50, 50), "$kind")
        }
    }

    @Test
    fun theShapeCutsTheCard() = tileScreenTest {
        eachKind { kind ->
            fun shaped(shape: ShapeSchema?) = card(kind = kind).copy(shape = shape, colors = CardColorsSchema(containerColor = red), border = BorderStrokeSchema(red, 1))
            assertTrue(looks(shaped(null)).at(0, 0) != redColor, "$kind is rounded by default")
            assertEquals(redColor, looks(shaped(ShapeSchema.Rectangle)).at(0, 0), "$kind")
            assertNotEquals(redColor, looks(shaped(ShapeSchema.Circle)).at(12, 12), "$kind")
        }
    }

    @Test
    fun theBorderReplacesTheOutlineAndTheElevatedCardHasNone() = tileScreenTest {
        eachKind { kind ->
            listOf(Base(emptyList()), Base(emptyList(), listOf(onClick)), Base(emptyList(), listOf(onLongPress))).forEach { base ->
                val square = card(base, kind).copy(shape = ShapeSchema.Rectangle, colors = CardColorsSchema(containerColor = red))
                val plain = looks(square)
                assertEquals(kind != Kind.OUTLINED, plain.at(50, 0) == redColor, "$kind: only the outlined one has an outline")
                val bordered = looks(square.copy(border = BorderStrokeSchema(blue, 3)))
                val expected = if (kind == Kind.ELEVATED) redColor else blueColor
                assertEquals(listOf(expected, expected, redColor), listOf(0, 2, 3).map { bordered.at(50, it) }, "$kind")
            }
        }
    }

    @Test
    fun theOutlineFadesOnlyInACardThatCanBeClicked() = tileScreenTest {
        suspend fun outline(events: List<EventSchema>, enabled: Boolean?) = looks(card(Base(emptyList(), events), Kind.OUTLINED).copy(shape = ShapeSchema.Rectangle, enabled = enabled)).at(50, 0)
        assertEquals(themeColor { outlineVariant }, outline(listOf(onClick), null))
        assertNotEquals(themeColor { outlineVariant }, outline(listOf(onClick), false))
    }

    @Test
    fun theElevationOfEachInteractionIsUsedDuringIt() = tileScreenTest {
        eachKind { kind ->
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
        eachKind { kind ->
            fun raised(default: Int, disabled: Int, enabled: Boolean, events: List<EventSchema> = listOf(onClick)) = card(Base(emptyList(), events), kind)
                .copy(enabled = enabled, elevation = CardElevationSchema(defaultElevation = ElevationSchema.Dp(default), disabledElevation = ElevationSchema.Dp(disabled)))

            assertTrue(shadowOf(raised(0, 12, enabled = false)) > 0, "$kind, disabled")
            assertEquals(0, shadowOf(raised(12, 0, enabled = false)), "$kind, disabled")
            assertEquals(0, shadowOf(raised(0, 12, enabled = true)), "$kind, enabled")
            assertTrue(shadowOf(raised(12, 0, enabled = false, events = emptyList())) > 0, "$kind, without events")
        }
    }

    @Test
    fun onlyTheElevatedCardIsRaisedByDefault() = tileScreenTest {
        eachKind { kind -> assertEquals(kind == Kind.ELEVATED, shadowOf(card(kind = kind)) > 0, "$kind") }
    }

    @Test
    fun aDisabledCardIsAnnouncedAsSuchAndFiresNothing() = tileScreenTest {
        eachKind { kind ->
            listOf(listOf(onClick), listOf(onLongPress), listOf(onClick, onLongPress)).forEach { events ->
                isDisabledForReal(card(Base(emptyList(), events), kind).copy(enabled = false))
                node().performTouchInput { longClick() }
                waitForIdle()
                assertEquals(emptyList(), harness.ran, "$kind with ${events.map { it.id }}")
            }
        }
    }
}
