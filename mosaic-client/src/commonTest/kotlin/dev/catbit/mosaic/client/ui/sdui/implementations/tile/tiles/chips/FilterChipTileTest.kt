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
        val containers = mapOf(Variant.DEFAULT to themeColor { background }, Variant.ELEVATED to themeColor { surfaceContainerLow })

        Variant.entries.forEach { variant ->
            show(chip(variant, leadingIcon = plainIcon, trailingIcon = plainIcon))
            val unselected = colorsShown()
            assertEquals(containers.getValue(variant), unselected[Part.CONTAINER], "$variant")
            assertEquals(themeColor { onSurfaceVariant }, unselected[Part.LABEL], "$variant")
            assertSameColor(themeColor { primary }, unselected.getValue(Part.LEADING), "$variant leading")
            assertSameColor(themeColor { onSurfaceVariant }, unselected.getValue(Part.TRAILING), "$variant trailing")

            show(chip(variant, selected = true, leadingIcon = plainIcon, trailingIcon = plainIcon))
            val selected = colorsShown()
            assertEquals(themeColor { secondaryContainer }, selected[Part.CONTAINER], "$variant")
            assertEquals(themeColor { onSecondaryContainer }, selected[Part.LABEL], "$variant")
            assertSameColor(themeColor { onSecondaryContainer }, selected.getValue(Part.LEADING), "$variant leading")
            assertSameColor(themeColor { onSecondaryContainer }, selected.getValue(Part.TRAILING), "$variant trailing")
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
        val icon = IconSchema(name = "star", color = red, size = 24)

        Variant.entries.forEach { variant ->
            listOf(false, true).forEach { selected ->
                show(chip(variant, selected))
                assertEquals(16f to 16f, labelStart(LABEL) to spaceAfterLabel(LABEL), "$variant, selected $selected")

                val leading = looks(chip(variant, selected, leadingIcon = icon))
                assertEquals(8f + 24 + 8 to 16f, labelStart(LABEL) to spaceAfterLabel(LABEL), "$variant, selected $selected")
                assertTrue(assertNotNull(leading.boundsOf(redColor))[2] < labelStart(LABEL), "$variant")

                val trailing = looks(chip(variant, selected, trailingIcon = icon))
                assertEquals(16f to 8f + 24 + 8, labelStart(LABEL) to spaceAfterLabel(LABEL), "$variant, selected $selected")
                assertTrue(assertNotNull(trailing.boundsOf(redColor))[0] > trailing.width - spaceAfterLabel(LABEL), "$variant")
            }
        }
    }

    @Test
    fun theArrangementSetsTheGapBetweenTheIconAndTheLabelInEveryVariant() = tileScreenTest {
        val spaced = ArrangementSchema.Horizontal.SpacedBy(40, AlignmentSchema.Horizontal.Start)

        Variant.entries.forEach { variant ->
            show(chip(variant, leadingIcon = plainIcon))
            val default = labelStart(LABEL)
            show(chip(variant, leadingIcon = plainIcon, arrangement = spaced))
            assertEquals(default + 32, labelStart(LABEL), 1f, "$variant")
        }
    }

    @Test
    fun everyVariantTakesAShapeAndABorderThatFollowsItInEachSelection() = tileScreenTest {
        Variant.entries.forEach { variant ->
            listOf(false, true).forEach { selected ->
                theShapeAndTheBorderAreItsOwn("$variant, selected $selected") { shape, border ->
                    chip(variant, selected, colors = redContainer, elevation = flat, shape = shape, border = border)
                }
            }
        }
    }

    @Test
    fun withoutABorderOnlyTheUnselectedDefaultVariantIsOutlined() = tileScreenTest {
        ChipState.entries.forEach { state ->
            Variant.entries.forEach { variant ->
                val outlined = isOutlined(chip(variant, state.selected, shape = ShapeSchema.Rectangle, colors = redContainer, enabled = state.enabled))
                assertEquals(variant == Variant.DEFAULT && !state.selected, outlined, "$variant, $state")
            }
        }
        val enabled = looks(chip(shape = ShapeSchema.Rectangle)).at(40, 0)
        assertNotEquals(enabled, looks(chip(shape = ShapeSchema.Rectangle, enabled = false)).at(40, 0), "the outline fades while disabled")
    }

    @Test
    fun theContentPaddingReplacesTheDefaultOfEveryVariant() = tileScreenTest {
        Variant.entries.forEach { variant -> theContentPaddingIsTheSpaceAroundTheContent("$variant") { chip(variant, contentPadding = it) } }
    }

    @Test
    fun eachStateHasItsOwnElevationInEveryVariant() = tileScreenTest {
        Variant.entries.forEach { variant ->
            eachInteractionHasItsOwnElevation {
                chip(variant, elevation = SelectableChipElevationSchema(it[Interaction.NONE], it[Interaction.PRESSED], it[Interaction.FOCUSED], it[Interaction.HOVERED]))
            }
            val whenDisabled = SelectableChipElevationSchema(disabledElevation = ElevationSchema.Dp(12))
            assertTrue(shadowOf(chip(variant, elevation = whenDisabled, enabled = false)) > shadowOf(chip(variant, elevation = whenDisabled)), "$variant")
        }
    }

    @Test
    fun theRestingElevationReachesOnlyTheDisabledStateOfTheDefaultVariant() = tileScreenTest {
        val raised = SelectableChipElevationSchema(elevation = ElevationSchema.Dp(12))

        Variant.entries.forEach { variant ->
            listOf(Interaction.PRESSED, Interaction.FOCUSED, Interaction.HOVERED).forEach { interaction ->
                assertEquals(shadowOf(chip(variant), interaction), shadowOf(chip(variant, elevation = raised), interaction), "$variant, $interaction")
            }
        }
        assertEquals(shadowOf(chip(elevation = raised)), shadowOf(chip(elevation = raised, enabled = false)), "disabled, default")
        assertEquals(0, shadowOf(chip(Variant.ELEVATED, elevation = raised, enabled = false)), "disabled, elevated")
        assertEquals(0, shadowOf(chip()), "default")
        assertTrue(shadowOf(chip(Variant.ELEVATED)) > 0, "elevated")
    }

    @Test
    fun aFingerDraggedOverItDoesNotBringUpTheDraggedElevation() = tileScreenTest {
        assertEquals(0, shadowWhileDragged(chip(elevation = SelectableChipElevationSchema(draggedElevation = ElevationSchema.Dp(12)))))
        assertTrue(shadowWhileDragged(chip(elevation = SelectableChipElevationSchema(pressedElevation = ElevationSchema.Dp(12)))) > 0)
    }

    @Test
    fun aDisabledChipIgnoresTaps() = tileScreenTest {
        Variant.entries.forEach { variant ->
            isDisabledForReal(chip(variant, enabled = false))
            node().assertIsNotSelected()
        }
    }

    @Test
    fun eachTapFlipsItAndFiresTheTriggers() = tileScreenTest {
        Variant.entries.forEach { variant ->
            selectsAndTellsOnEachTap({ (it as FilterChipTileSchema).selected }) { chip(variant, trailingIcon = plainIcon, events = it) }
        }
    }

    @Test
    fun updateTilesChangesItsLabelAndDisablesIt() = tileScreenTest {
        show(chip())
        update("text" to "Downtown", "enabled" to false)

        onNodeWithText("Downtown", useUnmergedTree = true).assertExists()
        node().assertIsNotEnabled()
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsLooksLikeAPlainChip() = tileScreenTest {
        val json = """{"type":"FilterChip","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","text":"$LABEL","selected":false,"enabled":true}"""

        val decoded = MosaicSerializer().decodeFromString(PolymorphicSerializer(TileSchema::class), json)

        assertTrue(looks(chip()).sameAs(looks(decoded)))
        assertFalse(looks(chip(Variant.ELEVATED)).sameAs(looks(decoded)))
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { chip(visibility = it) } }
}
