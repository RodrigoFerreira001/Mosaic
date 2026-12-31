package dev.catbit.mosaic.core.triggers

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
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
    fun everyRegisteredTileHasARowAndTheReverse() = testCase {
        val results = whenever {
            mapOf(
                "tiles without a row" to tiles.keys - rows(NodeKind.TILE),
                "rows without a tile" to rows(NodeKind.TILE) - tiles.keys
            )
        }

        then {
            assertEquals(
                mapOf(
                    "tiles without a row" to emptySet(),
                    "rows without a tile" to emptySet()
                ),
                results
            )
        }
    }

    @Test
    fun everyRegisteredEventHasARowAndTheReverse() = testCase {
        val results = whenever {
            mapOf(
                "events without a row" to events.keys - rows(NodeKind.EVENT),
                "rows without an event" to rows(NodeKind.EVENT) - events.keys
            )
        }

        then {
            assertEquals(
                mapOf(
                    "events without a row" to emptySet(),
                    "rows without an event" to emptySet()
                ),
                results
            )
        }
    }

    @Test
    fun everyTriggerOfARowIsARegisteredTrigger() = testCase {
        val unregistered = whenever {
            BuiltInTriggerRegistry.nodes.flatMap { (wireName, node) -> node.fired.map { "$wireName fires ${it.trigger}" to it.trigger } }.filter { it.second !in triggers } +
                BuiltInTriggerRegistry.known.filter { it !in triggers }.map { "known" to it }
        }

        then { assertEquals(emptyList(), unregistered) }
    }

    @Test
    fun everyItemListIsAFieldOfItsTile() = testCase {
        val lists = given { BuiltInTriggerRegistry.nodes.flatMap { (wireName, node) -> node.fired.mapNotNull { it.itemList }.map { wireName to it } } }

        forEachCase(lists) { (wireName, list) ->
            val fields = whenever { tiles[wireName]?.elementNames?.toList().orEmpty() }

            then { assertTrue(list in fields, "$wireName reads the item list $list, which is not one of its fields: $fields") }
        }
    }

    @Test
    fun theItemTriggersAreTheTilesWithItems() = testCase {
        val itemTriggers = whenever {
            BuiltInTriggerRegistry.nodes.mapValues { (_, node) -> node.fired.filter { it.itemList != null } }.filterValues { it.isNotEmpty() }
        }

        then {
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
    }

    @Test
    fun theOrderOfTheAnnotationIsKept() = testCase {
        val request = whenever { assertNotNull(BuiltInTriggerRegistry["SendNetworkRequest"]) }

        then { assertEquals(listOf("OnStart", "OnNetworkResponse", "OnNetworkFailure", "OnSuccess", "OnFailure"), request.fired.map { it.trigger }) }
    }

    @Test
    fun aRowTellsATileFromAnEvent() = testCase {
        val kinds = whenever { listOf("Button", "SendNetworkRequest").map { BuiltInTriggerRegistry[it]?.kind } }

        then { assertEquals(listOf<NodeKind?>(NodeKind.TILE, NodeKind.EVENT), kinds) }
    }

    @Test
    fun aTileThatFiresNothingHasAnEmptyRow() = testCase {
        val fired = whenever { assertNotNull(BuiltInTriggerRegistry["SimpleText"]).fired }

        then { assertEquals(emptyList(), fired) }
    }

    @Test
    fun anUnknownNodeHasNoRowAndRegistriesCombine() = testCase {
        val host = given { TriggerRegistry(mapOf("HostTile" to NodeTriggers(NodeKind.TILE, listOf(FiredTrigger("OnClick"))))) }

        val both = whenever { BuiltInTriggerRegistry + host }

        then {
            assertEquals(host["HostTile"], both["HostTile"])
            assertEquals(BuiltInTriggerRegistry["Button"], both["Button"])
            assertEquals(BuiltInTriggerRegistry.nodes.size + 1, both.nodes.size)
            assertEquals("TriggerRegistry(1 nodes)", host.toString())
        }
    }

    @Test
    fun anUnknownNodeHasNoRow() = testCase {
        val row = whenever { BuiltInTriggerRegistry["NotANode"] }

        then { assertNull(row) }
    }
}
