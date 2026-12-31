package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal

import dev.catbit.mosaic.client.exceptions.OverlayAlreadyAddedException
import dev.catbit.mosaic.client.exceptions.OverlayNotExistsException
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKey
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKind
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.manager.TilesManager
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import org.koin.dsl.koinApplication
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ScreenOverlayStackTest {

    private val manager = TilesManager(
        parent = null,
        tileHolderBuilderManager = TileHolderBuilderManager(mapOf(ScreenTileSchema::class to ScreenTileHolderBuilder)),
        eventHolderBuilderManager = EventHolderBuilderManager(emptyMap()),
        serializer = MosaicSerializer(),
        koinScope = koinApplication { }.koin.createScope<Any>("screen-overlay-stack-test")
    )

    private var screen: ScreenTileSchema? = null

    init {
        manager.setup(
            tiles = persistentListOf(),
            events = null,
            onUpdateStateRequest = { screen = it as ScreenTileSchema },
            state = ScreenTileSchema.State.DISPLAYING
        )
    }

    private val entries get() = screen!!.stackableOverlays.map { it.key to it.overlay }

    private val keys get() = entries.map { it.first }

    private fun addSheet(id: String) = manager.addBottomSheet(id, true, false, false, emptyList(), null)
    private fun addModal(id: String) = manager.addModalBottomSheet(id, true, false, false, emptyList(), null)
    private fun addDialog(id: String) = manager.addDialog(id, true, false, emptyList(), null)

    private val adders = mapOf(
        OverlayKind.BOTTOM_SHEET to ::addSheet,
        OverlayKind.MODAL_BOTTOM_SHEET to ::addModal,
        OverlayKind.DIALOG to ::addDialog
    )

    private val dismissers = mapOf(
        OverlayKind.BOTTOM_SHEET to manager::dismissBottomSheet,
        OverlayKind.MODAL_BOTTOM_SHEET to manager::dismissModalBottomSheet,
        OverlayKind.DIALOG to manager::dismissDialog
    )

    private fun finish(kind: OverlayKind, id: String) = manager.onEvent(
        "mosaic::root",
        ScreenTileEvents.OnDismissOverlayFinished(
            OverlayKey(kind, id),
            instanceOf(kind, id) ?: "absent"
        )
    ).getOrThrow()

    private fun instanceOf(kind: OverlayKind, id: String) =
        screen!!.stackableOverlays.singleOrNull { it.key == OverlayKey(kind, id) }?.instance

    private fun isDismissing(kind: OverlayKind, id: String) =
        entries.single { it.first == OverlayKey(kind, id) }.second.isDismissing

    @Test
    fun overlaysStackInTheOrderTheyWereAddedWhateverTheirKind() {
        addDialog("a").getOrThrow()
        addSheet("b").getOrThrow()
        addModal("c").getOrThrow()
        addDialog("d").getOrThrow()

        assertEquals(
            listOf(
                OverlayKey(OverlayKind.DIALOG, "a"),
                OverlayKey(OverlayKind.BOTTOM_SHEET, "b"),
                OverlayKey(OverlayKind.MODAL_BOTTOM_SHEET, "c"),
                OverlayKey(OverlayKind.DIALOG, "d")
            ),
            keys
        )
    }

    @Test
    fun eachKindIsExportedAsItsOwnSchemaSubtypeWithItsOwnFields() {
        manager.addBottomSheet("s", isCancellable = false, fill = true, allowsPartialExpansion = true, tileSchemas = emptyList(), appearance = null).getOrThrow()
        manager.addModalBottomSheet("m", isCancellable = true, fill = false, allowsPartialExpansion = true, tileSchemas = emptyList(), appearance = null).getOrThrow()
        manager.addDialog("d", isCancellable = false, usePlatformDefaultWidth = true, tileSchemas = emptyList(), appearance = null).getOrThrow()

        val sheet = assertIs<ScreenTileSchema.StackableOverlay.BottomSheet>(entries[0].second)
        val modal = assertIs<ScreenTileSchema.StackableOverlay.ModalBottomSheet>(entries[1].second)
        val dialog = assertIs<ScreenTileSchema.StackableOverlay.Dialog>(entries[2].second)

        assertEquals(listOf(false, true, true), listOf(sheet.isCancellable, sheet.fill, sheet.allowsPartialExpansion))
        assertEquals(listOf(true, false, true), listOf(modal.isCancellable, modal.fill, modal.allowsPartialExpansion))
        assertEquals(listOf(false, true), listOf(dialog.isCancellable, dialog.usePlatformDefaultWidth))
        assertTrue(entries.none { it.second.isDismissing })
    }

    @Test
    fun theSameIdInTheSameKindIsRejectedAndLeavesTheStackUntouched() {
        OverlayKind.entries.forEach { kind ->
            adders.getValue(kind)("x").getOrThrow()
            val before = screen

            val failure = assertFailsWith<OverlayAlreadyAddedException> { adders.getValue(kind)("x").getOrThrow() }

            assertEquals("Overlay x already added", failure.message, kind.name)
            assertEquals(before, screen, kind.name)
            finish(kind, "x")
        }
    }

    @Test
    fun theSameIdInDifferentKindsCoexists() {
        addDialog("x").getOrThrow()
        addSheet("x").getOrThrow()
        addModal("x").getOrThrow()

        assertEquals(OverlayKind.entries.toSet(), keys.map { it.kind }.toSet())
        assertEquals(3, keys.size)
        assertTrue(keys.all { it.id == "x" })
    }

    @Test
    fun aDismissOnlyFindsOverlaysOfItsOwnKind() {
        OverlayKind.entries.forEach { owner ->
            OverlayKind.entries.filter { it != owner }.forEach { caller ->
                val manager = fresh()
                manager.add(owner, "x")

                val failure = assertFailsWith<OverlayNotExistsException>("${caller.name} must not reach a ${owner.name}") {
                    manager.dismiss(caller, "x").getOrThrow()
                }

                assertEquals("Overlay x not exists", failure.message)
                assertFalse(manager.snapshot().single().second.isDismissing, "${owner.name} must stay open")
            }
        }
    }

    @Test
    fun aDismissClosesOnlyTheOverlayOfItsKindWhenTheSameIdIsUsedByOthers() {
        OverlayKind.entries.forEach { target ->
            val manager = fresh()
            OverlayKind.entries.forEach { manager.add(it, "x") }

            manager.dismiss(target, "x").getOrThrow()

            manager.snapshot().forEach { (key, overlay) ->
                assertEquals(key.kind == target, overlay.isDismissing, "dismissing $target, checking ${key.kind}")
            }
        }
    }

    @Test
    fun dismissingMarksTheOverlayButKeepsItUntilTheExitAnimationFinishes() {
        OverlayKind.entries.forEach { kind ->
            adders.getValue(kind)("x").getOrThrow()

            dismissers.getValue(kind)("x").getOrThrow()

            assertTrue(isDismissing(kind, "x"), kind.name)
            assertEquals(1, keys.size, kind.name)
            finish(kind, "x")
            assertTrue(keys.isEmpty(), kind.name)
        }
    }

    @Test
    fun dismissingTwiceBeforeTheOverlayIsGoneStillSucceedsAndOnceGoneItFails() {
        OverlayKind.entries.forEach { kind ->
            adders.getValue(kind)("x").getOrThrow()

            dismissers.getValue(kind)("x").getOrThrow()
            dismissers.getValue(kind)("x").getOrThrow()
            finish(kind, "x")

            assertFailsWith<OverlayNotExistsException>(kind.name) { dismissers.getValue(kind)("x").getOrThrow() }
        }
    }

    @Test
    fun anIdStillClosingBlocksANewOverlayOfTheSameKindButNotOfAnotherKind() {
        addSheet("x").getOrThrow()
        manager.dismissBottomSheet("x").getOrThrow()

        assertFailsWith<OverlayAlreadyAddedException> { addSheet("x").getOrThrow() }
        addDialog("x").getOrThrow()

        assertEquals(2, keys.size)
    }

    @Test
    fun finishingOneKindRemovesOnlyItAndKeepsTheOrderOfTheRest() {
        addDialog("first").getOrThrow()
        addSheet("x").getOrThrow()
        addDialog("x").getOrThrow()
        addModal("last").getOrThrow()

        finish(OverlayKind.DIALOG, "x")

        assertEquals(
            listOf(
                OverlayKey(OverlayKind.DIALOG, "first"),
                OverlayKey(OverlayKind.BOTTOM_SHEET, "x"),
                OverlayKey(OverlayKind.MODAL_BOTTOM_SHEET, "last")
            ),
            keys
        )
    }

    @Test
    fun anOverlayTheUserClosedIsGoneWithoutADismissAndANewDismissFails() {
        OverlayKind.entries.forEach { kind ->
            adders.getValue(kind)("x").getOrThrow()

            finish(kind, "x")

            assertTrue(keys.isEmpty(), kind.name)
            assertFailsWith<OverlayNotExistsException>(kind.name) { dismissers.getValue(kind)("x").getOrThrow() }
        }
    }

    @Test
    fun aFinishedIdCanBeReusedAndLandsOnTopOfTheStack() {
        addDialog("x").getOrThrow()
        addSheet("y").getOrThrow()
        finish(OverlayKind.DIALOG, "x")

        addDialog("x").getOrThrow()

        assertEquals(listOf(OverlayKey(OverlayKind.BOTTOM_SHEET, "y"), OverlayKey(OverlayKind.DIALOG, "x")), keys)
    }

    @Test
    fun aFinishFromAnEarlierOverlayLeavesTheNewOneUnderTheSameIdOpen() {
        OverlayKind.entries.forEach { kind ->
            adders.getValue(kind)("x").getOrThrow()
            val earlier = instanceOf(kind, "x")!!
            finish(kind, "x")
            adders.getValue(kind)("x").getOrThrow()

            manager.onEvent("mosaic::root", ScreenTileEvents.OnDismissOverlayFinished(OverlayKey(kind, "x"), earlier)).getOrThrow()

            assertEquals(listOf(OverlayKey(kind, "x")), keys, kind.name)
            finish(kind, "x")
        }
    }

    @Test
    fun eachOverlayGetsItsOwnInstance() {
        addDialog("x").getOrThrow()
        addSheet("x").getOrThrow()
        val first = instanceOf(OverlayKind.DIALOG, "x")
        finish(OverlayKind.DIALOG, "x")
        addDialog("x").getOrThrow()

        assertEquals(2, screen!!.stackableOverlays.map { it.instance }.toSet().size)
        assertTrue(first != instanceOf(OverlayKind.DIALOG, "x"))
    }

    @Test
    fun finishingAnOverlayThatIsNotThereChangesNothing() {
        addDialog("x").getOrThrow()
        val before = screen

        finish(OverlayKind.BOTTOM_SHEET, "x")
        finish(OverlayKind.DIALOG, "ghost")

        assertEquals(before, screen)
    }

    @Test
    fun dismissingAnIdNobodyAddedFailsForEveryKind() {
        OverlayKind.entries.forEach { kind ->
            val failure = assertFailsWith<OverlayNotExistsException>(kind.name) { dismissers.getValue(kind)("ghost").getOrThrow() }
            assertEquals("Overlay ghost not exists", failure.message)
        }
    }

    private class Fresh(val manager: TilesManager, val screen: () -> ScreenTileSchema?) {
        fun add(kind: OverlayKind, id: String) {
            when (kind) {
                OverlayKind.BOTTOM_SHEET -> manager.addBottomSheet(id, true, false, false, emptyList(), null)
                OverlayKind.MODAL_BOTTOM_SHEET -> manager.addModalBottomSheet(id, true, false, false, emptyList(), null)
                OverlayKind.DIALOG -> manager.addDialog(id, true, false, emptyList(), null)
            }.getOrThrow()
        }

        fun dismiss(kind: OverlayKind, id: String) = when (kind) {
            OverlayKind.BOTTOM_SHEET -> manager.dismissBottomSheet(id)
            OverlayKind.MODAL_BOTTOM_SHEET -> manager.dismissModalBottomSheet(id)
            OverlayKind.DIALOG -> manager.dismissDialog(id)
        }

        fun snapshot() = screen()!!.stackableOverlays.map { it.key to it.overlay }
    }

    private fun fresh(): Fresh {
        var latest: ScreenTileSchema? = null
        val manager = TilesManager(
            parent = null,
            tileHolderBuilderManager = TileHolderBuilderManager(mapOf(ScreenTileSchema::class to ScreenTileHolderBuilder)),
            eventHolderBuilderManager = EventHolderBuilderManager(emptyMap()),
            serializer = MosaicSerializer(),
            koinScope = koinApplication { }.koin.createScope<Any>("fresh-${Random.nextLong()}")
        )
        manager.setup(
            tiles = persistentListOf(),
            events = null,
            onUpdateStateRequest = { latest = it as ScreenTileSchema },
            state = ScreenTileSchema.State.DISPLAYING
        )
        return Fresh(manager) { latest }
    }
}
