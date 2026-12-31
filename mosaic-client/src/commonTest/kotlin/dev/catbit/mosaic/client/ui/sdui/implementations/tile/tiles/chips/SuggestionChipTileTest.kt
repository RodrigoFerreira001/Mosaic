package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips

import androidx.compose.foundation.background
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.Interaction
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.eachInteractionHasItsOwnElevation
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.isDisabledForReal
import dev.catbit.mosaic.client.test.support.labelStart
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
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
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.SuggestionChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.SuggestionChipTileSchema.Variant
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.toPersistentList
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SuggestionChipTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val redContainer = ChipColorsSchema(containerColor = red, disabledContainerColor = red)
    private val flat = ElevationSchema.Dp(0).let { ChipElevationSchema(it, it, it, it, it, it) }

    private fun chip(
        variant: Variant = Variant.DEFAULT,
        icon: IconSchema? = null,
        shape: ShapeSchema? = null,
        colors: ChipColorsSchema? = null,
        elevation: ChipElevationSchema? = null,
        border: BorderStrokeSchema? = null,
        arrangement: ArrangementSchema.Horizontal? = null,
        contentPadding: PaddingSchema? = null,
        enabled: Boolean = true,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = listOf(listener("click", EventTriggers.onClick()))
    ) = SuggestionChipTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        text = LABEL,
        icon = icon,
        enabled = enabled,
        variant = variant,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        horizontalArrangement = arrangement,
        contentPadding = contentPadding
    )

    @Test
    fun eachVariantHasItsOwnContainerUnderTheSameContentColors() = tileScreenTest {
        val expected = given { mapOf(Variant.DEFAULT to themeColor { background }, Variant.ELEVATED to themeColor { surfaceContainerLow }) }

        forEachCase(Variant.entries) { variant ->
            val shown = whenever {
                show(chip(variant, icon = plainIcon))
                colorsShown()
            }

            then {
                assertEquals(expected.getValue(variant), shown[Part.CONTAINER], "$variant")
                assertEquals(themeColor { onSurfaceVariant }, shown[Part.LABEL], "$variant")
                assertSameColor(themeColor { primary }, shown.getValue(Part.LEADING), "$variant icon")
            }
        }
    }

    @Test
    fun eachColorPaintsOnlyItsPartInEveryVariant() = tileScreenTest {
        val enabled = given { setOf(ChipState.ENABLED) }

        val disabled = given { setOf(ChipState.DISABLED) }

        val reds = given {
            listOf(
                RedColor("containerColor", ChipColorsSchema(containerColor = red), setOf(Part.CONTAINER), enabled),
                RedColor("labelColor", ChipColorsSchema(labelColor = red), setOf(Part.LABEL), enabled),
                RedColor("leadingIconContentColor", ChipColorsSchema(leadingIconContentColor = red), setOf(Part.LEADING), enabled),
                RedColor("disabledContainerColor", ChipColorsSchema(disabledContainerColor = red), setOf(Part.CONTAINER), disabled),
                RedColor("disabledLabelColor", ChipColorsSchema(disabledLabelColor = red), setOf(Part.LABEL), disabled),
                RedColor("disabledLeadingIconContentColor", ChipColorsSchema(disabledLeadingIconContentColor = red), setOf(Part.LEADING), disabled)
            )
        }

        forEachCase(Variant.entries) { variant ->
            eachColorPaintsOnlyItsPart(listOf(ChipState.ENABLED, ChipState.DISABLED), reds, { colorsShown() }, iconsOverContainer) { state, colors ->
                chip(variant, icon = plainIcon, colors = colors, enabled = state.enabled)
            }
        }
    }

    @Test
    fun theIconComesBeforeTheLabelEightDpAway() = tileScreenTest {
        forEachCase(Variant.entries) { variant ->
            given {
                show(chip(variant))
                assertEquals(16f to 16f, labelStart(LABEL) to spaceAfterLabel(LABEL), "$variant")
            }

            val drawn = whenever { looks(chip(variant, icon = IconSchema(name = "star", color = red, size = 24))) }

            then {
                assertEquals(8f + 24 + 8 to 16f, labelStart(LABEL) to spaceAfterLabel(LABEL), "$variant")
                assertTrue(assertNotNull(drawn.boundsOf(redColor))[2] < labelStart(LABEL), "$variant")
            }
        }
    }

    @Test
    fun theArrangementSetsTheGapBetweenTheIconAndTheLabelInEveryVariant() = tileScreenTest {
        val spaced = given { ArrangementSchema.Horizontal.SpacedBy(40, AlignmentSchema.Horizontal.Start) }

        forEachCase(Variant.entries) { variant ->
            given { show(chip(variant, icon = plainIcon)) }

            val default = given { labelStart(LABEL) }

            whenever { show(chip(variant, icon = plainIcon, arrangement = spaced)) }

            then { assertEquals(default + 32, labelStart(LABEL), 1f, "$variant") }
        }
    }

    @Test
    fun everyVariantTakesAShapeAndABorderThatFollowsIt() = tileScreenTest {
        forEachCase(Variant.entries) { variant ->
            theShapeAndTheBorderAreItsOwn("$variant") { shape, border -> chip(variant, colors = redContainer, elevation = flat, shape = shape, border = border) }
        }
    }

    @Test
    fun withoutABorderOnlyTheDefaultVariantIsOutlined() = tileScreenTest {
        forEachCase(Variant.entries.flatMap { variant -> listOf(variant to true, variant to false) }) { (variant, enabled) ->
            val outlined = whenever { isOutlined(chip(variant, shape = ShapeSchema.Rectangle, colors = redContainer, enabled = enabled)) }

            then { assertEquals(variant == Variant.DEFAULT, outlined) }
        }

        case("the outline fades while disabled") {
            val enabled = given { looks(chip(shape = ShapeSchema.Rectangle)).at(40, 0) }

            val disabled = whenever { looks(chip(shape = ShapeSchema.Rectangle, enabled = false)).at(40, 0) }

            then { assertNotEquals(enabled, disabled) }
        }
    }

    @Test
    fun theContentPaddingReplacesTheDefaultOfEveryVariant() = tileScreenTest {
        forEachCase(Variant.entries) { variant ->
            theContentPaddingIsTheSpaceAroundTheContent("$variant") { chip(variant, contentPadding = it) }
        }
    }

    @Test
    fun eachStateHasItsOwnElevationInEveryVariant() = tileScreenTest {
        val raised = given { ChipElevationSchema(disabledElevation = ElevationSchema.Dp(12)) }

        forEachCase(Variant.entries) { variant ->
            eachInteractionHasItsOwnElevation {
                chip(variant, elevation = ChipElevationSchema(it[Interaction.NONE], it[Interaction.PRESSED], it[Interaction.FOCUSED], it[Interaction.HOVERED]))
            }

            case("disabled") {
                val shadow = whenever { shadowOf(chip(variant, elevation = raised, enabled = false)) }

                then { assertTrue(shadow > shadowOf(chip(variant, elevation = raised))) }
            }
        }
    }

    @Test
    fun anElevationLeftOutFollowsTheRestingOneOnlyInTheDefaultVariant() = tileScreenTest {
        val raised = given { ChipElevationSchema(elevation = ElevationSchema.Dp(12)) }

        forEachCase(listOf(Interaction.PRESSED, Interaction.FOCUSED, Interaction.HOVERED)) { interaction ->
            val results = whenever {
                mapOf(
                    "$interaction, flat without an elevation" to shadowOf(chip(), interaction),
                    "$interaction, default" to shadowOf(chip(elevation = raised), interaction),
                    "$interaction, elevated" to shadowOf(chip(Variant.ELEVATED, elevation = raised), interaction)
                )
            }

            then {
                assertEquals(
                    mapOf(
                        "$interaction, flat without an elevation" to 0,
                        "$interaction, default" to shadowOf(chip(elevation = raised)),
                        "$interaction, elevated" to shadowOf(chip(Variant.ELEVATED), interaction)
                    ),
                    results
                )
            }
        }

        then {
            assertEquals(shadowOf(chip(elevation = raised)), shadowOf(chip(elevation = raised, enabled = false)), "disabled, default")
            assertEquals(0, shadowOf(chip(Variant.ELEVATED, elevation = raised, enabled = false)), "disabled, elevated")
            assertTrue(shadowOf(chip(Variant.ELEVATED)) > 0)
        }
    }

    @Test
    fun aFingerDraggedOverItDoesNotBringUpTheDraggedElevation() = tileScreenTest {
        val results = whenever {
            listOf(
                shadowWhileDragged(chip(elevation = ChipElevationSchema(draggedElevation = ElevationSchema.Dp(12)))),
                shadowWhileDragged(chip(elevation = ChipElevationSchema(pressedElevation = ElevationSchema.Dp(12)))) > 0
            )
        }

        then { assertEquals(listOf(0, true), results) }
    }

    @Test
    fun aDisabledChipIgnoresTaps() = tileScreenTest {
        forEachCase(Variant.entries) { variant ->
            isDisabledForReal(chip(variant, enabled = false))
        }
    }

    @Test
    fun aTapAnywhereOnItFiresOnClick() = tileScreenTest {
        forEachCase(Variant.entries) { variant ->
            aTapAnywhereFiresOnClickOnce { chip(variant, icon = plainIcon, events = it) }
        }
    }

    @Test
    fun updateTilesChangesItsLabelAndDisablesIt() = tileScreenTest {
        given { show(chip()) }

        whenever { update("text" to "Downtown", "enabled" to false) }

        then {
            onNodeWithText("Downtown", useUnmergedTree = true).assertExists()
            node().assertIsNotEnabled()
        }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsTheDefaultVariant() = tileScreenTest {
        val json = given {
            """{"type":"SuggestionChip","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","text":"$LABEL","enabled":true}"""
        }

        val (plain, other) = given { looks(chip()) to looks(chip(Variant.ELEVATED)) }

        val decoded = whenever { looks(MosaicSerializer().decodeFromString(PolymorphicSerializer(TileSchema::class), json)) }

        then {
            assertTrue(plain.sameAs(decoded))
            assertFalse(other.sameAs(decoded))
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { chip(visibility = it) }
    }
}
