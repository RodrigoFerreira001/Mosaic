package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.requestFocus
import dev.catbit.mosaic.client.test.support.Interaction
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.checkListeners
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.cornerOf
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.shadowOf
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.valuesReadBy
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update.UpdateData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.SimpleTextTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.TestCase
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

/** The parts of a row that have a color of their own. */
enum class RowPart { CONTAINER, HEADLINE, OVERLINE, SUPPORTING, LEADING, TRAILING }

/** The states a row has colors for. */
enum class RowState(val enabled: Boolean, val selected: Boolean?, val checked: Boolean?) {
    CLICKABLE(true, null, null), UNSELECTED(true, false, null), SELECTED(true, true, null), UNCHECKED(true, null, false), CHECKED(true, null, true),
    DISABLED(false, null, null), DISABLED_SELECTED(false, true, null), DISABLED_CHECKED(false, null, true)
}

/** What `ListItem` and `SegmentedListItem` have in common, for the shared checks to build either of them. */
data class Row(
    val events: List<EventSchema> = clickListeners,
    val slots: Boolean = true,
    val leading: TileSchema? = null,
    val supporting: TileSchema? = null,
    val trailing: TileSchema? = null,
    val colors: ListItemColorsSchema? = null,
    val elevation: ListItemElevationSchema? = null,
    val shapes: ListItemShapesSchema? = null,
    val enabled: Boolean? = null,
    val selected: Boolean? = null,
    val checked: Boolean? = null,
    val verticalAlignment: AlignmentSchema.Vertical? = null,
    val contentPadding: PaddingSchema? = null,
    val onLongClickLabel: String? = null,
    val visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
    val style: StyleSchema = fixedStyle(width = 300)
) {
    fun slot(text: String): TileSchema? = plainText(text).takeIf { slots }
}

val clickListeners = listOf(listener("click", EventTriggers.onClick()), listener("long", EventTriggers.onLongPress()))

/** A text without a style of its own, whose id is what it says, so that it takes the one the slot gives it. */
fun plainText(text: String, style: StyleSchema = wrapStyle): TileSchema = SimpleTextTileSchema(
    id = text, events = null, style = style, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
    text = text, color = null, typography = null, autoSize = null, fontSize = null, fontStyle = null, fontWeight = null, fontFamily = null,
    letterSpacing = null, textDecoration = null, textAlign = null, lineHeight = null, overflow = null, softWrap = null, maxLines = null, minLines = null
)

private val texts = mapOf(
    RowPart.HEADLINE to "Headline", RowPart.OVERLINE to "Overline", RowPart.SUPPORTING to "Supporting",
    RowPart.LEADING to "Lead", RowPart.TRAILING to "Trail"
)

private val redSchema = ColorSchema.Hex("#FF0000")

/** The color of each part of the row shown now. */
fun TileScreen.rowColors(): Map<RowPart, Color> =
    texts.mapValues { label(it.value).layoutInput.style.color } + (RowPart.CONTAINER to pixels().let { it.at(it.width / 2, 2) })

/** Where the slot that says [text] is, relative to the row. */
@OptIn(ExperimentalTestApi::class)
fun TileScreen.slotBounds(text: String): Rect =
    onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.translate(-node().fetchSemanticsNode().boundsInRoot.topLeft)

val plainStates = listOf(RowState.CLICKABLE, RowState.UNSELECTED, RowState.UNCHECKED)
val selectedStates = listOf(RowState.SELECTED, RowState.CHECKED)
val disabledStates = RowState.entries - plainStates - selectedStates

