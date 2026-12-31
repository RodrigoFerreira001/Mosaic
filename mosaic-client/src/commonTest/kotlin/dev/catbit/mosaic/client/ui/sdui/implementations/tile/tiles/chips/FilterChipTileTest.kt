package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips

import androidx.compose.foundation.background
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.Interaction
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.checkListeners
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.eachInteractionHasItsOwnElevation
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.isDisabledForReal
import dev.catbit.mosaic.client.test.support.labelStart
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.shadowOf
import dev.catbit.mosaic.client.test.support.spaceAfterLabel
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.FilterChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.FilterChipTileSchema.Variant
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
class FilterChipTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val redContainer = FilterChipColorsSchema(containerColor = red, disabledContainerColor = red, selectedContainerColor = red, disabledSelectedContainerColor = red)
    private val flat = ElevationSchema.Dp(0).let { SelectableChipElevationSchema(it, it, it, it, it, it) }

    private val reds = listOf(
        RedColor("containerColor", FilterChipColorsSchema(containerColor = red), setOf(Part.CONTAINER), setOf(ChipState.ENABLED)),
        RedColor("labelColor", FilterChipColorsSchema(labelColor = red), setOf(Part.LABEL), setOf(ChipState.ENABLED)),
        RedColor("iconColor", FilterChipColorsSchema(iconColor = red), setOf(Part.LEADING, Part.TRAILING), setOf(ChipState.ENABLED)),
        RedColor("disabledContainerColor", FilterChipColorsSchema(disabledContainerColor = red), setOf(Part.CONTAINER), setOf(ChipState.DISABLED)),
        RedColor("disabledLabelColor", FilterChipColorsSchema(disabledLabelColor = red), setOf(Part.LABEL), setOf(ChipState.DISABLED, ChipState.DISABLED_SELECTED)),
        RedColor("disabledLeadingIconColor", FilterChipColorsSchema(disabledLeadingIconColor = red), setOf(Part.LEADING), setOf(ChipState.DISABLED, ChipState.DISABLED_SELECTED)),
        RedColor("disabledTrailingIconColor", FilterChipColorsSchema(disabledTrailingIconColor = red), setOf(Part.TRAILING), setOf(ChipState.DISABLED, ChipState.DISABLED_SELECTED)),
        RedColor("selectedContainerColor", FilterChipColorsSchema(selectedContainerColor = red), setOf(Part.CONTAINER), setOf(ChipState.SELECTED)),
        RedColor("disabledSelectedContainerColor", FilterChipColorsSchema(disabledSelectedContainerColor = red), setOf(Part.CONTAINER), setOf(ChipState.DISABLED_SELECTED)),
        RedColor("selectedLabelColor", FilterChipColorsSchema(selectedLabelColor = red), setOf(Part.LABEL), setOf(ChipState.SELECTED)),
        RedColor("selectedLeadingIconColor", FilterChipColorsSchema(selectedLeadingIconColor = red), setOf(Part.LEADING), setOf(ChipState.SELECTED)),
        RedColor("selectedTrailingIconColor", FilterChipColorsSchema(selectedTrailingIconColor = red), setOf(Part.TRAILING), setOf(ChipState.SELECTED))
    )

    private fun chip(
        variant: Variant = Variant.DEFAULT,
        selected: Boolean = false,
        leadingIcon: IconSchema? = null,
        trailingIcon: IconSchema? = null,
        shape: ShapeSchema? = null,
        colors: FilterChipColorsSchema? = null,
        elevation: SelectableChipElevationSchema? = null,
        border: BorderStrokeSchema? = null,
        arrangement: ArrangementSchema.Horizontal? = null,
        contentPadding: PaddingSchema? = null,
        enabled: Boolean = true,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = checkListeners
    ) = FilterChipTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        text = LABEL,
        selected = selected,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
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
    fun eachVariantHasItsOwnColorsInEachSelection() = tileScreenTest {
        val containers = given { mapOf(Variant.DEFAULT to themeColor { background }, Variant.ELEVATED to themeColor { surfaceContainerLow }) }

        forEachCase(Variant.entries) { variant ->
            given { show(chip(variant, leadingIcon = plainIcon, trailingIcon = plainIcon)) }

            val unselected = given { colorsShown() }

            given {
                assertEquals(containers.getValue(variant), unselected[Part.CONTAINER], "$variant")
                assertEquals(themeColor { onSurfaceVariant }, unselected[Part.LABEL], "$variant")
                assertSameColor(themeColor { primary }, unselected.getValue(Part.LEADING), "$variant leading")
                assertSameColor(themeColor { onSurfaceVariant }, unselected.getValue(Part.TRAILING), "$variant trailing")
            }

            val selected = whenever {
                show(chip(variant, selected = true, leadingIcon = plainIcon, trailingIcon = plainIcon))
                colorsShown()
            }

            then {
                assertEquals(themeColor { secondaryContainer }, selected[Part.CONTAINER], "$variant")
                assertEquals(themeColor { onSecondaryContainer }, selected[Part.LABEL], "$variant")
                assertSameColor(themeColor { onSecondaryContainer }, selected.getValue(Part.LEADING), "$variant leading")
                assertSameColor(themeColor { onSecondaryContainer }, selected.getValue(Part.TRAILING), "$variant trailing")
            }
        }
    }

    @Test
    fun eachColorPaintsOnlyItsPartInItsStateOfTheDefaultVariant() = tileScreenTest {
        eachColorPaintsOnlyItsPart(ChipState.entries, reds, { colorsShown() }, iconsOverContainer) { state, colors ->
            chip(selected = state.selected, leadingIcon = plainIcon, trailingIcon = plainIcon, colors = colors, enabled = state.enabled)
        }
    }

    @Test
    fun eachColorPaintsOnlyItsPartInItsStateOfTheElevatedVariant() = tileScreenTest {
        eachColorPaintsOnlyItsPart(ChipState.entries, reds, { colorsShown() }, iconsOverContainer) { state, colors ->
            chip(Variant.ELEVATED, selected = state.selected, leadingIcon = plainIcon, trailingIcon = plainIcon, colors = colors, enabled = state.enabled)
        }
    }

    @Test
    fun theIconsSitAroundTheLabelEightDpAwayAndSelectingItAddsNone() = tileScreenTest {
        val icon = given { IconSchema(name = "star", color = red, size = 24) }

        forEachCase(Variant.entries.flatMap { variant -> listOf(variant to false, variant to true) }) { (variant, selected) ->
            case("without icons") {
                whenever { show(chip(variant, selected)) }

                then { assertEquals(16f to 16f, labelStart(LABEL) to spaceAfterLabel(LABEL)) }
            }

            case("a leading icon") {
                val leading = whenever { looks(chip(variant, selected, leadingIcon = icon)) }

                then {
                    assertEquals(8f + 24 + 8 to 16f, labelStart(LABEL) to spaceAfterLabel(LABEL))
                    assertTrue(assertNotNull(leading.boundsOf(redColor))[2] < labelStart(LABEL))
                }
            }

            case("a trailing icon") {
                val trailing = whenever { looks(chip(variant, selected, trailingIcon = icon)) }

                then {
                    assertEquals(16f to 8f + 24 + 8, labelStart(LABEL) to spaceAfterLabel(LABEL))
                    assertTrue(assertNotNull(trailing.boundsOf(redColor))[0] > trailing.width - spaceAfterLabel(LABEL))
                }
            }
        }
    }

    @Test
    fun theArrangementSetsTheGapBetweenTheIconAndTheLabelInEveryVariant() = tileScreenTest {
        val spaced = given { ArrangementSchema.Horizontal.SpacedBy(40, AlignmentSchema.Horizontal.Start) }

        forEachCase(Variant.entries) { variant ->
            given { show(chip(variant, leadingIcon = plainIcon)) }

            val default = given { labelStart(LABEL) }

            whenever { show(chip(variant, leadingIcon = plainIcon, arrangement = spaced)) }

            then { assertEquals(default + 32, labelStart(LABEL), 1f, "$variant") }
        }
    }

    @Test
    fun everyVariantTakesAShapeAndABorderThatFollowsItInEachSelection() = tileScreenTest {
        forEachCase(Variant.entries) { variant ->
            forEachCase(listOf(false, true)) { selected ->
                theShapeAndTheBorderAreItsOwn("$variant, selected $selected") { shape, border ->
                    chip(variant, selected, colors = redContainer, elevation = flat, shape = shape, border = border)
                }
            }
        }
    }

    @Test
    fun withoutABorderOnlyTheUnselectedDefaultVariantIsOutlined() = tileScreenTest {
        forEachCase(ChipState.entries.flatMap { state -> Variant.entries.map { it to state } }) { (variant, state) ->
            val outlined = whenever { isOutlined(chip(variant, state.selected, shape = ShapeSchema.Rectangle, colors = redContainer, enabled = state.enabled)) }

            then { assertEquals(variant == Variant.DEFAULT && !state.selected, outlined) }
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
        val raised = given { SelectableChipElevationSchema(disabledElevation = ElevationSchema.Dp(12)) }

        forEachCase(Variant.entries) { variant ->
            eachInteractionHasItsOwnElevation {
                chip(variant, elevation = SelectableChipElevationSchema(it[Interaction.NONE], it[Interaction.PRESSED], it[Interaction.FOCUSED], it[Interaction.HOVERED]))
            }

            case("disabled") {
                val shadow = whenever { shadowOf(chip(variant, elevation = raised, enabled = false)) }

                then { assertTrue(shadow > shadowOf(chip(variant, elevation = raised))) }
            }
        }
    }

    @Test
    fun theRestingElevationReachesOnlyTheDisabledStateOfTheDefaultVariant() = tileScreenTest {
        val raised = given { SelectableChipElevationSchema(elevation = ElevationSchema.Dp(12)) }

        forEachCase(Variant.entries) { variant ->
            forEachCase(listOf(Interaction.PRESSED, Interaction.FOCUSED, Interaction.HOVERED)) { interaction ->
                val result = whenever { shadowOf(chip(variant, elevation = raised), interaction) }

                then { assertEquals(shadowOf(chip(variant), interaction), result, "$variant, $interaction") }
            }
        }

        then {
            assertEquals(shadowOf(chip(elevation = raised)), shadowOf(chip(elevation = raised, enabled = false)), "disabled, default")
            assertEquals(0, shadowOf(chip(Variant.ELEVATED, elevation = raised, enabled = false)), "disabled, elevated")
            assertEquals(0, shadowOf(chip()), "default")
            assertTrue(shadowOf(chip(Variant.ELEVATED)) > 0, "elevated")
        }
    }

    @Test
    fun aFingerDraggedOverItDoesNotBringUpTheDraggedElevation() = tileScreenTest {
        val results = whenever {
            listOf(
                shadowWhileDragged(chip(elevation = SelectableChipElevationSchema(draggedElevation = ElevationSchema.Dp(12)))),
                shadowWhileDragged(chip(elevation = SelectableChipElevationSchema(pressedElevation = ElevationSchema.Dp(12)))) > 0
            )
        }

        then { assertEquals(listOf(0, true), results) }
    }

    @Test
    fun aDisabledChipIgnoresTaps() = tileScreenTest {
        forEachCase(Variant.entries) { variant ->
            case("a tap") { isDisabledForReal(chip(variant, enabled = false)) }

            then { node().assertIsNotSelected() }
        }
    }

    @Test
    fun eachTapFlipsItAndFiresTheTriggers() = tileScreenTest {
        forEachCase(Variant.entries) { variant ->
            selectsAndTellsOnEachTap({ (it as FilterChipTileSchema).selected }) { chip(variant, trailingIcon = plainIcon, events = it) }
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
    fun aPayloadWithOnlyTheRequiredFieldsLooksLikeAPlainChip() = tileScreenTest {
        val json = given {
            """{"type":"FilterChip","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","text":"$LABEL","selected":false,"enabled":true}"""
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
