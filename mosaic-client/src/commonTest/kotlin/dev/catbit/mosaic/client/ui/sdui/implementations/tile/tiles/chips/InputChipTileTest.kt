package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips

import androidx.compose.foundation.background
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.Interaction
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.checkListeners
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.eachInteractionHasItsOwnElevation
import dev.catbit.mosaic.client.test.support.fixedStyle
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
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.InputChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.InputChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class InputChipTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val redContainer = InputChipColorsSchema(containerColor = red, disabledContainerColor = red, selectedContainerColor = red, disabledSelectedContainerColor = red)

    private val reds = listOf(
        RedColor("containerColor", InputChipColorsSchema(containerColor = red), setOf(Part.CONTAINER), setOf(ChipState.ENABLED)),
        RedColor("labelColor", InputChipColorsSchema(labelColor = red), setOf(Part.LABEL), setOf(ChipState.ENABLED)),
        RedColor("leadingIconColor", InputChipColorsSchema(leadingIconColor = red), setOf(Part.LEADING), setOf(ChipState.ENABLED)),
        RedColor("trailingIconColor", InputChipColorsSchema(trailingIconColor = red), setOf(Part.TRAILING), setOf(ChipState.ENABLED)),
        RedColor("disabledContainerColor", InputChipColorsSchema(disabledContainerColor = red), setOf(Part.CONTAINER), setOf(ChipState.DISABLED)),
        RedColor("disabledLabelColor", InputChipColorsSchema(disabledLabelColor = red), setOf(Part.LABEL), setOf(ChipState.DISABLED, ChipState.DISABLED_SELECTED)),
        RedColor("disabledLeadingIconColor", InputChipColorsSchema(disabledLeadingIconColor = red), setOf(Part.LEADING), setOf(ChipState.DISABLED, ChipState.DISABLED_SELECTED)),
        RedColor("disabledTrailingIconColor", InputChipColorsSchema(disabledTrailingIconColor = red), setOf(Part.TRAILING), setOf(ChipState.DISABLED, ChipState.DISABLED_SELECTED)),
        RedColor("selectedContainerColor", InputChipColorsSchema(selectedContainerColor = red), setOf(Part.CONTAINER), setOf(ChipState.SELECTED)),
        RedColor("disabledSelectedContainerColor", InputChipColorsSchema(disabledSelectedContainerColor = red), setOf(Part.CONTAINER), setOf(ChipState.DISABLED_SELECTED)),
        RedColor("selectedLabelColor", InputChipColorsSchema(selectedLabelColor = red), setOf(Part.LABEL), setOf(ChipState.SELECTED)),
        RedColor("selectedLeadingIconColor", InputChipColorsSchema(selectedLeadingIconColor = red), setOf(Part.LEADING), setOf(ChipState.SELECTED)),
        RedColor("selectedTrailingIconColor", InputChipColorsSchema(selectedTrailingIconColor = red), setOf(Part.TRAILING), setOf(ChipState.SELECTED))
    )

    private fun chip(
        selected: Boolean = false,
        leadingIcon: IconSchema? = null,
        trailingIcon: IconSchema? = null,
        avatar: TileSchema? = null,
        shape: ShapeSchema? = null,
        colors: InputChipColorsSchema? = null,
        elevation: SelectableChipElevationSchema? = null,
        border: BorderStrokeSchema? = null,
        arrangement: ArrangementSchema.Horizontal? = null,
        contentPadding: PaddingSchema? = null,
        enabled: Boolean = true,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
        events: List<EventSchema> = checkListeners
    ) = InputChipTileSchema(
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
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        horizontalArrangement = arrangement,
        contentPadding = contentPadding,
        avatar = avatar
    )

    private fun avatar(color: ColorSchema = red, events: List<EventSchema> = emptyList()) = BoxTileSchema(
        id = "avatar", events = events.toPersistentList(), tiles = persistentListOf(),
        style = fixedStyle(24, 24).copy(background = BackgroundSchema.SolidColor(color)),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, alignment = AlignmentSchema.TwoDimensional.Center
    )

    @Test
    fun itHasItsOwnColorsInEachSelection() = tileScreenTest {
        show(chip(leadingIcon = plainIcon, trailingIcon = plainIcon))
        val unselected = colorsShown()
        assertEquals(themeColor { background }, unselected[Part.CONTAINER])
        assertEquals(themeColor { onSurfaceVariant }, unselected[Part.LABEL])
        assertSameColor(themeColor { onSurfaceVariant }, unselected.getValue(Part.LEADING), "leading")
        assertSameColor(themeColor { onSurfaceVariant }, unselected.getValue(Part.TRAILING), "trailing")

        show(chip(selected = true, leadingIcon = plainIcon, trailingIcon = plainIcon))
        val selected = colorsShown()
        assertEquals(themeColor { secondaryContainer }, selected[Part.CONTAINER])
        assertEquals(themeColor { onSecondaryContainer }, selected[Part.LABEL])
        assertSameColor(themeColor { primary }, selected.getValue(Part.LEADING), "leading")
        assertSameColor(themeColor { onSecondaryContainer }, selected.getValue(Part.TRAILING), "trailing")
    }

    @Test
    fun eachColorPaintsOnlyItsPartInItsState() = tileScreenTest {
        eachColorPaintsOnlyItsPart(ChipState.entries, reds, { colorsShown() }, iconsOverContainer) { state, colors ->
            chip(state.selected, leadingIcon = plainIcon, trailingIcon = plainIcon, colors = colors, enabled = state.enabled)
        }
    }

    @Test
    fun theDefaultPaddingDependsOnWhatIsAroundTheLabel() = tileScreenTest {
        val icon = IconSchema(name = "star", color = red, size = 24)
        show(chip())
        assertEquals(12f to 12f, labelStart(LABEL) to spaceAfterLabel(LABEL), "bare")

        val leading = looks(chip(leadingIcon = icon))
        assertEquals(8f + 24 + 8 to 12f, labelStart(LABEL) to spaceAfterLabel(LABEL), "leading icon")
        assertTrue(assertNotNull(leading.boundsOf(redColor))[2] < labelStart(LABEL))

        val trailing = looks(chip(trailingIcon = icon))
        assertEquals(12f to 8f + 24 + 8, labelStart(LABEL) to spaceAfterLabel(LABEL), "trailing icon")
        assertTrue(assertNotNull(trailing.boundsOf(redColor))[0] > trailing.width - spaceAfterLabel(LABEL))

        show(chip(avatar = avatar()))
        assertEquals(4f + 24 + 8 to 12f, labelStart(LABEL) to spaceAfterLabel(LABEL), "avatar")
    }

    @Test
    fun theAvatarIsATileAtTheStartCutIntoACircle() = tileScreenTest {
        val drawn = looks(chip(avatar = avatar()))

        val avatar = node("avatar").fetchSemanticsNode().boundsInRoot
        val chip = node().fetchSemanticsNode().boundsInRoot
        val left = (avatar.left - chip.left).toInt()
        val top = (avatar.top - chip.top).toInt()
        assertEquals(listOf(4, 4), listOf(left, top))
        assertEquals(redColor, drawn.at(left + 12, top + 12))
        assertEquals(themeColor { background }, drawn.at(left + 1, top + 1), "its corners are cut")
    }

    @Test
    fun theAvatarTakesThePlaceOfTheLeadingIcon() = tileScreenTest {
        val icon = IconSchema(name = "star", color = ColorSchema.Hex("#0000FF"), size = 24)

        assertNotNull(looks(chip(leadingIcon = icon)).boundsOf(blueColor))
        val both = looks(chip(leadingIcon = icon, avatar = avatar()))
        assertNull(both.boundsOf(blueColor))
        assertNotNull(both.boundsOf(redColor))
    }

    @Test
    fun theAvatarIsUpdatedByItsOwnId() = tileScreenTest {
        show(chip(avatar = avatar()))

        update("style" to mapOf("background" to mapOf("type" to "solid_color", "color" to mapOf("type" to "hex", "value" to "#0000FF"))), id = "avatar")

        assertNotNull(pixels().boundsOf(blueColor))
        assertNull(pixels().boundsOf(redColor))
        assertEquals("avatar", (harness.screen.find(TILE) as InputChipTileSchema).avatar?.id)
    }

    @Test
    fun aTapOnTheAvatarRunsItsEventsInsteadOfTogglingTheChip() = tileScreenTest {
        show(chip(avatar = avatar(events = listOf(listener("avatar click", EventTriggers.onClick())))))
        node("avatar").performTouchInput { click() }
        waitForIdle()
        assertEquals(listOf("avatar click"), harness.ran)
        node().assertIsNotSelected()

        show(chip(avatar = avatar()))
        node("avatar").performTouchInput { click() }
        waitForIdle()
        assertEquals(listOf("check", "changed"), harness.ran, "without events of its own it is part of the chip")
    }

    @Test
    fun theArrangementSetsTheGapBetweenTheIconAndTheLabel() = tileScreenTest {
        show(chip(leadingIcon = plainIcon))
        val default = labelStart(LABEL)

        show(chip(leadingIcon = plainIcon, arrangement = ArrangementSchema.Horizontal.SpacedBy(40, AlignmentSchema.Horizontal.Start)))
        assertEquals(default + 32, labelStart(LABEL), 1f)
    }

    @Test
    fun itTakesAShapeAndABorderThatFollowsItInEachSelection() = tileScreenTest {
        listOf(false, true).forEach { selected ->
            theShapeAndTheBorderAreItsOwn("selected $selected") { shape, border -> chip(selected, colors = redContainer, shape = shape, border = border) }
        }
    }

    @Test
    fun withoutABorderItIsOutlinedOnlyWhileUnselected() = tileScreenTest {
        ChipState.entries.forEach { state ->
            assertEquals(!state.selected, isOutlined(chip(state.selected, shape = ShapeSchema.Rectangle, colors = redContainer, enabled = state.enabled)), "$state")
        }
        val enabled = looks(chip(shape = ShapeSchema.Rectangle)).at(40, 0)
        assertNotEquals(enabled, looks(chip(shape = ShapeSchema.Rectangle, enabled = false)).at(40, 0), "the outline fades while disabled")
    }

    @Test
    fun theContentPaddingReplacesTheDefault() = tileScreenTest {
        theContentPaddingIsTheSpaceAroundTheContent("input") { chip(contentPadding = it) }
    }

    @Test
    fun eachStateHasItsOwnElevation() = tileScreenTest {
        eachInteractionHasItsOwnElevation {
            chip(elevation = SelectableChipElevationSchema(it[Interaction.NONE], it[Interaction.PRESSED], it[Interaction.FOCUSED], it[Interaction.HOVERED]))
        }
        assertTrue(shadowOf(chip(elevation = SelectableChipElevationSchema(disabledElevation = ElevationSchema.Dp(12)), enabled = false)) > 0)
    }

    @Test
    fun anElevationLeftOutFollowsTheRestingOne() = tileScreenTest {
        val raised = SelectableChipElevationSchema(elevation = ElevationSchema.Dp(12))
        val resting = shadowOf(chip(elevation = raised))

        assertTrue(resting > 0)
        listOf(Interaction.PRESSED, Interaction.FOCUSED, Interaction.HOVERED).forEach { interaction ->
            assertEquals(resting, shadowOf(chip(elevation = raised), interaction), "$interaction")
            assertEquals(0, shadowOf(chip(), interaction), "$interaction, flat without an elevation")
        }
        assertEquals(resting, shadowOf(chip(elevation = raised, enabled = false)), "disabled")
    }

    @Test
    fun aFingerDraggedOverItDoesNotBringUpTheDraggedElevation() = tileScreenTest {
        assertEquals(0, shadowWhileDragged(chip(elevation = SelectableChipElevationSchema(draggedElevation = ElevationSchema.Dp(12)))))
        assertTrue(shadowWhileDragged(chip(elevation = SelectableChipElevationSchema(pressedElevation = ElevationSchema.Dp(12)))) > 0)
    }

    @Test
    fun aDisabledChipIgnoresTaps() = tileScreenTest {
        isDisabledForReal(chip(enabled = false))
        node().assertIsNotSelected()
    }

    @Test
    fun eachTapFlipsItAndFiresTheTriggers() = tileScreenTest {
        selectsAndTellsOnEachTap({ (it as InputChipTileSchema).selected }) { chip(trailingIcon = plainIcon, events = it) }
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
        val json = """{"type":"InputChip","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","text":"$LABEL","selected":true,"enabled":true}"""

        val decoded = MosaicSerializer().decodeFromString(PolymorphicSerializer(TileSchema::class), json)

        assertTrue(looks(chip(selected = true)).sameAs(looks(decoded)))
        assertFalse(looks(chip()).sameAs(looks(decoded)))
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { chip(visibility = it) } }
}