/** A red for each of the colors of a row, by the parts it paints and the states it paints them in. */
val rowReds: List<RedColor<ListItemColorsSchema, RowPart, RowState>> = run {
    val plain = plainStates.toSet()
    val selected = selectedStates.toSet()
    val disabled = disabledStates.toSet()
    fun red(name: String, part: RowPart, states: Set<RowState>, colors: ListItemColorsSchema) = RedColor(name, colors, setOf(part), states)
    listOf(
        red("containerColor", RowPart.CONTAINER, plain, ListItemColorsSchema(containerColor = redSchema)),
        red("contentColor", RowPart.HEADLINE, plain, ListItemColorsSchema(contentColor = redSchema)),
        red("leadingContentColor", RowPart.LEADING, plain, ListItemColorsSchema(leadingContentColor = redSchema)),
        red("trailingContentColor", RowPart.TRAILING, plain, ListItemColorsSchema(trailingContentColor = redSchema)),
        red("overlineContentColor", RowPart.OVERLINE, plain, ListItemColorsSchema(overlineContentColor = redSchema)),
        red("supportingContentColor", RowPart.SUPPORTING, plain, ListItemColorsSchema(supportingContentColor = redSchema)),
        red("disabledContainerColor", RowPart.CONTAINER, disabled, ListItemColorsSchema(disabledContainerColor = redSchema)),
        red("disabledContentColor", RowPart.HEADLINE, disabled, ListItemColorsSchema(disabledContentColor = redSchema)),
        red("disabledLeadingContentColor", RowPart.LEADING, disabled, ListItemColorsSchema(disabledLeadingContentColor = redSchema)),
        red("disabledTrailingContentColor", RowPart.TRAILING, disabled, ListItemColorsSchema(disabledTrailingContentColor = redSchema)),
        red("disabledOverlineContentColor", RowPart.OVERLINE, disabled, ListItemColorsSchema(disabledOverlineContentColor = redSchema)),
        red("disabledSupportingContentColor", RowPart.SUPPORTING, disabled, ListItemColorsSchema(disabledSupportingContentColor = redSchema)),
        red("selectedContainerColor", RowPart.CONTAINER, selected, ListItemColorsSchema(selectedContainerColor = redSchema)),
        red("selectedContentColor", RowPart.HEADLINE, selected, ListItemColorsSchema(selectedContentColor = redSchema)),
        red("selectedLeadingContentColor", RowPart.LEADING, selected, ListItemColorsSchema(selectedLeadingContentColor = redSchema)),
        red("selectedTrailingContentColor", RowPart.TRAILING, selected, ListItemColorsSchema(selectedTrailingContentColor = redSchema)),
        red("selectedOverlineContentColor", RowPart.OVERLINE, selected, ListItemColorsSchema(selectedOverlineContentColor = redSchema)),
        red("selectedSupportingContentColor", RowPart.SUPPORTING, selected, ListItemColorsSchema(selectedSupportingContentColor = redSchema)),
        red("draggedContainerColor", RowPart.CONTAINER, emptySet(), ListItemColorsSchema(draggedContainerColor = redSchema)),
        red("draggedContentColor", RowPart.HEADLINE, emptySet(), ListItemColorsSchema(draggedContentColor = redSchema)),
        red("draggedLeadingContentColor", RowPart.LEADING, emptySet(), ListItemColorsSchema(draggedLeadingContentColor = redSchema)),
        red("draggedTrailingContentColor", RowPart.TRAILING, emptySet(), ListItemColorsSchema(draggedTrailingContentColor = redSchema)),
        red("draggedOverlineContentColor", RowPart.OVERLINE, emptySet(), ListItemColorsSchema(draggedOverlineContentColor = redSchema)),
        red("draggedSupportingContentColor", RowPart.SUPPORTING, emptySet(), ListItemColorsSchema(draggedSupportingContentColor = redSchema))
    )
}

/** Checks the colors and the corners the row has in each state when nothing is set. */
suspend fun TestCase<TileScreen>.eachStateHasItsDefaultLooks(make: (Row) -> TileSchema) {
    forEachCase(RowState.entries) { state ->
        fun row(colors: ListItemColorsSchema?) = make(Row(colors = colors, enabled = state.enabled, selected = state.selected, checked = state.checked))

        val on = state.selected == true || state.checked == true

        case("colors") {
            whenever { show(row(null)) }

            then {
                val shown = rowColors()
                val content = when {
                    !state.enabled -> themeColor { onSurface }.copy(alpha = 0.38f)
                    on -> themeColor { onSecondaryContainer }
                    else -> themeColor { onSurfaceVariant }
                }
                val container = if (state.enabled && on) themeColor { secondaryContainer } else themeColor { surface }
                assertSameColor(container, shown.getValue(RowPart.CONTAINER), "$state")
                assertSameColor(if (state.enabled && !on) themeColor { onSurface } else content, shown.getValue(RowPart.HEADLINE), "$state headline")
                listOf(RowPart.OVERLINE, RowPart.SUPPORTING, RowPart.LEADING, RowPart.TRAILING).forEach {
                    assertSameColor(content, shown.getValue(it), "$state $it")
                    assertEquals(content.alpha, shown.getValue(it).alpha, 0.01f, "$state $it")
                }
            }
        }

        case("corners") {
            val filled = whenever {
                looks(row(ListItemColorsSchema(containerColor = redSchema, selectedContainerColor = redSchema, disabledContainerColor = redSchema)))
            }

            then { assertEquals(if (on) 16f else 4f, filled.cornerOf(redColor).toFloat(), 1f, "$state corners") }
        }
    }
}

