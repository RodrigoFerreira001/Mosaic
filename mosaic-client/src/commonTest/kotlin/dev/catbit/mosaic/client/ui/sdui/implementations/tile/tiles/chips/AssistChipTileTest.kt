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
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.AssistChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.AssistChipTileSchema.Variant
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
class AssistChipTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val redContainer = ChipColorsSchema(containerColor = red, disabledContainerColor = red)
    private val flat = ElevationSchema.Dp(0).let { ChipElevationSchema(it, it, it, it, it, it) }

    private fun chip(
        variant: Variant = Variant.DEFAULT,
        leadingIcon: IconSchema? = null,
        trailingIcon: IconSchema? = null,
        shape: ShapeSchema? = null,
        colors: ChipColorsSchema? = null,
        elevation: ChipElevationSchema? = null,
        border: BorderStrokeSchema? = null,
        arrangement: ArrangementSchema.Horizontal? = null,
        contentPadding: PaddingSchema? = null,
        enabled: Boolean = true,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = listOf(listener("click", EventTriggers.onClick()))
    ) = AssistChipTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = visibility,
        text = LABEL,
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
    fun eachVariantHasItsOwnContainerUnderTheSameContentColors() = tileScreenTest {
        val expected = mapOf(Variant.DEFAULT to themeColor { background }, Variant.ELEVATED to themeColor { surfaceContainerLow })

        Variant.entries.forEach { variant ->
            show(chip(variant, leadingIcon = plainIcon, trailingIcon = plainIcon))
            val shown = colorsShown()
            assertEquals(expected.getValue(variant), shown[Part.CONTAINER], "$variant")
            assertEquals(themeColor { onSurface }, shown[Part.LABEL], "$variant")
            assertSameColor(themeColor { primary }, shown.getValue(Part.LEADING), "$variant leading")
            assertSameColor(themeColor { primary }, shown.getValue(Part.TRAILING), "$variant trailing")
        }
    }

    @Test
    fun eachColorPaintsOnlyItsPartInEveryVariant() = tileScreenTest {
        val enabled = setOf(ChipState.ENABLED)
        val disabled = setOf(ChipState.DISABLED)
        val reds = listOf(
            RedColor("containerColor", ChipColorsSchema(containerColor = red), setOf(Part.CONTAINER), enabled),
            RedColor("labelColor", ChipColorsSchema(labelColor = red), setOf(Part.LABEL), enabled),
            RedColor("leadingIconContentColor", ChipColorsSchema(leadingIconContentColor = red), setOf(Part.LEADING), enabled),
            RedColor("trailingIconContentColor", ChipColorsSchema(trailingIconContentColor = red), setOf(Part.TRAILING), enabled),
            RedColor("disabledContainerColor", ChipColorsSchema(disabledContainerColor = red), setOf(Part.CONTAINER), disabled),
            RedColor("disabledLabelColor", ChipColorsSchema(disabledLabelColor = red), setOf(Part.LABEL), disabled),
            RedColor("disabledLeadingIconContentColor", ChipColorsSchema(disabledLeadingIconContentColor = red), setOf(Part.LEADING), disabled),
            RedColor("disabledTrailingIconContentColor", ChipColorsSchema(disabledTrailingIconContentColor = red), setOf(Part.TRAILING), disabled)
        )

        Variant.entries.forEach { variant ->
            eachColorPaintsOnlyItsPart(listOf(ChipState.ENABLED, ChipState.DISABLED), reds, { colorsShown() }, iconsOverContainer) { state, colors ->
                chip(variant, leadingIcon = plainIcon, trailingIcon = plainIcon, colors = colors, enabled = state.enabled)
            }
        }
    }

    @Test
    fun theIconsSitAroundTheLabelEightDpAway() = tileScreenTest {
        val icon = IconSchema(name = "star", color = red, size = 24)

        Variant.entries.forEach { variant ->
            show(chip(variant))
            assertEquals(16f to 16f, labelStart(LABEL) to spaceAfterLabel(LABEL), "$variant")

            val leading = looks(chip(variant, leadingIcon = icon))
            assertEquals(8f + 24 + 8 to 16f, labelStart(LABEL) to spaceAfterLabel(LABEL), "$variant")
            assertTrue(assertNotNull(leading.boundsOf(redColor))[2] < labelStart(LABEL), "$variant")

            val trailing = looks(chip(variant, trailingIcon = icon))
            assertEquals(16f to 8f + 24 + 8, labelStart(LABEL) to spaceAfterLabel(LABEL), "$variant")
            assertTrue(assertNotNull(trailing.boundsOf(redColor))[0] > trailing.width - spaceAfterLabel(LABEL), "$variant")
        }
    }

    @Test
    fun theArrangementSetsTheGapBetweenTheIconAndTheLabelInEveryVariant() = tileScreenTest {
        val spaced = ArrangementSchema.Horizontal.SpacedBy(40, AlignmentSchema.Horizontal.Start)

        Variant.entries.forEach { variant ->
            show(chip(variant, leadingIcon = plainIcon, trailingIcon = plainIcon))
            val default = labelStart(LABEL)
            show(chip(variant, leadingIcon = plainIcon, trailingIcon = plainIcon, arrangement = spaced))
            assertEquals(default + 32, labelStart(LABEL), 1f, "$variant")
        }
    }

    @Test
    fun everyVariantTakesAShapeAndABorderThatFollowsIt() = tileScreenTest {
        Variant.entries.forEach { variant ->
            theShapeAndTheBorderAreItsOwn("$variant") { shape, border -> chip(variant, colors = redContainer, elevation = flat, shape = shape, border = border) }
        }
    }

    @Test
    fun withoutABorderOnlyTheDefaultVariantIsOutlined() = tileScreenTest {
        listOf(true, false).forEach { enabled ->
            assertTrue(isOutlined(chip(shape = ShapeSchema.Rectangle, colors = redContainer, enabled = enabled)), "enabled $enabled")
            assertFalse(isOutlined(chip(Variant.ELEVATED, shape = ShapeSchema.Rectangle, colors = redContainer, enabled = enabled)), "enabled $enabled")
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
                chip(variant, elevation = ChipElevationSchema(it[Interaction.NONE], it[Interaction.PRESSED], it[Interaction.FOCUSED], it[Interaction.HOVERED]))
            }
            val whenDisabled = ChipElevationSchema(disabledElevation = ElevationSchema.Dp(12))
            assertTrue(shadowOf(chip(variant, elevation = whenDisabled, enabled = false)) > shadowOf(chip(variant, elevation = whenDisabled)), "$variant")
        }
    }

    @Test
    fun anElevationLeftOutFollowsTheRestingOneOnlyInTheDefaultVariant() = tileScreenTest {
        val raised = ChipElevationSchema(elevation = ElevationSchema.Dp(12))
        listOf(Interaction.PRESSED, Interaction.FOCUSED, Interaction.HOVERED).forEach { interaction ->
            assertEquals(0, shadowOf(chip(), interaction), "$interaction, flat without an elevation")
            assertEquals(shadowOf(chip(elevation = raised)), shadowOf(chip(elevation = raised), interaction), "$interaction, default")
            assertEquals(shadowOf(chip(Variant.ELEVATED), interaction), shadowOf(chip(Variant.ELEVATED, elevation = raised), interaction), "$interaction, elevated")
        }
        assertEquals(shadowOf(chip(elevation = raised)), shadowOf(chip(elevation = raised, enabled = false)), "disabled, default")
        assertEquals(0, shadowOf(chip(Variant.ELEVATED, elevation = raised, enabled = false)), "disabled, elevated")
        assertTrue(shadowOf(chip(Variant.ELEVATED)) > 0)
    }

    @Test
    fun aFingerDraggedOverItDoesNotBringUpTheDraggedElevation() = tileScreenTest {
        assertEquals(0, shadowWhileDragged(chip(elevation = ChipElevationSchema(draggedElevation = ElevationSchema.Dp(12)))))
        assertTrue(shadowWhileDragged(chip(elevation = ChipElevationSchema(pressedElevation = ElevationSchema.Dp(12)))) > 0)
    }

    @Test
    fun aDisabledChipIgnoresTaps() = tileScreenTest {
        Variant.entries.forEach { isDisabledForReal(chip(it, enabled = false)) }
    }

    @Test
    fun aTapAnywhereOnItFiresOnClick() = tileScreenTest {
        Variant.entries.forEach { variant -> aTapAnywhereFiresOnClickOnce { chip(variant, leadingIcon = plainIcon, trailingIcon = plainIcon, events = it) } }
    }

    @Test
    fun updateTilesChangesItsLabelAndDisablesIt() = tileScreenTest {
        show(chip())
        update("text" to "Downtown", "enabled" to false)

        onNodeWithText("Downtown", useUnmergedTree = true).assertExists()
        node().assertIsNotEnabled()
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsTheDefaultVariant() = tileScreenTest {
        val json = """{"type":"AssistChip","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","text":"$LABEL","enabled":true}"""

        val decoded = MosaicSerializer().decodeFromString(PolymorphicSerializer(TileSchema::class), json)

        assertTrue(looks(chip()).sameAs(looks(decoded)))
        assertFalse(looks(chip(Variant.ELEVATED)).sameAs(looks(decoded)))
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { chip(visibility = it) } }
}
