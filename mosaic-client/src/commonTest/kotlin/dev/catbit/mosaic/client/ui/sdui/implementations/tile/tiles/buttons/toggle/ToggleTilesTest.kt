package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.toggle

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.button_group.ButtonGroupTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.button_group.ButtonGroupTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.floating_action_button_menu.FloatingActionButtonMenuTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.floating_action_button_menu.FloatingActionButtonMenuTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.icon_toggle_button.IconToggleButtonTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.icon_toggle_button.IconToggleButtonTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.icon_toggle_button.IconToggleButtonTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.multi_choice_segmented_button_row.MultiChoiceSegmentedButtonRowTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.multi_choice_segmented_button_row.MultiChoiceSegmentedButtonRowTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.single_choice_segmented_button_row.SingleChoiceSegmentedButtonRowTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.single_choice_segmented_button_row.SingleChoiceSegmentedButtonRowTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.toggle_button.ToggleButtonTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.toggle_button.ToggleButtonTileHolderBuilder
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonGroupTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonMenuTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconToggleButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.MultiChoiceSegmentedButtonRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SegmentedButtonItemSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SingleChoiceSegmentedButtonRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ToggleButtonTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import org.koin.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ToggleTilesTest : PlatformUiTest() {

    private val scope = BuilderScope(
        tileHolderBuilderManager = TileHolderBuilderManager(emptyMap()),
        eventHolderBuilderManager = EventHolderBuilderManager(emptyMap()),
        serializer = MosaicSerializer(),
        koinScope = koinApplication { }.koin.createScope<Any>("toggle-tiles-holder-test")
    )


    private fun iconToggle(checked: Boolean, events: List<TriggerEventEventSchema> = emptyList()) = IconToggleButtonTileSchema(
        id = "i", events = persistentListOf(*events.toTypedArray()), style = wrapStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, icon = IconSchema("star"), checked = checked
    )

    private fun toggle(checked: Boolean) = ToggleButtonTileSchema(
        id = "t", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        checked = checked, text = "T"
    )

    private fun group() = ButtonGroupTileSchema(
        id = "g", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        items = persistentListOf(
            ButtonGroupTileSchema.ButtonGroupItem(id = "a", label = "A", checked = false),
            ButtonGroupTileSchema.ButtonGroupItem(id = "b", label = "B")
        )
    )

    private fun segments() = persistentListOf(SegmentedButtonItemSchema(id = "a", label = "A"), SegmentedButtonItemSchema(id = "b", label = "B"))

    @Test
    fun tappingAnIconToggleFiresCheckCheckChangedAndFlipsTheState() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val events = listOf(EventTriggers.onCheck(), EventTriggers.onCheckChanged(), EventTriggers.onUncheck())
            .mapIndexed { index, trigger -> TriggerEventEventSchema("e$index", trigger, null, "target") }
        renderTile(IconToggleButtonTileRenderer, iconToggle(false, events), onEvent = { received += it })
        onNode(hasClickAction()).performClick()
        waitForIdle()

        val ids = received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events.map { e -> e.id } }
        assertEquals(listOf("e0", "e1"), ids)
        assertTrue(received.any { it is UIEvent.TileEventHolderUIEvent && it.event == IconToggleButtonTileEvents.OnCheckChanged(true) })
    }

    @Test
    fun theIconToggleAndToggleHoldersKeepAndExposeTheState() {
        val iconHolder = with(scope) { with(IconToggleButtonTileHolderBuilder) { build(iconToggle(false)) } }
        val toggleHolder = with(scope) { with(ToggleButtonTileHolderBuilder) { build(toggle(false)) } }

        with(iconHolder) { TileEventScope(scope).onTileEvent(IconToggleButtonTileEvents.OnCheckChanged(true)) }
        with(toggleHolder) { TileEventScope(scope).onTileEvent(ToggleButtonTileEvents.OnCheckChanged(true)) }
        iconHolder.markAsDirty()
        toggleHolder.markAsDirty()

        assertEquals(true, iconHolder.get().checked)
        assertEquals(true, toggleHolder.get().checked)
        assertEquals(mapOf("k" to true), iconHolder.produceValueWithKey("k"))
        assertEquals(mapOf("k" to true), toggleHolder.produceValueWithKey("k"))
    }

    @Test
    fun theButtonGroupHolderTogglesOnlyTheTappedItem() {
        val holder = with(scope) { with(ButtonGroupTileHolderBuilder) { build(group()) } }

        with(holder) { TileEventScope(scope).onTileEvent(ButtonGroupTileEvents.OnItemCheckChanged("a", true)) }
        holder.markAsDirty()

        val items = holder.get().items
        assertEquals(true, items[0].checked)
        assertEquals(null, items[1].checked)
    }

    @Test
    fun theSingleChoiceHolderKeepsTheSelectedSegment() {
        val tile = SingleChoiceSegmentedButtonRowTileSchema(
            id = "s", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, items = segments()
        )
        val holder = with(scope) { with(SingleChoiceSegmentedButtonRowTileHolderBuilder) { build(tile) } }
        assertEquals(null, holder.produceValueWithKey("k"))

        with(holder) { TileEventScope(scope).onTileEvent(SingleChoiceSegmentedButtonRowTileEvents.OnSegmentSelected("b")) }
        holder.markAsDirty()

        assertEquals("b", holder.get().selectedItemId)
        assertEquals(mapOf("k" to "b"), holder.produceValueWithKey("k"))
    }

    @Test
    fun theMultiChoiceHolderAddsAndRemovesWithoutDuplicates() {
        val tile = MultiChoiceSegmentedButtonRowTileSchema(
            id = "m", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, items = segments()
        )
        val holder = with(scope) { with(MultiChoiceSegmentedButtonRowTileHolderBuilder) { build(tile) } }
        val events = TileEventScope(scope)

        with(holder) {
            events.onTileEvent(MultiChoiceSegmentedButtonRowTileEvents.OnSegmentCheckChanged("a", true))
            events.onTileEvent(MultiChoiceSegmentedButtonRowTileEvents.OnSegmentCheckChanged("a", true))
            events.onTileEvent(MultiChoiceSegmentedButtonRowTileEvents.OnSegmentCheckChanged("b", true))
        }
        holder.markAsDirty()
        assertEquals(listOf("a", "b"), holder.get().checkedItemIds?.toList())

        with(holder) { events.onTileEvent(MultiChoiceSegmentedButtonRowTileEvents.OnSegmentCheckChanged("a", false)) }
        holder.markAsDirty()
        assertEquals(mapOf("k" to listOf("b")), holder.produceValueWithKey("k"))
    }

    @Test
    fun theFabMenuHolderKeepsTheExpandedState() {
        val tile = FloatingActionButtonMenuTileSchema(
            id = "f", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
            icon = IconSchema("add"), items = persistentListOf()
        )
        val holder = with(scope) { with(FloatingActionButtonMenuTileHolderBuilder) { build(tile) } }

        with(holder) { TileEventScope(scope).onTileEvent(FloatingActionButtonMenuTileEvents.OnExpandedChanged(true)) }
        holder.markAsDirty()

        assertEquals(true, holder.get().expanded)
    }
}