/** Checks each color paints only its part, in its states, in every interactive form of the row [make] builds. */
suspend fun TestCase<TileScreen>.eachRowColorPaintsOnlyItsPart(states: List<RowState>, make: (Row) -> TileSchema) =
    eachColorPaintsOnlyItsPart(states, rowReds, { rowColors() }) { state, colors ->
        make(Row(colors = colors, enabled = state.enabled, selected = state.selected, checked = state.checked))
    }

/** Checks where the slots are, and that one left out leaves its space to the others. */
suspend fun TestCase<TileScreen>.theSlotsAreAroundTheHeadline(make: (Row) -> TileSchema) {
    val withSlots = given { show(make(Row())).let { listOf("Headline", "Overline", "Supporting", "Lead", "Trail").associateWith { slotBounds(it) } } }
    val tall = given { pixels().height }

    case("with every slot") {
        val (headline, overline, supporting, lead, trail) = whenever { withSlots.values.toList() }

        then {
            assertTrue(lead.right <= headline.left && headline.right <= trail.left, "start, middle and end")
            assertTrue(overline.bottom <= headline.top && headline.bottom <= supporting.top, "over and under the headline")
            assertEquals(listOf(headline.left, headline.left), listOf(overline.left, supporting.left))
            assertEquals(lead.left, 300 - trail.right, 1f, "the same space at both ends")
        }
    }

    case("with only the headline") {
        whenever { show(make(Row(slots = false))) }

        then {
            assertEquals(withSlots.getValue("Lead").left, slotBounds("Headline").left, "without a leading slot the headline is at the start")
            assertTrue(pixels().height < tall, "without the slots around it the row is shorter")
            listOf("Overline", "Supporting", "Lead", "Trail").forEach { node(it).assertDoesNotExist() }
        }
    }
}

/** Checks the slot tiles are children of the row: found and updated by id, with events of their own, and kept in its schema. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.theSlotsAreTilesOfTheirOwn(slotsOf: (TileSchema?) -> List<TileSchema?>, make: (Row) -> TileSchema) {
    case("a tap on a slot") {
        given { show(make(Row(trailing = checkbox("Notify", events = listOf(listener("notify", EventTriggers.onCheckChanged())))))) }

        whenever {
            node("Notify").performTouchInput { click() }
            waitForIdle()
        }

        then { assertEquals(listOf("notify"), harness.ran, "a tap on the slot is not one on the row") }
    }

    val texts = given { listOf("Lead", "Overline", "Headline", "Supporting") }

    case("an update of each text") {
        whenever { texts.forEach { update("text" to "New $it", id = it) } }

        then { texts.forEach { onNodeWithText("New $it", useUnmergedTree = true).assertExists() } }
    }

    case("a read of the row") {
        val slots = whenever { slotsOf(harness.screen.find(TILE)) }

        then {
            assertEquals(texts.map { "New $it" }, slots.dropLast(1).map { (it as SimpleTextTileSchema).text })
            assertEquals(true, (slots.last() as CheckboxTileSchema).checked)
        }
    }
}

/** Checks each interaction, and being selected, has a shape of its own, and that the dragged one is never used. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.eachInteractionHasItsOwnShape(make: (Row) -> TileSchema) {
    fun TileScreen.shapes(only: String, its: ShapeSchema, others: ShapeSchema) = ListItemShapesSchema(
        shape = if (only == "NONE") its else others, selectedShape = if (only == "selected") its else others,
        pressedShape = if (only == "PRESSED") its else others, focusedShape = if (only == "FOCUSED") its else others,
        hoveredShape = if (only == "HOVERED") its else others, draggedShape = if (only == "dragged") its else others
    )

    val filled = given { ListItemColorsSchema(containerColor = redSchema, selectedContainerColor = redSchema) }

    suspend fun TileScreen.isCut(shapes: ListItemShapesSchema, interaction: Interaction, selected: Boolean?): Boolean {
        onKeyboard = true
        show(make(Row(shapes = shapes, colors = filled, selected = selected)))
        when (interaction) {
            Interaction.NONE -> Unit
            Interaction.PRESSED -> node().performTouchInput { down(center) }
            Interaction.FOCUSED -> node().requestFocus()
            Interaction.HOVERED -> node().performMouseInput { moveTo(center) }
        }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
        val corner = pixels().at(2, 2)
        if (interaction == Interaction.PRESSED) node().performTouchInput { up() }
        if (interaction == Interaction.HOVERED) node().performMouseInput { exit() }
        waitForIdle()
        return corner == themeColor { background }
    }

    val cut = given { ShapeSchema.CutCornerRectangle(RadiusSchema(16, 16, 16, 16)) }

    val square = given { ShapeSchema.Rectangle }

    forEachCase(Interaction.entries) { interaction ->
        val results = whenever {
            mapOf(
                "$interaction has its shape" to isCut(shapes(interaction.name, cut, square), interaction, null),
                "$interaction has no other's" to isCut(shapes(interaction.name, square, cut), interaction, null)
            )
        }

        then {
            assertEquals(
                mapOf(
                    "$interaction has its shape" to true,
                    "$interaction has no other's" to false
                ),
                results
            )
        }
    }

    then {
        assertTrue(isCut(shapes("selected", cut, square), Interaction.NONE, true), "selected has its shape")
        assertFalse(isCut(shapes("selected", square, cut), Interaction.NONE, true), "selected has no other's")
    }
}

/** Checks the resting elevation is the shadow of the row, and that the dragged one is never used. */
suspend fun TestCase<TileScreen>.theElevationIsItsShadow(make: (Row) -> TileSchema) {
    val elevations = given { listOf(null, ListItemElevationSchema(elevation = ElevationSchema.Dp(12)), ListItemElevationSchema(draggedElevation = ElevationSchema.Dp(12))) }

    val (default, raised, raisedWhileDragged) = whenever {
        elevations.map { shadowOf(make(Row(slots = false, elevation = it, style = fixedStyle(width = 160)))) }
    }

    then {
        assertEquals(0, default, "flat by default")
        assertTrue(raised > 0, "raised")
        assertEquals(0, raisedWhileDragged, "raised only while dragged")
    }
}

