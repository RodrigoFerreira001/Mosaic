package dev.catbit.mosaic.core.triggers

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.serialization.descriptors.elementNames
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TriggerRegistryTest {

    private val tiles = MosaicSerializer.defaultTileSerializers.values.associate { it.descriptor.serialName to it.descriptor }
    private val events = MosaicSerializer.defaultEventSerializers.values.associate { it.descriptor.serialName to it.descriptor }
    private val triggers = MosaicSerializer.defaultEventTriggerSerializers.values.map { it.descriptor.serialName }.toSet()

    private fun rows(kind: NodeKind) = BuiltInTriggerRegistry.nodes.filterValues { it.kind == kind }.keys

    @Test
    fun everyRegisteredTileHasARowAndTheReverse() {
        assertEquals(emptySet(), tiles.keys - rows(NodeKind.TILE), "tiles without a row")
        assertEquals(emptySet(), rows(NodeKind.TILE) - tiles.keys, "rows without a tile")
    }

    @Test
    fun everyRegisteredEventHasARowAndTheReverse() {
        assertEquals(emptySet(), events.keys - rows(NodeKind.EVENT), "events without a row")
        assertEquals(emptySet(), rows(NodeKind.EVENT) - events.keys, "rows without an event")
    }

    @Test
    fun everyTriggerOfARowIsARegisteredTrigger() {
        BuiltInTriggerRegistry.nodes.forEach { (wireName, node) ->
            node.fired.forEach { assertTrue(it.trigger in triggers, "$wireName fires ${it.trigger}, which is not a registered trigger") }
        }
        assertTrue(BuiltInTriggerRegistry.known.all { it in triggers })
    }

    @Test
    fun everyItemListIsAFieldOfItsTile() {
        BuiltInTriggerRegistry.nodes.forEach { (wireName, node) ->
            node.fired.mapNotNull { it.itemList }.forEach { list ->
                val fields = tiles[wireName]?.elementNames?.toList().orEmpty()
                assertTrue(list in fields, "$wireName reads the item list $list, which is not one of its fields: $fields")
            }
        }
    }

    @Test
    fun theItemTriggersAreTheTilesWithItems() {
        val itemTriggers = BuiltInTriggerRegistry.nodes.mapValues { (_, node) -> node.fired.filter { it.itemList != null } }.filterValues { it.isNotEmpty() }
        assertEquals(
            mapOf(
                "ButtonGroup" to listOf(FiredTrigger("OnButtonGroupItemClick", "items")),
                "DropdownList" to listOf(FiredTrigger("OnDropdownListItemSelected", "options")),
                "FloatingActionButtonMenu" to listOf(FiredTrigger("OnFabMenuItemClick", "items")),
                "Menu" to listOf(FiredTrigger("OnMenuItemClick", "items")),
                "NavigationBar" to listOf(FiredTrigger("OnNavigationBarItemClick", "items")),
                "NavigationRail" to listOf(FiredTrigger("OnNavigationRailItemClick", "items")),
                "MultiChoiceSegmentedButtonRow" to listOf(FiredTrigger("OnSegmentedButtonItemClick", "items")),
                "RichText" to listOf(FiredTrigger("OnTextLinkClick", "spans")),
                "ShortNavigationBar" to listOf(FiredTrigger("OnNavigationBarItemClick", "items")),
                "SingleChoiceSegmentedButtonRow" to listOf(FiredTrigger("OnSegmentedButtonItemClick", "items")),
                "SplitButton" to listOf(FiredTrigger("OnSplitButtonItemClick", "items")),
                "Tabs" to listOf(FiredTrigger("OnTabItemClick", "tabItems")),
                "WideNavigationRail" to listOf(FiredTrigger("OnNavigationRailItemClick", "items")),
            ),
            itemTriggers,
        )
    }

    @Test
    fun theOrderOfTheAnnotationIsKept() {
        val button = assertNotNull(BuiltInTriggerRegistry["Button"])
        assertEquals(NodeKind.TILE, button.kind)
        assertTrue(button.fired.first().trigger == "OnClick", "Button fires ${button.fired}")
        val request = assertNotNull(BuiltInTriggerRegistry["SendNetworkRequest"])
        assertEquals(NodeKind.EVENT, request.kind)
        assertEquals(listOf("OnStart", "OnNetworkResponse", "OnNetworkFailure", "OnSuccess", "OnFailure"), request.fired.map { it.trigger })
    }

    @Test
    fun aTileThatFiresNothingHasAnEmptyRow() {
        assertEquals(emptyList(), assertNotNull(BuiltInTriggerRegistry["SimpleText"]).fired)
    }

    @Test
    fun anUnknownNodeHasNoRowAndRegistriesCombine() {
        assertNull(BuiltInTriggerRegistry["NotANode"])
        val host = TriggerRegistry(mapOf("HostTile" to NodeTriggers(NodeKind.TILE, listOf(FiredTrigger("OnClick")))))
        val both = BuiltInTriggerRegistry + host
        assertNotNull(both["HostTile"])
        assertNotNull(both["Button"])
        assertEquals(BuiltInTriggerRegistry.nodes.size + 1, both.nodes.size)
        assertEquals("TriggerRegistry(1 nodes)", host.toString())
    }
}