/** Checks the content padding is the space around the slots. */
suspend fun TestCase<TileScreen>.theContentPaddingIsTheSpaceAroundTheSlots(make: (Row) -> TileSchema) {
    whenever { show(make(Row(contentPadding = PaddingSchema(top = 30, end = 50, bottom = 40, start = 5)))) }

    then {
        assertEquals(5f, slotBounds("Lead").left, 1f, "start")
        assertEquals(50f, 300 - slotBounds("Trail").right, 1f, "end")
        assertEquals(30f, slotBounds("Overline").top, 1f, "top")
        assertEquals(40f, pixels().height - slotBounds("Supporting").bottom, 1f, "bottom")
    }
}

/** Checks the vertical alignment places the side slots, which by default are centered in a short row and on top of a tall one. */
suspend fun TestCase<TileScreen>.theSideSlotsAreAligned(make: (Row) -> TileSchema) {
    forEachCase(listOf(20, 200)) { height ->
        forEachCase(listOf(AlignmentSchema.Vertical.Top, AlignmentSchema.Vertical.Center, AlignmentSchema.Vertical.Bottom)) { alignment ->
            whenever { show(make(Row(supporting = plainText("Supporting", style = fixedStyle(80, height)), verticalAlignment = alignment))) }

            then {
                val lead = slotBounds("Lead")
                val above = lead.top - slotBounds("Overline").top
                val below = slotBounds("Supporting").bottom - lead.bottom
                when (alignment) {
                    AlignmentSchema.Vertical.Top -> assertEquals(0f, above, 1f)
                    AlignmentSchema.Vertical.Center -> assertEquals(above, below, 2f)
                    AlignmentSchema.Vertical.Bottom -> assertEquals(0f, below, 1f)
                }
            }
        }
    }

    case("a short row is centered by default") {
        whenever { show(make(Row(slots = false, leading = plainText("Lead", style = fixedStyle(40, 30))))) }

        then { assertEquals(slotBounds("Lead").center.y, slotBounds("Headline").center.y, 1f) }
    }

    case("a tall row is on top by default") {
        whenever { show(make(Row(slots = false, leading = plainText("Lead", style = fixedStyle(40, 200))))) }

        then { assertEquals(slotBounds("Lead").top, slotBounds("Headline").top, 1f) }
    }
}

/** Checks a clickable and a selectable row fire the gestures they declare, and that a tap does not select it. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.firesItsGesturesInBothForms(make: (Row) -> TileSchema) {
    forEachCase(listOf(null, false, true)) { selected ->
        given { show(make(Row(selected = selected))) }

        whenever {
            node().performTouchInput { click() }
            waitForIdle()
            node().performTouchInput { longClick() }
            waitForIdle()
        }

        then {
            assertEquals<List<Pair<String, Any?>>>(listOf("click" to null, "long" to null), harness.received, "selected $selected")
            if (selected == true) node().assertIsSelected()
            if (selected == false) node().assertIsNotSelected()
        }
    }

    case("a tap on a row that declares only the long press") {
        given { show(make(Row(events = listOf(clickListeners[1])))) }

        whenever {
            node().performTouchInput { click() }
            waitForIdle()
        }

        then { assertEquals(emptyList(), harness.ran, "a tap on a row that declares only the long press") }
    }
}

/** Checks a toggleable row flips on each tap, tells it once it is flipped, and lets its events change it. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.flipsAndThenTells(checkedOf: (TileSchema?) -> Boolean?, make: (Row) -> TileSchema) {
    given { show(make(Row(events = checkListeners + clickListeners, checked = false, selected = true))) }

    val seen = given { mutableListOf<Pair<String, Boolean?>>() }

    case("at first") {
        whenever {
            listOf("check", "uncheck", "changed").forEach { id -> harness.scripts[id] = { seen += id to checkedOf(harness.screen.find(TILE)) } }
        }

        then { node().assertIsOff() }
    }

    case("a tap") {
        whenever {
            node().performTouchInput { click() }
            waitForIdle()
        }

        then { node().assertIsOn() }
    }

    case("another tap") {
        whenever {
            node().performTouchInput { click() }
            waitForIdle()
        }

        then {
            node().assertIsOff()
            assertEquals<List<Pair<String, Any?>>>(listOf("check", "changed", "uncheck", "changed").map { it to null }, harness.received)
            assertEquals<List<Pair<String, Boolean?>>>(listOf("check" to true, "changed" to true, "uncheck" to false, "changed" to false), seen)
        }
    }

    case("a long press") {
        whenever {
            node().performTouchInput { longClick() }
            waitForIdle()
        }

        then {
            assertEquals("long", harness.ran.last())
            node().assertIsOff()
        }
    }

    case("a change from the server") {
        whenever { update("checked" to true) }

        then {
            node().assertIsOn()
            assertEquals(5, harness.ran.size, "a change from the server fires nothing")
        }
    }
}

/** Checks an `OnCheck` event that unchecks the row, as a rule that refuses the choice does, has the last word. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.anEventCanRefuseTheCheck(make: (Row) -> TileSchema) {
    val refuse = given {
        UpdateTilesEventSchema(
            "refuse", EventTriggers.onCheck(), null, persistentListOf(Update(TILE, UpdateData.Inline(mapOf("checked" to false))))
        )
    }

    given { show(make(Row(events = listOf(refuse), checked = false))) }

    whenever {
        node().performTouchInput { click() }
        waitForIdle()
    }

    then { node().assertIsOff() }
}

/** Checks a disabled row of every form ignores taps and long presses. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.isDisabledInEveryForm(make: (Row) -> TileSchema) {
    forEachCase(RowState.entries) { state ->
        given {
            show(make(Row(events = clickListeners + checkListeners, enabled = false, selected = state.selected, checked = state.checked)))
            node().assertIsNotEnabled().performTouchInput { click() }
        }

        whenever {
            waitForIdle()
            node().performTouchInput { longClick() }
            waitForIdle()
        }

        then { assertEquals(emptyList(), harness.ran, "$state") }
    }
}

/** Checks the long press is announced with the label it is given, in every form. */
suspend fun TestCase<TileScreen>.theLongPressHasItsLabel(make: (Row) -> TileSchema) {
    fun TileScreen.announced() = node().fetchSemanticsNode().config[SemanticsActions.OnLongClick].label

    forEachCase(listOf(RowState.CLICKABLE, RowState.SELECTED, RowState.CHECKED)) { state ->
        given {
            show(make(Row(onLongClickLabel = "Show more", selected = state.selected, checked = state.checked)))
            assertEquals("Show more", announced(), "$state")
        }

        whenever { show(make(Row(selected = state.selected, checked = state.checked))) }

        then { assertEquals(null, announced(), "$state") }
    }
}

/** Decodes a row payload with only [fields] and the headline besides what every tile has. */
fun rowPayload(type: String, fields: String = ""): TileSchema {
    val base = """"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE""""
    return MosaicSerializer().decodeFromString(
        PolymorphicSerializer(TileSchema::class),
        """{"type":"$type","id":"tile",$base,"headline":{"type":"SimpleText","id":"Headline",$base,"text":"Headline"}$fields}"""
    )
}

/** Checks a toggleable row gives its state to a data read, and one that is not toggleable gives nothing. */
suspend fun TestCase<TileScreen>.exposesWhetherItIsChecked(make: (Row) -> TileSchema) {
    forEachCase(listOf(true, false, null)) { checked ->
        given { show(make(Row(checked = checked, selected = true))) }

        val read = given { valuesReadBy("read") }

        whenever { run(listener("read", EventTriggers.onClick())) }

        then { assertEquals(listOf<Any?>(checked), read) }
    }
}
